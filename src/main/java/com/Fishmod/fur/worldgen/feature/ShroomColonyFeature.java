package com.Fishmod.fur.worldgen.feature;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.Fishmod.fur.block.FURShroomBlock;
import com.Fishmod.fur.block.GlimmercapBlock;
import com.Fishmod.fur.init.FURBlockRegistry;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.CountConfiguration;

/**
 * Small colonies of a single shroom species around the origin (the foot of a giant mushroom), the
 * way real fungi fruit in groups. The configured count is the number of colonies.
 */
public class ShroomColonyFeature extends Feature<CountConfiguration> {

    private enum Species { GLOWSHROOM, GLIMMERCAP, EMBERWICK }

    public ShroomColonyFeature(Codec<CountConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<CountConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        boolean placed = false;

        int colonies = context.config().count().sample(random);
        float startAngle = random.nextFloat() * Mth.TWO_PI;
        for (int i = 0; i < colonies; i++) {
            // Spread the colonies evenly round the stem, 1.5 - 3.5 blocks out.
            float angle = startAngle + Mth.TWO_PI * i / colonies;
            float distance = 1.5F + random.nextFloat() * 2.0F;
            BlockPos centre = origin.offset(Math.round(Mth.cos(angle) * distance), 0, Math.round(Mth.sin(angle) * distance));

            float roll = random.nextFloat();
            // Emberwick stays rare on the floor.
            Species species = roll < 0.57F ? Species.GLOWSHROOM : roll < 0.92F ? Species.GLIMMERCAP : Species.EMBERWICK;
            int members = 4 + random.nextInt(4);
            for (int tries = 0; tries < members * 3 && members > 0; tries++) {
                BlockPos pos = centre.offset(random.nextInt(3) - 1, 0, random.nextInt(3) - 1);
                if (placeOnFloor(level, random, pos, species)) {
                    members--;
                    placed = true;
                }
            }
        }

        placeVeilThreads(level, random, origin, colonies / 2);
        return placed;
    }

    /**
     * Winding threads of veil carpet that branch off one another, so that a ripple can travel all through them.
     * Every step moves to one of the 8 neighbouring columns and at most one block up or down.
     */
    private static void placeVeilThreads(WorldGenLevel level, RandomSource random, BlockPos origin, int threads) {
        List<BlockPos> tiles = new ArrayList<>();
        for (int thread = 0; thread < threads; thread++) {
            BlockPos pos = tiles.isEmpty() ? origin : tiles.get(random.nextInt(tiles.size()));
            float angle = random.nextFloat() * Mth.TWO_PI;
            int length = 7 + random.nextInt(4);
            for (int step = 0; step < length; step++) {
                angle += (random.nextFloat() - 0.5F) * 1.2F;
                BlockPos next = null;
                // Something in the way: keep turning until there is a free spot.
                for (int turn = 0; turn < 8 && next == null; turn++) {
                    next = findVeilSpot(level, pos.offset(Math.round(Mth.cos(angle)), 0, Math.round(Mth.sin(angle))));
                    if (next == null) angle += Mth.HALF_PI * 0.5F;
                }
                // Features may only write to the chunks next to their own.
                if (next == null || Math.abs(next.getX() - origin.getX()) > 14 || Math.abs(next.getZ() - origin.getZ()) > 14) break;

                level.setBlock(next, FURBlockRegistry.MYCELIAL_VEIL.get().defaultBlockState(), Block.UPDATE_CLIENTS);
                tiles.add(next);
                pos = next;
            }
        }
    }

    /** Only on the mat itself: a carpet otherwise also "survives" on another carpet or a shroom and floats. */
    @Nullable
    private static BlockPos findVeilSpot(WorldGenLevel level, BlockPos column) {
        for (int dy = 1; dy >= -1; dy--) {
            BlockPos pos = column.above(dy);
            if (level.isEmptyBlock(pos) && level.getBlockState(pos.below()).is(FURBlockRegistry.MYCELIAL_MAT.get())) {
                return pos;
            }
        }
        return null;
    }

    private static boolean placeOnFloor(WorldGenLevel level, RandomSource random, BlockPos column, Species species) {
        for (int dy = 2; dy >= -2; dy--) {
            BlockPos pos = column.above(dy);
            if (!level.isEmptyBlock(pos) || !level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP))
                continue;

            BlockState state = switch (species) {
                case GLOWSHROOM -> FURBlockRegistry.GLOWSHROOM.get().defaultBlockState().setValue(FURShroomBlock.AGE, random.nextInt(3));
                case GLIMMERCAP -> FURBlockRegistry.GLIMMERCAP.get().defaultBlockState();
                case EMBERWICK -> FURBlockRegistry.EMBERWICK_FUNGUS.get().defaultBlockState();
            };
            if (!state.canSurvive(level, pos)) return false;
            if (species == Species.EMBERWICK && !level.getBlockState(pos.below()).is(BlockTags.DIRT)) return false;

            if (species == Species.GLIMMERCAP && random.nextBoolean() && level.isEmptyBlock(pos.above())) {
                // Both halves are written together, so a tall glimmercap can never be left half built.
                BlockState tall = state.setValue(GlimmercapBlock.TALL, true);
                level.setBlock(pos, tall.setValue(GlimmercapBlock.HALF, DoubleBlockHalf.LOWER), Block.UPDATE_CLIENTS);
                level.setBlock(pos.above(), tall.setValue(GlimmercapBlock.HALF, DoubleBlockHalf.UPPER), Block.UPDATE_CLIENTS);
            } else {
                level.setBlock(pos, state, Block.UPDATE_CLIENTS);
            }
            return true;
        }
        return false;
    }
}
