package com.Fishmod.fur.worldgen.feature;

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

        // A little veil carpet between the colonies.
        for (int i = 0; i < colonies * 3; i++) {
            BlockPos pos = origin.offset(random.nextInt(9) - 4, 0, random.nextInt(9) - 4);
            BlockState veil = FURBlockRegistry.MYCELIAL_VEIL.get().defaultBlockState();
            for (int dy = 2; dy >= -2; dy--) {
                // Only on the mat itself: a carpet otherwise also "survives" on another carpet or a shroom and floats.
                if (level.isEmptyBlock(pos.above(dy)) && level.getBlockState(pos.above(dy - 1)).is(FURBlockRegistry.MYCELIAL_MAT.get())) {
                    level.setBlock(pos.above(dy), veil, Block.UPDATE_CLIENTS);
                    break;
                }
            }
        }
        return placed;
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
