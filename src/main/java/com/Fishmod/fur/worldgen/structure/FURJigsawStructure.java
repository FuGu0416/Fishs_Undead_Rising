package com.Fishmod.fur.worldgen.structure;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

/**
 * Same JSON schema and placement behaviour as {@code minecraft:jigsaw} (whose class is final), as a base
 * for structures that need their own {@link #afterPlace} pass.
 */
public abstract class FURJigsawStructure extends Structure {
	private final Holder<StructureTemplatePool> startPool;
	private final Optional<ResourceLocation> startJigsawName;
	private final int maxDepth;
	private final HeightProvider startHeight;
	private final boolean useExpansionHack;
	private final Optional<Heightmap.Types> projectStartToHeightmap;
	private final int maxDistanceFromCenter;

	protected FURJigsawStructure(Structure.StructureSettings settings, Holder<StructureTemplatePool> startPool, Optional<ResourceLocation> startJigsawName,
			int maxDepth, HeightProvider startHeight, boolean useExpansionHack, Optional<Heightmap.Types> projectStartToHeightmap, int maxDistanceFromCenter) {
		super(settings);
		this.startPool = startPool;
		this.startJigsawName = startJigsawName;
		this.maxDepth = maxDepth;
		this.startHeight = startHeight;
		this.useExpansionHack = useExpansionHack;
		this.projectStartToHeightmap = projectStartToHeightmap;
		this.maxDistanceFromCenter = maxDistanceFromCenter;
	}

	@FunctionalInterface
	protected interface Factory<S extends FURJigsawStructure> {
		S create(Structure.StructureSettings settings, Holder<StructureTemplatePool> startPool, Optional<ResourceLocation> startJigsawName,
				int maxDepth, HeightProvider startHeight, boolean useExpansionHack, Optional<Heightmap.Types> projectStartToHeightmap, int maxDistanceFromCenter);
	}

	protected static <S extends FURJigsawStructure> Codec<S> jigsawCodec(Factory<S> factory) {
		return ExtraCodecs.validate(RecordCodecBuilder.<S>mapCodec((instance) -> instance.group(
				settingsCodec(instance),
				StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter((s) -> ((FURJigsawStructure) s).startPool),
				ResourceLocation.CODEC.optionalFieldOf("start_jigsaw_name").forGetter((s) -> ((FURJigsawStructure) s).startJigsawName),
				Codec.intRange(0, 7).fieldOf("size").forGetter((s) -> ((FURJigsawStructure) s).maxDepth),
				HeightProvider.CODEC.fieldOf("start_height").forGetter((s) -> ((FURJigsawStructure) s).startHeight),
				Codec.BOOL.fieldOf("use_expansion_hack").forGetter((s) -> ((FURJigsawStructure) s).useExpansionHack),
				Heightmap.Types.CODEC.optionalFieldOf("project_start_to_heightmap").forGetter((s) -> ((FURJigsawStructure) s).projectStartToHeightmap),
				Codec.intRange(1, 128).fieldOf("max_distance_from_center").forGetter((s) -> ((FURJigsawStructure) s).maxDistanceFromCenter))
				.apply(instance, factory::create)), FURJigsawStructure::verifyRange).codec();
	}

	private static <S extends FURJigsawStructure> DataResult<S> verifyRange(S structure) {
		int inflation = structure.terrainAdaptation() == TerrainAdjustment.NONE ? 0 : 12;
		return ((FURJigsawStructure) structure).maxDistanceFromCenter + inflation > 128
				? DataResult.error(() -> "Structure size including terrain adaptation must not exceed 128")
				: DataResult.success(structure);
	}

	@Override
	public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext context) {
		ChunkPos chunkPos = context.chunkPos();
		int y = this.startHeight.sample(context.random(), new WorldGenerationContext(context.chunkGenerator(), context.heightAccessor()));
		BlockPos blockPos = new BlockPos(chunkPos.getMinBlockX(), y, chunkPos.getMinBlockZ());
		return JigsawPlacement.addPieces(context, this.startPool, this.startJigsawName, this.maxDepth, blockPos, this.useExpansionHack, this.projectStartToHeightmap, this.maxDistanceFromCenter);
	}
}
