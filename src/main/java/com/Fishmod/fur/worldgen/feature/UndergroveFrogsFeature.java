package com.Fishmod.fur.worldgen.feature;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Populates new Luminous Undergrove chunks with a small group of frogs.
 *
 * <p>Vanilla places a chunk's initial animals on the surface only, and the creature mob cap is normally used up
 * by surface animals afterwards, so a biome spawn entry on its own would leave this cave biome almost frogless.
 */
public class UndergroveFrogsFeature extends Feature<NoneFeatureConfiguration> {
	private static final int SPREAD = 4;

	public UndergroveFrogsFeature(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		RandomSource random = context.random();
		int wanted = 2 + random.nextInt(3);
		int placed = 0;

		for (int attempt = 0; attempt < wanted * 4 && placed < wanted; attempt++) {
			BlockPos pos = findGround(level, context.origin().offset(
					random.nextInt(SPREAD * 2 + 1) - SPREAD, 2, random.nextInt(SPREAD * 2 + 1) - SPREAD));
			if (pos != null && spawnFrog(level, pos, random)) {
				placed++;
			}
		}
		return placed > 0;
	}

	private static BlockPos findGround(WorldGenLevel level, BlockPos start) {
		BlockPos.MutableBlockPos pos = start.mutable();
		for (int i = 0; i < 6; i++, pos.move(0, -1, 0)) {
			if (level.isEmptyBlock(pos) && level.getBlockState(pos.below()).is(BlockTags.FROGS_SPAWNABLE_ON)) {
				return pos.immutable();
			}
		}
		return null;
	}

	private static boolean spawnFrog(WorldGenLevel level, BlockPos pos, RandomSource random) {
		double x = pos.getX() + 0.5D;
		double z = pos.getZ() + 0.5D;
		if (!level.noCollision(EntityType.FROG.getAABB(x, pos.getY(), z))) {
			return false;
		}
		Frog frog = EntityType.FROG.create(level.getLevel());
		if (frog == null) {
			return false;
		}
		frog.moveTo(x, pos.getY(), z, random.nextFloat() * 360.0F, 0.0F);
		frog.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.CHUNK_GENERATION, null, null);
		level.addFreshEntityWithPassengers(frog);
		return true;
	}
}
