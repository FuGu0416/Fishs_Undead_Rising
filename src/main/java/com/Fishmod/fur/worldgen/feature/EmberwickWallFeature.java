package com.Fishmod.fur.worldgen.feature;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import com.Fishmod.fur.block.EmberwickWallFungusBlock;
import com.Fishmod.fur.data.providers.FURBlockTagsProvider;
import com.Fishmod.fur.init.FURBlockRegistry;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Glow-lichen style wall decoration: one wall Emberwick Fungus at the origin, and
 * sometimes a second one on a wall nearby. Only air is ever replaced.
 */
public class EmberwickWallFeature extends Feature<NoneFeatureConfiguration> {
	private static final float PAIR_CHANCE = 0.3F;
	private static final int PAIR_RADIUS = 2;

	public EmberwickWallFeature(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		RandomSource random = context.random();
		BlockPos origin = context.origin();

		if (!tryPlace(level, random, origin)) return false;

		if (random.nextFloat() < PAIR_CHANCE) {
			List<BlockPos> nearby = new ArrayList<>();
			for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-PAIR_RADIUS, -PAIR_RADIUS, -PAIR_RADIUS),
					origin.offset(PAIR_RADIUS, PAIR_RADIUS, PAIR_RADIUS))) {
				if (!pos.equals(origin)) nearby.add(pos.immutable());
			}
			Collections.shuffle(nearby, new Random(random.nextLong()));
			for (BlockPos pos : nearby) {
				if (tryPlace(level, random, pos)) break;
			}
		}
		return true;
	}

	private static boolean tryPlace(WorldGenLevel level, RandomSource random, BlockPos pos) {
		if (!level.isEmptyBlock(pos)) return false;

		for (Direction wall : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
			if (!level.getBlockState(pos.relative(wall)).is(FURBlockTagsProvider.EMBERWICK_WALL_SUPPORT)) continue;

			BlockState state = FURBlockRegistry.EMBERWICK_WALL_FUNGUS.get().defaultBlockState()
					.setValue(EmberwickWallFungusBlock.FACING, wall.getOpposite());
			if (state.canSurvive(level, pos)) {
				level.setBlock(pos, state, Block.UPDATE_CLIENTS);
				return true;
			}
		}
		return false;
	}
}
