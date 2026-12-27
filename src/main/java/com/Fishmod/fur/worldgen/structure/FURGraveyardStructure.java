package com.Fishmod.fur.worldgen.structure;

import java.util.Optional;

import com.Fishmod.fur.entities.GraveRobberEntity;
import com.Fishmod.fur.init.FUREntityRegistry;
import com.Fishmod.fur.init.FURStructureTypeRegistry;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

/**
 * Drop-in replacement for {@code minecraft:jigsaw} used only by {@code graveyard} - identical
 * JSON schema and placement behaviour (see {@link FURJigsawStructure}),
 * but adds an {@link #afterPlace} pass that rolls a 50% chance to spawn 2-4 {@link GraveRobberEntity}
 * somewhere on the structure's own footprint once it finishes generating (mirrors the vanilla Ocean
 * Monument's {@code spawnElder} - {@code EntityType.create} + {@code finalizeSpawn} +
 * {@code addFreshEntityWithPassengers} on the {@link WorldGenLevel} directly, since worldgen only
 * has a {@code WorldGenLevel}, not a full {@code ServerLevel}).
 *
 * <p>{@link Structure#afterPlace} is invoked once per chunk the structure's bounding box touches
 * (see {@code StructureStart#placeInChunk}), not once per structure - so the spawn roll is gated to
 * only run when the chunk currently being processed is the structure's own starting chunk, or a
 * multi-chunk graveyard would roll its 50% chance (and place a fresh batch of Graverobbers) once per
 * chunk it spans instead of once total.
 */
public final class FURGraveyardStructure extends FURJigsawStructure {
	public static final Codec<FURGraveyardStructure> CODEC = jigsawCodec(FURGraveyardStructure::new);

	/** 50% chance for the batch to happen at all. */
	private static final float SPAWN_CHANCE = 0.5F;
	private static final int MIN_COUNT = 2;
	private static final int MAX_COUNT = 4;

	public FURGraveyardStructure(Structure.StructureSettings settings, Holder<StructureTemplatePool> startPool, Optional<ResourceLocation> startJigsawName,
			int maxDepth, HeightProvider startHeight, boolean useExpansionHack, Optional<Heightmap.Types> projectStartToHeightmap, int maxDistanceFromCenter) {
		super(settings, startPool, startJigsawName, maxDepth, startHeight, useExpansionHack, projectStartToHeightmap, maxDistanceFromCenter);
	}

	@Override
	public void afterPlace(WorldGenLevel level, StructureManager structureManager, ChunkGenerator chunkGenerator, RandomSource random, BoundingBox box, ChunkPos chunkPos, PiecesContainer pieces) {
		if (pieces.isEmpty()) {
			return;
		}

		BlockPos originPos = pieces.pieces().get(0).getBoundingBox().getCenter();
		if (!chunkPos.equals(new ChunkPos(originPos))) {
			return; // afterPlace fires once per chunk the structure spans - only roll once, on its own starting chunk
		}

		if (random.nextFloat() >= SPAWN_CHANCE) {
			return;
		}

		// Only the part inside this chunk: the rest may not be placed yet, and would bury the mobs when it is.
		BoundingBox structureBox = pieces.calculateBoundingBox();
		int minX = Math.max(structureBox.minX(), box.minX());
		int maxX = Math.min(structureBox.maxX(), box.maxX());
		int minZ = Math.max(structureBox.minZ(), box.minZ());
		int maxZ = Math.min(structureBox.maxZ(), box.maxZ());
		int count = Mth.nextInt(random, MIN_COUNT, MAX_COUNT);

		for (int i = 0; i < count; i++) {
			int x = Mth.nextInt(random, minX, maxX);
			int z = Mth.nextInt(random, minZ, maxZ);
			// Not a *_WG heightmap: those are frozen before the features stage, so they miss the structure itself.
			int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);

			GraveRobberEntity graverobber = FUREntityRegistry.GRAVEROBBER.get().create(level.getLevel());
			if (graverobber == null) {
				continue;
			}

			graverobber.moveTo((double) x + 0.5D, y, (double) z + 0.5D, random.nextFloat() * 360.0F, 0.0F);
			graverobber.finalizeSpawn(level, level.getCurrentDifficultyAt(graverobber.blockPosition()), MobSpawnType.STRUCTURE, null, null);
			level.addFreshEntityWithPassengers(graverobber);
		}
	}

	public StructureType<?> type() {
		return FURStructureTypeRegistry.GRAVEYARD.get();
	}
}
