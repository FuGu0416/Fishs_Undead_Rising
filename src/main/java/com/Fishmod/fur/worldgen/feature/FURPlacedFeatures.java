package com.Fishmod.fur.worldgen.feature;

import net.minecraft.util.valueproviders.UniformInt;
import java.util.ArrayList;
import java.util.List;

import com.Fishmod.fur.init.FURBlockRegistry;
import com.Fishmod.fur.mod_LavaCow;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.EnvironmentScanPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

public class FURPlacedFeatures {

    // ── Resource Keys ─────────────────────────────────────────────────────────

    // Internal placement (used by MycelialMatPatchFeature)
    public static final ResourceKey<PlacedFeature> MYCELIAL_TENDRILS_PLACED =
            key("mycelial_tendrils_placed");

    // World-level placements (added to biome generation)
    public static final ResourceKey<PlacedFeature> MYCELIAL_MAT_PATCH =
            key("mycelial_mat_patch");
    public static final ResourceKey<PlacedFeature> MYCELIAL_MAT_CEILING_PATCH =
            key("mycelial_mat_ceiling_patch");
    public static final ResourceKey<PlacedFeature> LUMINOUS_FILAMENT =
            key("luminous_filament");
    public static final ResourceKey<PlacedFeature> LARGE_GLOW_SHROOM =
            key("large_glow_shroom");
    public static final ResourceKey<PlacedFeature> GIANT_GLIMMERCAP =
            key("giant_glimmercap");
    public static final ResourceKey<PlacedFeature> UNDERGROVE_FROGS =
            key("undergrove_frogs");
    public static final ResourceKey<PlacedFeature> UNDERGROVE_SURFACE_HINT =
            key("undergrove_surface_hint");
    public static final ResourceKey<PlacedFeature> EMBERWICK_WALL =
            key("emberwick_wall");
    public static final ResourceKey<PlacedFeature> LAKE_WATER =
            key("lake_water");
    public static final ResourceKey<PlacedFeature> SMALL_POOL =
            key("small_pool");
    public static final ResourceKey<PlacedFeature> GROTTO_STREAM =
            key("grotto_stream");
    public static final ResourceKey<PlacedFeature> GROTTO_RIVER =
            key("grotto_river");
    public static final ResourceKey<PlacedFeature> SPRING_WATER =
            key("spring_water");
    public static final ResourceKey<PlacedFeature> CAVE_FLOOR_SMOOTHER =
            key("cave_floor_smoother");

    // Carrion Hollow
    public static final ResourceKey<PlacedFeature> CARRION_MUD_FLOOR =
            key("carrion_mud_floor");
    public static final ResourceKey<PlacedFeature> CARRION_FOSSIL =
            key("carrion_fossil");

    // ── Grotto-scale room heuristic ──────────────────────────────────────────
    // Vanilla's carving mask merges every carver registered to the AIR step, so a
    // PlacementModifier has no way to ask "did FURLuminousGrottoCarver dig this air, or
    // one of the default cave/canyon carvers?". This approximates it geometrically instead:
    // the grotto's blob ellipsoids are ~4-14 blocks tall at their thickest (nooks up to 14,
    // wide-flat lobes down to ~4-7 - see FURLuminousGrottoCarver), while the vanilla cave/
    // canyon carvers layered into this biome alongside it produce mostly narrow, low-ceiling
    // tunnels. Requiring several blocks of open headroom above the floor lets giant mushrooms
    // take root in grotto rooms while filtering out most default-carver tunnel floors.
    private static final int GROTTO_ROOM_HEADROOM = 4;

    private static BlockPredicate minHeadroomAbove(int extraAirBlocks) {
        BlockPredicate[] checks = new BlockPredicate[extraAirBlocks];
        for (int i = 0; i < extraAirBlocks; i++) {
            checks[i] = BlockPredicate.matchesBlocks(new BlockPos(0, i + 1, 0), Blocks.AIR);
        }
        return BlockPredicate.allOf(checks);
    }

    /** Top of the height band searched for caves; both biomes lie well below the surface. */
    private static final int MAX_Y = 64;

    /** Scatters over the chunk and lands on the block above a cave floor (needs a ceiling within reach). */
    private static List<PlacementModifier> onCaveFloor(List<PlacementModifier> frequency, PlacementModifier... filters) {
        List<PlacementModifier> placement = new ArrayList<>(frequency);
        placement.add(InSquarePlacement.spread());
        placement.add(HeightRangePlacement.uniform(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(MAX_Y)));
        placement.add(EnvironmentScanPlacement.scanningFor(
                Direction.UP, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 32));
        placement.add(RandomOffsetPlacement.vertical(ConstantInt.of(-1)));
        placement.add(EnvironmentScanPlacement.scanningFor(
                Direction.DOWN, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 32));
        placement.add(RandomOffsetPlacement.vertical(ConstantInt.of(1)));
        placement.addAll(List.of(filters));
        placement.add(BiomeFilter.biome());
        return placement;
    }

    // ── Bootstrap ─────────────────────────────────────────────────────────────

    public static void bootstrap(BootstapContext<PlacedFeature> context) {
        var features = context.lookup(Registries.CONFIGURED_FEATURE);

        // ── Internal: Mycelial Tendrils simple-block ──────────────────────────
        context.register(MYCELIAL_TENDRILS_PLACED,
                new PlacedFeature(
                        features.getOrThrow(FURConfiguredFeatures.MYCELIAL_TENDRILS_SIMPLE),
                        List.of(PlacementUtils.isEmpty())));

        // ── World: Emberwick Fungus on cave walls ─────────────────────────────
        context.register(EMBERWICK_WALL,
                new PlacedFeature(
                        features.getOrThrow(FURConfiguredFeatures.EMBERWICK_WALL),
                        List.of(
                                CountPlacement.of(UniformInt.of(100, 120)),
                                InSquarePlacement.spread(),
                                HeightRangePlacement.uniform(
                                        VerticalAnchor.absolute(-54),
                                        VerticalAnchor.absolute(48)),
                                BiomeFilter.biome())));

        // ── World: Mycelial Mat patch (floor) ─────────────────────────────────
        // Double-scan ensures underground.
        context.register(MYCELIAL_MAT_PATCH,
                new PlacedFeature(
                        features.getOrThrow(FURConfiguredFeatures.MYCELIAL_MAT_PATCH),
                        onCaveFloor(List.of(CountPlacement.of(170)))));

        // ── World: Mycelial Mat ceiling patch ─────────────────────────────────
        // Mirrors MYCELIAL_MAT_PATCH but anchors to the cave ceiling. Runs before
        // LUMINOUS_FILAMENT so the mat is present when filament checks for it.
        context.register(MYCELIAL_MAT_CEILING_PATCH,
                new PlacedFeature(
                        features.getOrThrow(FURConfiguredFeatures.MYCELIAL_MAT_CEILING_PATCH),
                        List.of(
                                CountPlacement.of(170),
                                InSquarePlacement.spread(),
                                HeightRangePlacement.uniform(
                                        VerticalAnchor.absolute(-64),
                                        VerticalAnchor.absolute(MAX_Y)),
                                EnvironmentScanPlacement.scanningFor(
                                        Direction.DOWN,
                                        BlockPredicate.solid(),
                                        BlockPredicate.ONLY_IN_AIR_PREDICATE,
                                        32),
                                RandomOffsetPlacement.vertical(ConstantInt.of(1)),
                                EnvironmentScanPlacement.scanningFor(
                                        Direction.UP,
                                        BlockPredicate.solid(),
                                        BlockPredicate.ONLY_IN_AIR_PREDICATE,
                                        32),
                                RandomOffsetPlacement.vertical(ConstantInt.of(-1)),
                                BiomeFilter.biome()
                        )));

        // ── World: Luminous Filament (ceiling vines) ──────────────────────────
        // Requires the ceiling block to be mycelial_mat — like cave vines growing
        // only from moss blocks. MYCELIAL_MAT_CEILING_PATCH must run first.
        context.register(LUMINOUS_FILAMENT,
                new PlacedFeature(
                        features.getOrThrow(FURConfiguredFeatures.LUMINOUS_FILAMENT),
                        List.of(
                                CountPlacement.of(255),
                                InSquarePlacement.spread(),
                                HeightRangePlacement.uniform(
                                        VerticalAnchor.absolute(-64),
                                        VerticalAnchor.absolute(MAX_Y)),
                                EnvironmentScanPlacement.scanningFor(
                                        Direction.UP,
                                        BlockPredicate.solid(),
                                        BlockPredicate.ONLY_IN_AIR_PREDICATE,
                                        12),
                                RandomOffsetPlacement.vertical(ConstantInt.of(-1)),
                                BlockPredicateFilter.forPredicate(
                                        BlockPredicate.matchesBlocks(
                                                new BlockPos(0, 1, 0),
                                                FURBlockRegistry.MYCELIAL_MAT.get())),
                                BiomeFilter.biome()
                        )));

        // ── World: Large Glow Shroom cluster ──────────────────────────────────
        // Places the glow-shroom CLUSTER (mushroom + a vegetation clump around it), not a
        // bare mushroom, so every giant glow shroom comes with its own patch of plants.
        //
        // Dense on purpose (warped-forest-style stands); the headroom filter keeps them in grotto rooms.
        // CountPlacement's codec caps at 256. Going over it does not fail runData, it silently leaves the
        // JSON unwritten, and worlds then crash on load with "Unbound values in registry".
        context.register(LARGE_GLOW_SHROOM,
                new PlacedFeature(
                        features.getOrThrow(FURConfiguredFeatures.LUMINOUS_CLUSTER_GLOWSHROOM),
                        onCaveFloor(List.of(CountPlacement.of(171)),
                                BlockPredicateFilter.forPredicate(
                                        BlockPredicate.allOf(
                                                BlockPredicate.matchesBlocks(
                                                        new BlockPos(0, -1, 0),
                                                        FURBlockRegistry.MYCELIAL_MAT.get()),
                                                minHeadroomAbove(GROTTO_ROOM_HEADROOM))))));

        // ── World: Giant Glimmercap cluster ───────────────────────────────────
        // Same placement strategy as the glow shroom, and likewise places the glimmercap
        // CLUSTER (mushroom + vegetation clump) so every giant glimmercap has its patch.
        context.register(GIANT_GLIMMERCAP,
                new PlacedFeature(
                        features.getOrThrow(FURConfiguredFeatures.LUMINOUS_CLUSTER_GLIMMERCAP),
                        onCaveFloor(List.of(CountPlacement.of(171)),
                                BlockPredicateFilter.forPredicate(
                                        BlockPredicate.allOf(
                                                BlockPredicate.matchesBlocks(
                                                        new BlockPos(0, -1, 0),
                                                        FURBlockRegistry.MYCELIAL_MAT.get()),
                                                minHeadroomAbove(GROTTO_ROOM_HEADROOM))))));

        // ── World: Underground water lake ─────────────────────────────────────
        // Once every ~9 chunks on average, anywhere in the cave height band.
        context.register(LAKE_WATER,
                new PlacedFeature(
                        features.getOrThrow(FURConfiguredFeatures.LAKE_WATER),
                        List.of(
                                RarityFilter.onAverageOnceEvery(9),
                                InSquarePlacement.spread(),
                                HeightRangePlacement.uniform(
                                        VerticalAnchor.absolute(-64),
                                        VerticalAnchor.absolute(56)),
                                BiomeFilter.biome()
                        )));

        // ── World: Small shallow pool ─────────────────────────────────────────
        // 4 attempts per chunk, each kept half the time (~2/chunk); floor-scanning
        // ensures placement on actual cave floor surfaces.
        context.register(SMALL_POOL,
                new PlacedFeature(
                        features.getOrThrow(FURConfiguredFeatures.SMALL_POOL),
                        onCaveFloor(List.of(CountPlacement.of(4), RarityFilter.onAverageOnceEvery(2)))));

        // ── World: Grotto river (Luminous Undergrove) ─────────────────────────
        // No modifiers: runs exactly once per chunk and checks the biome per column itself.
        context.register(GROTTO_RIVER,
                new PlacedFeature(features.getOrThrow(FURConfiguredFeatures.GROTTO_RIVER), List.of()));

        // ── World: Grotto stream (meandering still-water river) ───────────────
        // Floor-scanning lands it on the cave floor, then the feature traces a winding water
        // channel from there (kept local to avoid far-chunk writes).
        context.register(GROTTO_STREAM,
                new PlacedFeature(
                        features.getOrThrow(FURConfiguredFeatures.GROTTO_STREAM),
                        onCaveFloor(List.of(RarityFilter.onAverageOnceEvery(12)))));

        // ── World: Cave floor smoother ────────────────────────────────────────
        // Registered in RAW_GENERATION (the step before LAKES) so
        // the ramp blocks are present when mat patches and small pools are placed.
        // 2 attempts per chunk, each covering a 17×17 area.
        context.register(CAVE_FLOOR_SMOOTHER,
                new PlacedFeature(
                        features.getOrThrow(FURConfiguredFeatures.CAVE_FLOOR_SMOOTHER),
                        onCaveFloor(List.of(CountPlacement.of(2)))));

        // ── World: Underground water spring ───────────────────────────────────
        // ~17 spring attempts per chunk, spread across the full cave height band.
        context.register(SPRING_WATER,
                new PlacedFeature(
                        features.getOrThrow(FURConfiguredFeatures.SPRING_WATER),
                        List.of(
                                CountPlacement.of(17),
                                InSquarePlacement.spread(),
                                HeightRangePlacement.uniform(
                                        VerticalAnchor.absolute(-64),
                                        VerticalAnchor.absolute(MAX_Y)),
                                BiomeFilter.biome()
                        )));

        // ── World: Luminous floor clusters ────────────────────────────────────
        // Rare, dense hero clusters instead of a uniform per-chunk scatter. The dark
        // space between clusters is intentional. Floor vegetation is no longer a
        // standalone placed feature — it now grows as a clump around each giant mushroom
        // (see LARGE_GLOW_SHROOM / GIANT_GLIMMERCAP above, which place the cluster features).

        // ── World: Undergrove frogs ───────────────────────────────────────────
        // 2 attempts per chunk; only a few percent of them land on a cave floor inside the biome.
        context.register(UNDERGROVE_FROGS,
                new PlacedFeature(
                        features.getOrThrow(FURConfiguredFeatures.UNDERGROVE_FROGS),
                        onCaveFloor(List.of(CountPlacement.of(2)))));

        // ── World: Undergrove surface hint patch ──────────────────────────────
        // 2% chance per chunk (RarityFilter 1-in-50 - 10% of the original 1-in-5/20%) to stamp the
        // same mat+cluster combo the Undergrove Heart item places, but on the OVERWORLD SURFACE
        // directly above wherever this chunk's Luminous Undergrove pocket is — a visible hint that
        // the biome exists underground here. Deliberately has NO BiomeFilter: the surface position is
        // essentially never actually inside Luminous Undergrove (a cave-only biome), so filtering by
        // biome would always reject it. Registering this on the biome's own feature list already
        // gates it correctly — it only ever runs for chunks where Luminous Undergrove is present
        // somewhere underground, since that's the only time the biome's feature list executes at all.
        context.register(UNDERGROVE_SURFACE_HINT,
                new PlacedFeature(
                        features.getOrThrow(FURConfiguredFeatures.UNDERGROVE_SURFACE_HINT),
                        List.of(
                                RarityFilter.onAverageOnceEvery(50),
                                InSquarePlacement.spread(),
                                PlacementUtils.HEIGHTMAP_WORLD_SURFACE
                        )));

        // ── World: Carrion Hollow floor mud blanket ───────────────────────────
        // Same dense floor-scanning placement as MYCELIAL_MAT_PATCH so the mud
        // blankets the floor just as thoroughly as the mycelial mat does in Luminous Undergrove.
        context.register(CARRION_MUD_FLOOR,
                new PlacedFeature(
                        features.getOrThrow(FURConfiguredFeatures.CARRION_MUD_FLOOR),
                        onCaveFloor(List.of(CountPlacement.of(170)))));

        // ── World: Carrion Hollow nether-fossil bone piles ────────────────────
        // 2 attempts per chunk, each kept 1-in-9 on average; attempts that miss a cave are lost.
        context.register(CARRION_FOSSIL,
                new PlacedFeature(
                        features.getOrThrow(FURConfiguredFeatures.CARRION_FOSSIL),
                        onCaveFloor(List.of(CountPlacement.of(2), RarityFilter.onAverageOnceEvery(9)))));
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private static ResourceKey<PlacedFeature> key(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE,
                new ResourceLocation(mod_LavaCow.MODID, name));
    }
}
