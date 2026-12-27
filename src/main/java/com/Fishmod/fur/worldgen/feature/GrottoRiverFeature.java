package com.Fishmod.fur.worldgen.feature;

import com.Fishmod.fur.init.FURBiomesRegistry;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * The Luminous Undergrove's underground river: a continuous channel at a fixed water level that
 * follows the zero contour of a world-seeded noise field, cutting its own tunnel through rock.
 * Where the cave floor lies lower, the channel is filled in underneath and sloped shores run down
 * to the floor, so it never hangs in the air.
 *
 * <p>Runs once per chunk and only writes that chunk's columns. Every column is classified from the
 * seed and biome alone, so neighbouring chunks always join up whatever order they generate in.
 */
public class GrottoRiverFeature extends Feature<NoneFeatureConfiguration> {

    private static final int WATER_Y = -50;          // surface layer; near the grotto floor, above lava
    private static final int DEPTH = 2;              // water blocks deep
    private static final int HEADROOM = 4;           // air blocks above the water
    private static final double HALF_WIDTH = 3.0D;   // about 6 blocks wide
    private static final double SCALE = 1.0D / 96.0D;
    private static final int SHORE_WIDTH = 5;        // columns of slope on each side
    private static final int MAX_FILL = 16;          // how far down to look for the cave floor
    private static final long SALT = 0x52495645524655L;

    public GrottoRiverFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        SimplexNoise noise = new SimplexNoise(new LegacyRandomSource(level.getSeed() ^ SALT));
        int minX = context.origin().getX() & ~15;
        int minZ = context.origin().getZ() & ~15;

        boolean placed = false;
        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                double distance = distanceToCentre(noise, x, z);
                if (distance > HALF_WIDTH + SHORE_WIDTH + 1) continue;

                if (isRiver(level, noise, x, z)) {
                    carveChannel(level, x, z);
                    fillDown(level, x, WATER_Y - DEPTH - 1, z, false);
                    placed = true;
                } else if (isBank(level, noise, x, z)) {
                    sealBank(level, x, z);
                    fillDown(level, x, WATER_Y - DEPTH - 1, z, false);
                } else if (distance > HALF_WIDTH && inBiome(level, x, z)) {
                    // Sloped shore: one block lower for every block further from the water.
                    fillDown(level, x, WATER_Y - (int) (distance - HALF_WIDTH), z, true);
                }
            }
        }
        return placed;
    }

    private static boolean isRiver(WorldGenLevel level, SimplexNoise noise, int x, int z) {
        return distanceToCentre(noise, x, z) <= HALF_WIDTH && inBiome(level, x, z);
    }

    /** Approximate distance in blocks to the river's centre line: |value| / |gradient|. */
    private static double distanceToCentre(SimplexNoise noise, int x, int z) {
        double value = noise.getValue(x * SCALE, z * SCALE);
        double dx = (noise.getValue((x + 1) * SCALE, z * SCALE) - noise.getValue((x - 1) * SCALE, z * SCALE)) / 2.0D;
        double dz = (noise.getValue(x * SCALE, (z + 1) * SCALE) - noise.getValue(x * SCALE, (z - 1) * SCALE)) / 2.0D;
        return Math.abs(value) / Math.max(Math.sqrt(dx * dx + dz * dz), 1.0E-9D);
    }

    private static boolean inBiome(WorldGenLevel level, int x, int z) {
        return level.getBiome(new BlockPos(x, WATER_Y, z)).is(FURBiomesRegistry.LUMINOUS_UNDERGROVE);
    }

    private static boolean isBank(WorldGenLevel level, SimplexNoise noise, int x, int z) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (isRiver(level, noise, x + d.getStepX(), z + d.getStepZ())) return true;
        }
        return false;
    }

    private static void carveChannel(WorldGenLevel level, int x, int z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        set(level, pos.set(x, WATER_Y - DEPTH, z), Blocks.MUD.defaultBlockState());
        for (int y = WATER_Y - DEPTH + 1; y <= WATER_Y; y++) {
            set(level, pos.set(x, y, z), Blocks.WATER.defaultBlockState());
        }
        // Plain AIR like the carvers use: the vegetation placements don't accept CAVE_AIR.
        for (int y = WATER_Y + 1; y <= WATER_Y + HEADROOM; y++) {
            set(level, pos.set(x, y, z), Blocks.AIR.defaultBlockState());
        }
        // Nothing may pour or fall into the tunnel from above.
        BlockState roof = level.getBlockState(pos.set(x, WATER_Y + HEADROOM + 1, z));
        if (!roof.getFluidState().isEmpty() || roof.getBlock() instanceof FallingBlock) {
            set(level, pos, Blocks.STONE.defaultBlockState());
        }
    }

    private static void sealBank(WorldGenLevel level, int x, int z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = WATER_Y - DEPTH; y <= WATER_Y; y++) {
            if (!level.getBlockState(pos.set(x, y, z)).isSolid()) {
                set(level, pos, Blocks.MUD.defaultBlockState());
            }
        }
        // Hold back aquifer water or lava that would spill into the headroom.
        for (int y = WATER_Y + 1; y <= WATER_Y + HEADROOM; y++) {
            if (!level.getBlockState(pos.set(x, y, z)).getFluidState().isEmpty()) {
                set(level, pos, Blocks.STONE.defaultBlockState());
            }
        }
    }

    /** Solidifies everything from {@code top} down to the first solid block. */
    private static void fillDown(WorldGenLevel level, int x, int top, int z, boolean mudCap) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = top; y > top - MAX_FILL; y--) {
            if (level.getBlockState(pos.set(x, y, z)).isSolid()) return;
            set(level, pos, mudCap && y == top ? Blocks.MUD.defaultBlockState() : Blocks.DEEPSLATE.defaultBlockState());
        }
    }

    private static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (!level.getBlockState(pos).is(BlockTags.FEATURES_CANNOT_REPLACE)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }
}
