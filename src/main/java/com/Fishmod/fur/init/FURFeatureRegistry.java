package com.Fishmod.fur.init;

import com.Fishmod.fur.mod_LavaCow;
import com.Fishmod.fur.worldgen.feature.CarrionFossilFeature;
import com.Fishmod.fur.worldgen.feature.CaveFloorSmootherFeature;
import com.Fishmod.fur.worldgen.feature.EmberwickWallFeature;
import com.Fishmod.fur.worldgen.feature.GiantGlimmercapFeature;
import com.Fishmod.fur.worldgen.feature.GrottoRiverFeature;
import com.Fishmod.fur.worldgen.feature.GrottoStreamFeature;
import com.Fishmod.fur.worldgen.feature.LargeGlowShroomFeature;
import com.Fishmod.fur.worldgen.feature.LuminousClusterConfiguration;
import com.Fishmod.fur.worldgen.feature.LuminousClusterFeature;
import com.Fishmod.fur.worldgen.feature.MycelialMatPatchFeature;
import com.Fishmod.fur.worldgen.feature.SmallPoolFeature;
import com.Fishmod.fur.worldgen.feature.UndergroveFrogsFeature;
import com.Fishmod.fur.worldgen.feature.ShroomColonyFeature;

import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.HugeMushroomFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class FURFeatureRegistry {
	public static final DeferredRegister<Feature<?>> DEF_REG = DeferredRegister.create(ForgeRegistries.FEATURES, mod_LavaCow.MODID);

	public static final RegistryObject<Feature<HugeMushroomFeatureConfiguration>> HUGE_GLOWSHROOM = DEF_REG.register("huge_glowshroom",
			() -> new LargeGlowShroomFeature(HugeMushroomFeatureConfiguration.CODEC));

	public static final RegistryObject<Feature<HugeMushroomFeatureConfiguration>> HUGE_GLIMMERCAP = DEF_REG.register("huge_glimmercap",
			() -> new GiantGlimmercapFeature(HugeMushroomFeatureConfiguration.CODEC));

	public static final RegistryObject<Feature<NoneFeatureConfiguration>> SMALL_POOL = DEF_REG.register("small_pool",
			() -> new SmallPoolFeature(NoneFeatureConfiguration.CODEC));

	public static final RegistryObject<Feature<NoneFeatureConfiguration>> GROTTO_STREAM = DEF_REG.register("grotto_stream",
			() -> new GrottoStreamFeature(NoneFeatureConfiguration.CODEC));

	public static final RegistryObject<Feature<NoneFeatureConfiguration>> MYCELIAL_MAT_PATCH = DEF_REG.register("mycelial_mat_patch",
			() -> new MycelialMatPatchFeature(NoneFeatureConfiguration.CODEC));

	public static final RegistryObject<Feature<NoneFeatureConfiguration>> CAVE_FLOOR_SMOOTHER = DEF_REG.register("cave_floor_smoother",
			() -> new CaveFloorSmootherFeature(NoneFeatureConfiguration.CODEC));

	// Hero-cluster feature: centerpiece + dense surrounding patch, for the
	// Luminous Undergrove floor flora "focal point" clusters.
	public static final RegistryObject<Feature<LuminousClusterConfiguration>> LUMINOUS_CLUSTER = DEF_REG.register("luminous_cluster",
			() -> new LuminousClusterFeature(LuminousClusterConfiguration.CODEC));

	public static final RegistryObject<Feature<net.minecraft.world.level.levelgen.feature.configurations.CountConfiguration>> SHROOM_COLONY = DEF_REG.register("shroom_colony",
			() -> new ShroomColonyFeature(net.minecraft.world.level.levelgen.feature.configurations.CountConfiguration.CODEC));

	public static final RegistryObject<Feature<NoneFeatureConfiguration>> EMBERWICK_WALL = DEF_REG.register("emberwick_wall",
			() -> new EmberwickWallFeature(NoneFeatureConfiguration.CODEC));

	public static final RegistryObject<Feature<NoneFeatureConfiguration>> GROTTO_RIVER = DEF_REG.register("grotto_river",
			() -> new GrottoRiverFeature(NoneFeatureConfiguration.CODEC));

	public static final RegistryObject<Feature<NoneFeatureConfiguration>> UNDERGROVE_FROGS = DEF_REG.register("undergrove_frogs",
			() -> new UndergroveFrogsFeature(NoneFeatureConfiguration.CODEC));

	// Carrion Hollow — places a vanilla nether-fossil bone pile without the sea-level
	// restriction baked into the real minecraft:nether_fossil structure.
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> CARRION_FOSSIL = DEF_REG.register("carrion_fossil",
			() -> new CarrionFossilFeature(NoneFeatureConfiguration.CODEC));
}
