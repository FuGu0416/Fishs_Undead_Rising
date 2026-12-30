package com.Fishmod.fur.worldgen.feature;

import java.util.List;

import com.Fishmod.fur.block.LuminousFilamentBlock;
import com.Fishmod.fur.mod_LavaCow;
import com.Fishmod.fur.init.FURBlockRegistry;
import com.Fishmod.fur.init.FURFeatureRegistry;

import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.LakeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.HugeMushroomFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SpringConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.VegetationPatchConfiguration;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.material.Fluids;
import com.Fishmod.fur.block.MycelialTendrilsBlock;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class FURConfiguredFeatures {

    // ── Resource Keys ─────────────────────────────────────────────────────────

    /** Mycelial Mat patch — floor coverage, similar to Moss Block */
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYCELIAL_MAT_PATCH =
            key("mycelial_mat_patch");

    /** Mycelial Tendrils — single-block placement used by MYCELIAL_TENDRILS_PLACED */
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYCELIAL_TENDRILS_SIMPLE =
            key("mycelial_tendrils_simple");

    /** Wall-mounted Emberwick Fungus, singles and pairs (see EmberwickWallFeature) */
    public static final ResourceKey<ConfiguredFeature<?, ?>> EMBERWICK_WALL =
            key("emberwick_wall");

    /** Luminous Filament — ceiling-hanging vines, similar to Cave Vines */
    public static final ResourceKey<ConfiguredFeature<?, ?>> LUMINOUS_FILAMENT =
            key("luminous_filament");

    /** Large Glow Shroom — tree-like structure using LargeGlowShroomFeature */
    public static final ResourceKey<ConfiguredFeature<?, ?>> LARGE_GLOW_SHROOM =
            key("large_glow_shroom");

    /** Giant Glimmercap — flat brown-mushroom-shaped huge mushroom, reuses the same feature */
    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_GLIMMERCAP =
            key("giant_glimmercap");

    /** Shroom colonies (small, see ShroomColonyFeature); bonemeal, surface hint + glimmercap cluster */
    public static final ResourceKey<ConfiguredFeature<?, ?>> LUMINOUS_CLUSTER_PATCH_SMALL =
            key("luminous_cluster_patch_small");

    /** Shroom colonies (large, see ShroomColonyFeature); glow-shroom cluster */
    public static final ResourceKey<ConfiguredFeature<?, ?>> LUMINOUS_CLUSTER_PATCH_LARGE =
            key("luminous_cluster_patch_large");

    /** Glow-shroom cluster — HUGE_GLOWSHROOM centerpiece + large vegetation clump around it */
    public static final ResourceKey<ConfiguredFeature<?, ?>> LUMINOUS_CLUSTER_GLOWSHROOM =
            key("luminous_cluster_glowshroom");

    /** Glimmercap cluster — GIANT_GLIMMERCAP centerpiece + small vegetation clump around it */
    public static final ResourceKey<ConfiguredFeature<?, ?>> LUMINOUS_CLUSTER_GLIMMERCAP =
            key("luminous_cluster_glimmercap");

    /**
     * Surface hint patch — reuses the LUMINOUS_CLUSTER composition (same class as the giant-mushroom
     * clusters above) but with {@link #MYCELIAL_MAT_PATCH} as the "centerpiece" instead of a mushroom,
     * so a small mat patch grows on the overworld surface directly above a Luminous Undergrove pocket,
     * with the small vegetation clump seeded around it when the mat actually takes (same combo the
     * Undergrove Heart item places by hand — see {@link com.Fishmod.fur.item.UndergroveHeartItem}).
     */
    public static final ResourceKey<ConfiguredFeature<?, ?>> UNDERGROVE_SURFACE_HINT =
            key("undergrove_surface_hint");

    /** Initial frog population for new Luminous Undergrove chunks */
    public static final ResourceKey<ConfiguredFeature<?, ?>> UNDERGROVE_FROGS =
            key("undergrove_frogs");

    /** Mycelial Mat ceiling patch — places mat on cave ceilings (no inner vegetation) */
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYCELIAL_MAT_CEILING_PATCH =
            key("mycelial_mat_ceiling_patch");

    /** Underground water lake */
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAKE_WATER =
            key("lake_water");

    /** Small shallow pool on cave floor (4×4–6×6, depth 1–2) */
    public static final ResourceKey<ConfiguredFeature<?, ?>> SMALL_POOL =
            key("small_pool");

    /** Meandering still-water stream ("river") along the grotto floor */
    public static final ResourceKey<ConfiguredFeature<?, ?>> GROTTO_STREAM =
            key("grotto_stream");

    /** Luminous Undergrove continuous underground river (see GrottoRiverFeature) */
    public static final ResourceKey<ConfiguredFeature<?, ?>> GROTTO_RIVER =
            key("grotto_river");

    /** Cave floor smoother — fills height transitions between carver sections */
    public static final ResourceKey<ConfiguredFeature<?, ?>> CAVE_FLOOR_SMOOTHER =
            key("cave_floor_smoother");

    /** Underground water spring */
    public static final ResourceKey<ConfiguredFeature<?, ?>> SPRING_WATER =
            key("spring_water");

    /** Carrion Hollow floor mud blanket (PLACEHOLDER block) */
    public static final ResourceKey<ConfiguredFeature<?, ?>> CARRION_MUD_FLOOR =
            key("carrion_mud_floor");

    /** Carrion Hollow nether-fossil bone piles */
    public static final ResourceKey<ConfiguredFeature<?, ?>> CARRION_FOSSIL =
            key("carrion_fossil");

    // ── Bootstrap ─────────────────────────────────────────────────────────────

    public static void bootstrap(BootstapContext<ConfiguredFeature<?, ?>> context) {

        // ── Mycelial Mat patch (floor) ────────────────────────────────────────
        // Uses a custom feature so the patch boundary is an organic blob rather
        // than the rectangular shape produced by vanilla VegetationPatch.
        // Plant seeding is handled by the separate LUMINOUS_CLUSTER placed feature.
        context.register(MYCELIAL_MAT_PATCH, new ConfiguredFeature<>(
                FURFeatureRegistry.MYCELIAL_MAT_PATCH.get(),
                NoneFeatureConfiguration.INSTANCE
        ));

        // ── Mycelial Tendrils (seeded by MycelialMatPatchFeature) ─────────────
        context.register(MYCELIAL_TENDRILS_SIMPLE, new ConfiguredFeature<>(
                Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(
                        new WeightedStateProvider(
                                SimpleWeightedRandomList.<BlockState>builder()
                                        .add(FURBlockRegistry.MYCELIAL_TENDRILS.get().defaultBlockState().setValue(MycelialTendrilsBlock.VARIANT, 0), 1)
                                        .add(FURBlockRegistry.MYCELIAL_TENDRILS.get().defaultBlockState().setValue(MycelialTendrilsBlock.VARIANT, 1), 1)
                                        .build()))));

        context.register(UNDERGROVE_FROGS, new ConfiguredFeature<>(
                FURFeatureRegistry.UNDERGROVE_FROGS.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(EMBERWICK_WALL, new ConfiguredFeature<>(
                FURFeatureRegistry.EMBERWICK_WALL.get(), NoneFeatureConfiguration.INSTANCE));

        // ── Luminous Filament (ceiling vines, similar to Cave Vines) ──────────
        // Three-layer column hanging DOWN from the ceiling:
        //   UPPER (1 block)  — the segment touching the solid ceiling
        //   MIDDLE (0–6 blocks) — the body; total chain length = 2–8 blocks
        //   LOWER (1 block)  — the dangling tip
        context.register(LUMINOUS_FILAMENT, new ConfiguredFeature<>(
                Feature.BLOCK_COLUMN,
                new net.minecraft.world.level.levelgen.feature.configurations.BlockColumnConfiguration(
                        List.of(
                                new net.minecraft.world.level.levelgen.feature.configurations
                                        .BlockColumnConfiguration.Layer(
                                        ConstantInt.of(1),
                                        BlockStateProvider.simple(FURBlockRegistry.LUMINOUS_FILAMENT.get()
                                                .defaultBlockState()
                                                .setValue(LuminousFilamentBlock.SEGMENT, LuminousFilamentBlock.Segment.UPPER))),
                                new net.minecraft.world.level.levelgen.feature.configurations
                                        .BlockColumnConfiguration.Layer(
                                        UniformInt.of(0, 6),
                                        BlockStateProvider.simple(FURBlockRegistry.LUMINOUS_FILAMENT.get()
                                                .defaultBlockState()
                                                .setValue(LuminousFilamentBlock.SEGMENT, LuminousFilamentBlock.Segment.MIDDLE))),
                                new net.minecraft.world.level.levelgen.feature.configurations
                                        .BlockColumnConfiguration.Layer(
                                        ConstantInt.of(1),
                                        BlockStateProvider.simple(FURBlockRegistry.LUMINOUS_FILAMENT.get()
                                                .defaultBlockState()
                                                .setValue(LuminousFilamentBlock.SEGMENT, LuminousFilamentBlock.Segment.LOWER)))
                        ),
                        Direction.DOWN,
                        BlockPredicate.ONLY_IN_AIR_PREDICATE,
                        true   // prioritise tip (removes from top when space-limited)
                )));

        // ── Large Glow Shroom (tree-like structure) ───────────────────────────
        context.register(LARGE_GLOW_SHROOM, new ConfiguredFeature<>(
                FURFeatureRegistry.HUGE_GLOWSHROOM.get(),
                new HugeMushroomFeatureConfiguration(
                        // Cap provider — uses glowshroom_block_cap
                        BlockStateProvider.simple(FURBlockRegistry.GLOWSHROOM_BLOCK_CAP.get()),
                        // Stem provider — uses glowshroom_block_stem
                        BlockStateProvider.simple(FURBlockRegistry.GLOWSHROOM_BLOCK_STEM.get()),
                        3  // foliageRadius — side height of the cap skirt
                )));

        // ── Giant Glimmercap (flat brown-mushroom-shaped huge mushroom) ───────
        // Dedicated feature with a wide, flat single-layer cap (vanilla giant brown
        // mushroom silhouette), built from the glimmercap cap/stem blocks.
        context.register(GIANT_GLIMMERCAP, new ConfiguredFeature<>(
                FURFeatureRegistry.HUGE_GLIMMERCAP.get(),
                new HugeMushroomFeatureConfiguration(
                        BlockStateProvider.simple(FURBlockRegistry.GLIMMERCAP_BLOCK_CAP.get()),
                        BlockStateProvider.simple(FURBlockRegistry.GLIMMERCAP_BLOCK_STEM.get()),
                        3  // foliageRadius — unused by the flat cap
                )));

        // ── Mycelial Mat ceiling patch ────────────────────────────────────────
        // VegetationPatch(CEILING): covers cave ceilings with mycelial_mat.
        // Luminous filament uses a separate placed feature that checks for mat overhead.
        context.register(MYCELIAL_MAT_CEILING_PATCH, new ConfiguredFeature<>(
                Feature.VEGETATION_PATCH,
                new VegetationPatchConfiguration(
                        com.Fishmod.fur.data.providers.FURBlockTagsProvider.MAT_REPLACEABLE,
                        BlockStateProvider.simple(FURBlockRegistry.MYCELIAL_MAT.get()),
                        noVegetation(),
                        CaveSurface.CEILING,
                        ConstantInt.of(1),
                        0.4F,
                        3,
                        0.0F,
                        UniformInt.of(2, 5),
                        0.0F
                )));

        // ── Underground water lake ────────────────────────────────────────────
        context.register(LAKE_WATER, new ConfiguredFeature<>(
                Feature.LAKE,
                new LakeFeature.Configuration(
                        BlockStateProvider.simple(Blocks.WATER.defaultBlockState()),
                        BlockStateProvider.simple(Blocks.STONE.defaultBlockState())
                )));

        // ── Small shallow pool ────────────────────────────────────────────────
        context.register(SMALL_POOL, new ConfiguredFeature<>(
                FURFeatureRegistry.SMALL_POOL.get(),
                NoneFeatureConfiguration.INSTANCE
        ));

        // ── Grotto stream (meandering still-water river) ──────────────────────
        context.register(GROTTO_STREAM, new ConfiguredFeature<>(
                FURFeatureRegistry.GROTTO_STREAM.get(),
                NoneFeatureConfiguration.INSTANCE
        ));

        context.register(GROTTO_RIVER, new ConfiguredFeature<>(
                FURFeatureRegistry.GROTTO_RIVER.get(),
                NoneFeatureConfiguration.INSTANCE
        ));

        // ── Cave floor smoother ───────────────────────────────────────────────
        context.register(CAVE_FLOOR_SMOOTHER, new ConfiguredFeature<>(
                FURFeatureRegistry.CAVE_FLOOR_SMOOTHER.get(),
                NoneFeatureConfiguration.INSTANCE
        ));

        // ── Underground water spring ──────────────────────────────────────────
        context.register(SPRING_WATER, new ConfiguredFeature<>(
                Feature.SPRING,
                new SpringConfiguration(
                        Fluids.WATER.defaultFluidState(),
                        true, 4, 1,
                        HolderSet.direct(
                                Block::builtInRegistryHolder,
                                Blocks.STONE, Blocks.GRANITE, Blocks.DIORITE, Blocks.ANDESITE,
                                Blocks.DEEPSLATE, Blocks.CALCITE, Blocks.TUFF, Blocks.GRAVEL
                        )
                )));

        // ── Carrion Hollow: floor mud blanket (PLACEHOLDER block) ─────────────
        // Vanilla VEGETATION_PATCH: replaces MAT_REPLACEABLE floor blocks with mud, no companion plant.
        context.register(CARRION_MUD_FLOOR, new ConfiguredFeature<>(
                Feature.VEGETATION_PATCH,
                new VegetationPatchConfiguration(
                        com.Fishmod.fur.data.providers.FURBlockTagsProvider.MAT_REPLACEABLE,
                        BlockStateProvider.simple(Blocks.MUD),
                        noVegetation(),
                        CaveSurface.FLOOR,
                        ConstantInt.of(1),
                        0.6F,
                        5,
                        0.0F,
                        UniformInt.of(3, 6),
                        0.8F
                )));

        // ── Carrion Hollow: nether-fossil bone piles ──────────────────────────
        context.register(CARRION_FOSSIL, new ConfiguredFeature<>(
                FURFeatureRegistry.CARRION_FOSSIL.get(),
                NoneFeatureConfiguration.INSTANCE
        ));

        // ── Shroom colonies (the growth around each giant mushroom) ───────────
        // Groups of one species close to the stem (see ShroomColonyFeature). Two sizes so the
        // glow-shroom and glimmercap clusters look different. The small one is also what the
        // Undergrove Heart, mat bonemeal and the surface hint grow.
        context.register(LUMINOUS_CLUSTER_PATCH_SMALL, new ConfiguredFeature<>(
                FURFeatureRegistry.SHROOM_COLONY.get(),
                new net.minecraft.world.level.levelgen.feature.configurations.CountConfiguration(UniformInt.of(3, 4))));

        context.register(LUMINOUS_CLUSTER_PATCH_LARGE, new ConfiguredFeature<>(
                FURFeatureRegistry.SHROOM_COLONY.get(),
                new net.minecraft.world.level.levelgen.feature.configurations.CountConfiguration(UniformInt.of(5, 6))));

        // Each giant mushroom IS a cluster: the mushroom centerpiece at the origin +
        // a dense clump of mixed plants around it (see LuminousClusterFeature, which
        // only grows the clump where the mushroom actually placed). These replace the
        // bare huge-mushroom features in the biome's giant-mushroom placements.
        context.register(LUMINOUS_CLUSTER_GLOWSHROOM, new ConfiguredFeature<>(
                FURFeatureRegistry.LUMINOUS_CLUSTER.get(),
                new com.Fishmod.fur.worldgen.feature.LuminousClusterConfiguration(
                        context.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(LARGE_GLOW_SHROOM),
                        context.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(LUMINOUS_CLUSTER_PATCH_LARGE))));

        context.register(LUMINOUS_CLUSTER_GLIMMERCAP, new ConfiguredFeature<>(
                FURFeatureRegistry.LUMINOUS_CLUSTER.get(),
                new com.Fishmod.fur.worldgen.feature.LuminousClusterConfiguration(
                        context.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(GIANT_GLIMMERCAP),
                        context.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(LUMINOUS_CLUSTER_PATCH_SMALL))));

        // ── Surface hint patch (same LUMINOUS_CLUSTER composition, mat patch as centerpiece) ──
        context.register(UNDERGROVE_SURFACE_HINT, new ConfiguredFeature<>(
                FURFeatureRegistry.LUMINOUS_CLUSTER.get(),
                new com.Fishmod.fur.worldgen.feature.LuminousClusterConfiguration(
                        context.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(MYCELIAL_MAT_PATCH),
                        context.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(LUMINOUS_CLUSTER_PATCH_SMALL))));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** VegetationPatchConfiguration requires a vegetation feature even when its chance is 0. */
    private static Holder<PlacedFeature> noVegetation() {
        return PlacementUtils.inlinePlaced(Feature.NO_OP, NoneFeatureConfiguration.INSTANCE);
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> key(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE,
                new ResourceLocation(mod_LavaCow.MODID, name));
    }
}
