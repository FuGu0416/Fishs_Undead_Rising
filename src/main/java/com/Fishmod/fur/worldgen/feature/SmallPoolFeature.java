package com.Fishmod.fur.worldgen.feature;

import java.util.function.Predicate;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SeaPickleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Places a small, shallow mud-lined water pool carved into the floor.
 *
 * Shape: organically irregular via 8-sector angular noise.
 * Structure (per cell, driven by normalised distance d from centre):
 *   • mudTop = (waterY − depth) + floor(d² × (depth + heightDiff))
 *   • y > waterY && y > mudTop  → AIR  (cleared terrain above bank)
 *   • y > waterY && y ≤ mudTop  → MUD  (raised mud bank above waterline)
 *   • y ≤ waterY && y ≤ mudTop  → MUD  (pool wall / bottom)
 *   • y ≤ waterY && y > mudTop  → WATER
 *
 * The d² bowl curve means:
 *   centre (d=0): only a mud bottom, full water column.
 *   edge   (d=1): mud bank; ground outside the outline is walled up to the waterline.
 *   between: gradual shallowing so different-height terrain produces a
 *            natural slope rather than abrupt vertical walls.
 *
 * Sparse sea pickles grow on the mud bottom inside the water zone.
 */
public class SmallPoolFeature extends Feature<NoneFeatureConfiguration> {

    public SmallPoolFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level  = context.level();
        BlockPos       origin = context.origin();
        RandomSource   random = context.random();

        // Placement chain delivers origin at floor+1; scan down to the solid floor.
        BlockPos floor = null;
        for (int i = 0; i <= 12; i++) {
            BlockPos candidate = origin.below(i);
            if (level.getBlockState(candidate).isSolid()
                    && level.isEmptyBlock(candidate.above())) {
                floor = candidate;
                break;
            }
        }
        if (floor == null) return false;

        int radius = random.nextInt(2) + 2;  // 2 or 3 → ~4–6 block diameter
        int depth  = random.nextInt(2) + 1;  // 1 or 2 blocks of water
        int side   = 2 * radius + 1;

        // Organic boundary (radius +- 1). The radii are reused in pass 2 for d.
        float[][]   cellEffR = OrganicPatchShape.effectiveRadii(random, radius, 2.0f);
        boolean[][] inPool   = new boolean[side][side];
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                inPool[dx + radius][dz + radius] =
                        (float) Math.sqrt(dx * dx + dz * dz) <= cellEffR[dx + radius][dz + radius];
            }
        }

        // Pass 1: find local floor per cell; minimum Y becomes the flat water surface.
        BlockPos[][] localFloors = new BlockPos[side][side];
        int waterY = Integer.MAX_VALUE;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (!inPool[dx + radius][dz + radius]) continue;
                for (int dy = 2; dy >= -2; dy--) {
                    BlockPos candidate = floor.offset(dx, dy, dz);
                    if (level.getBlockState(candidate).isSolid()
                            && level.isEmptyBlock(candidate.above())) {
                        localFloors[dx + radius][dz + radius] = candidate;
                        if (candidate.getY() < waterY) waterY = candidate.getY();
                        break;
                    }
                }
            }
        }
        if (waterY == Integer.MAX_VALUE) return false;

        // Never overwrite chests, spawners etc. of an already decorated neighbouring chunk.
        Predicate<BlockState> replaceable = isReplaceable(BlockTags.FEATURES_CANNOT_REPLACE);

        // Pass 2: fill each cell column using the mud-bowl formula.
        boolean placed = false;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (!inPool[dx + radius][dz + radius]) continue;
                BlockPos localFloor = localFloors[dx + radius][dz + radius];

                if (localFloor == null) {
                    // No floor found within the +-2 vertical search (e.g. this cell overhangs a cave
                    // ledge/cliff edge). Left untouched, this side of the pool would have nothing
                    // containing it - an exposed, unsupported water face that never gets a neighbor
                    // update to start flowing, since nothing here ever changes the untouched cliff cell
                    // afterward. Wall it off with mud up to the waterline instead, mirroring
                    // GrottoStreamFeature's bank-walling for the same situation, so every placed pool is
                    // fully contained rather than partial.
                    for (int y = waterY - depth; y <= waterY; y++) {
                        BlockPos wall = new BlockPos(floor.getX() + dx, y, floor.getZ() + dz);
                        if (!level.getBlockState(wall).isSolid()) {
                            safeSetBlock(level, wall, Blocks.MUD.defaultBlockState(), replaceable);
                        }
                    }
                    continue;
                }

                // d² bowl curve: gives a flat water centre with mud banks rising
                // smoothly toward the pool edge and into higher surrounding terrain.
                float dist       = (float) Math.sqrt(dx * dx + dz * dz);
                float effR       = cellEffR[dx + radius][dz + radius];
                float d          = (effR > 0f) ? Math.min(1f, dist / effR) : 0f;
                float d2         = d * d;

                int heightDiff   = localFloor.getY() - waterY;            // ≥ 0
                int mudTop       = (waterY - depth) + (int)(d2 * (depth + heightDiff));
                mudTop           = Math.min(mudTop, localFloor.getY());   // cap at terrain

                // Iterate from original terrain surface down to pool bottom.
                for (int y = localFloor.getY(); y >= waterY - depth; y--) {
                    BlockPos pos = localFloor.atY(y);
                    if (y > waterY) {
                        // Above waterline: mud bank if within mudTop, else clear to air.
                        safeSetBlock(level, pos,
                            y <= mudTop ? Blocks.MUD.defaultBlockState()
                                        : Blocks.AIR.defaultBlockState(),
                            replaceable);
                    } else if (y <= mudTop) {
                        // At/below waterline but within mudTop: pool wall / bottom mud.
                        safeSetBlock(level, pos, Blocks.MUD.defaultBlockState(), replaceable);
                    } else {
                        // Above mudTop, at/below waterline: open water.
                        if (level.getBlockState(pos).getFluidState().isEmpty()) {
                            safeSetBlock(level, pos, Blocks.WATER.defaultBlockState(), replaceable);
                            placed = true;
                        }
                    }
                }

                // The bowl can leave open water right at the outline, so wall off lower ground (or air)
                // just outside it - otherwise the pool has an exposed, unsupported water face there.
                if (mudTop < waterY) {
                    for (Direction dir : Direction.Plane.HORIZONTAL) {
                        int nx = dx + dir.getStepX();
                        int nz = dz + dir.getStepZ();
                        if (Math.abs(nx) <= radius && Math.abs(nz) <= radius && inPool[nx + radius][nz + radius]) continue;
                        for (int y = waterY - depth; y <= waterY; y++) {
                            BlockPos wall = new BlockPos(floor.getX() + nx, y, floor.getZ() + nz);
                            BlockState state = level.getBlockState(wall);
                            if (!state.isSolid() && !state.is(Blocks.WATER)) {
                                safeSetBlock(level, wall, Blocks.MUD.defaultBlockState(), replaceable);
                            }
                        }
                    }
                }

                // Sparse sea pickle directly above the mud bottom (~15 % per water-zone cell).
                if (mudTop < waterY && random.nextFloat() < 0.15f) {
                    BlockPos seaPicklePos = localFloor.atY(mudTop + 1);
                    if (level.getBlockState(seaPicklePos).is(Blocks.WATER) && level.getBlockState(seaPicklePos.below()).is(Blocks.MUD)) {
                        level.setBlock(seaPicklePos,
                            Blocks.SEA_PICKLE.defaultBlockState()
                                .setValue(SeaPickleBlock.PICKLES, 1 + random.nextInt(3))
                                .setValue(BlockStateProperties.WATERLOGGED, true),
                            3);
                    }
                }
            }
        }
        return placed;
    }
}
