package com.Fishmod.fur.init;

import com.Fishmod.fur.mod_LavaCow;
import com.Fishmod.fur.entities.OsvermisEntity;
import com.Fishmod.fur.entities.CactyrantEntity;
import com.Fishmod.fur.entities.CadavoarEntity;
import com.Fishmod.fur.entities.FogletEntity;
import com.Fishmod.fur.entities.ForsakenEntity;
import com.Fishmod.fur.entities.GhoulEntity;
import com.Fishmod.fur.entities.GraveRobberEntity;
import com.Fishmod.fur.entities.ImpEntity;
import com.Fishmod.fur.entities.IsnachiEntity;
import com.Fishmod.fur.entities.LavaCowEntity;
import com.Fishmod.fur.entities.MummyLordEntity;
import com.Fishmod.fur.entities.ParasiteEntity;
import com.Fishmod.fur.entities.ShroomLordEntity;
import com.Fishmod.fur.entities.SkeletonKingEntity;
import com.Fishmod.fur.entities.UndertakerEntity;
import com.Fishmod.fur.data.providers.FURBiomeTagsProvider;
import com.Fishmod.fur.entities.WendigoEntity;
import com.Fishmod.fur.entities.aquatic.LampreyEntity;
import com.Fishmod.fur.entities.aquatic.PiranhaEntity;
import com.Fishmod.fur.entities.aquatic.SwarmerEntity;
import com.Fishmod.fur.entities.aquatic.UndeadFishEntity;
import com.Fishmod.fur.entities.floating.AvatonEntity;
import com.Fishmod.fur.entities.floating.BansheeEntity;
import com.Fishmod.fur.entities.floating.FloatingMobEntity;
import com.Fishmod.fur.entities.floating.SeaHagEntity;
import com.Fishmod.fur.entities.floating.WraithEntity;
import com.Fishmod.fur.entities.flying.BeelzebubEntity;
import com.Fishmod.fur.entities.flying.EnigmothEntity;
import com.Fishmod.fur.entities.flying.VoidGliderEntity;
import com.Fishmod.fur.entities.flying.PteraEntity;
import com.Fishmod.fur.entities.flying.VespaEntity;
import com.Fishmod.fur.entities.flying.FlareflyEntity;
import com.Fishmod.fur.entities.projectiles.AcidJetEntity;
import com.Fishmod.fur.entities.projectiles.BasicBombEntity;
import com.Fishmod.fur.entities.projectiles.CactusThornEntity;
import com.Fishmod.fur.entities.projectiles.FlameJetEntity;
import com.Fishmod.fur.entities.projectiles.DeathCoilEntity;
import com.Fishmod.fur.entities.projectiles.FURArrowEntity;
import com.Fishmod.fur.entities.projectiles.FangDaggerEntity;
import com.Fishmod.fur.entities.projectiles.MothScalesEntity;
import com.Fishmod.fur.entities.projectiles.SandBurstEntity;
import com.Fishmod.fur.entities.projectiles.SwarmerLauncherEntity;
import com.Fishmod.fur.entities.projectiles.LocustSwarmEntity;
import com.Fishmod.fur.entities.projectiles.MoltenGlobEntity;
import com.Fishmod.fur.entities.projectiles.MoltenPoolEntity;
import com.Fishmod.fur.entities.projectiles.SludgeJetEntity;
import com.Fishmod.fur.entities.projectiles.WarSmallFireballEntity;
import com.Fishmod.fur.entities.tameable.CactoidEntity;
import com.Fishmod.fur.entities.tameable.CocoonEntity;
import com.Fishmod.fur.entities.tameable.MimicEntity;
import com.Fishmod.fur.entities.tameable.RavenEntity;
import com.Fishmod.fur.entities.tameable.SalamanderEntity;
import com.Fishmod.fur.entities.tameable.ScarabEntity;
import com.Fishmod.fur.entities.tameable.ShroomlingEntity;
import com.Fishmod.fur.entities.tameable.ScarecrowEntity;
import com.Fishmod.fur.entities.tameable.SpectralCutlassEntity;
import com.Fishmod.fur.entities.tameable.WetaEntity;
import com.Fishmod.fur.entities.misc.SpectralCutlassItemEntity;
import com.Fishmod.fur.entities.tameable.WispEntity;
import com.Fishmod.fur.entities.tameable.unburied.FrigidEntity;
import com.Fishmod.fur.entities.tameable.unburied.MummyEntity;
import com.Fishmod.fur.entities.tameable.unburied.MycosisEntity;
import com.Fishmod.fur.entities.tameable.unburied.UnburiedEntity;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Cod;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = mod_LavaCow.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
@SuppressWarnings({ "unchecked", "rawtypes" })
public class FUREntityRegistry {
	public static final DeferredRegister<EntityType<?>> DEF_REG = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, mod_LavaCow.MODID);
	
	public static final RegistryObject<EntityType<AvatonEntity>> AVATON = DEF_REG.register("avaton", () -> (EntityType<AvatonEntity>) EntityType.Builder.of(AvatonEntity::new, MobCategory.MONSTER).sized(1.25F, 1.5F).setTrackingRange(8).build("avaton"));
	public static final RegistryObject<EntityType<BansheeEntity>> BANSHEE = DEF_REG.register("banshee", () -> (EntityType<BansheeEntity>) EntityType.Builder.of(BansheeEntity::new, MobCategory.MONSTER).sized(0.75F, 1.75F).setTrackingRange(8).build("banshee"));
	public static final RegistryObject<EntityType<BeelzebubEntity>> BEELZEBUB = DEF_REG.register("beelzebub", () -> (EntityType<BeelzebubEntity>) EntityType.Builder.of(BeelzebubEntity::new, MobCategory.MONSTER).sized(1.6F, 1.0F).setTrackingRange(8).build("beelzebub"));
	public static final RegistryObject<EntityType<CocoonEntity>> BEELZEBUBPUPA = DEF_REG.register("beelzebubpupa", () -> (EntityType<CocoonEntity>) EntityType.Builder.of(CocoonEntity::new, MobCategory.MONSTER).sized(0.8F, 1.0F).setTrackingRange(8).build("beelzebubpupa"));
	public static final RegistryObject<EntityType<UndeadFishEntity>> BONE_TROUT = DEF_REG.register("bone_trout", () -> (EntityType<UndeadFishEntity>) EntityType.Builder.of(UndeadFishEntity::new, MobCategory.WATER_AMBIENT).sized(0.5F, 0.3F).setTrackingRange(4).build("bone_trout"));
	public static final RegistryObject<EntityType<CactoidEntity>> CACTOID = DEF_REG.register("cactoid", () -> (EntityType<CactoidEntity>) EntityType.Builder.of(CactoidEntity::new, MobCategory.MONSTER).sized(0.5F, 1.1F).setTrackingRange(8).build("cactoid"));
	public static final RegistryObject<EntityType<CactyrantEntity>> CACTYRANT = DEF_REG.register("cactyrant", () -> (EntityType<CactyrantEntity>) EntityType.Builder.of(CactyrantEntity::new, MobCategory.MONSTER).sized(1.3F, 2.8F).setTrackingRange(8).build("cactyrant"));
	public static final RegistryObject<EntityType<CadavoarEntity>> CADAVOAR = DEF_REG.register("cadavoar", () -> (EntityType<CadavoarEntity>) EntityType.Builder.of(CadavoarEntity::new, MobCategory.MONSTER).sized(1.6F, 1.8F).setTrackingRange(8).build("cadavoar"));
	public static final RegistryObject<EntityType<CocoonEntity>> COCOON = DEF_REG.register("cocoon", () -> (EntityType<CocoonEntity>) EntityType.Builder.of(CocoonEntity::new, MobCategory.MONSTER).sized(0.8F, 1.0F).setTrackingRange(8).build("cocoon"));
	public static final RegistryObject<EntityType<EnigmothEntity>> ENIGMOTH = DEF_REG.register("enigmoth", () -> (EntityType<EnigmothEntity>) EntityType.Builder.of(EnigmothEntity::new, MobCategory.MONSTER).sized(1.6F, 1.0F).fireImmune().setTrackingRange(8).build("enigmoth"));
	public static final RegistryObject<EntityType<FlareflyEntity>> FLAREFLY = DEF_REG.register("flarefly", () -> (EntityType<FlareflyEntity>) EntityType.Builder.of(FlareflyEntity::new, MobCategory.MONSTER).sized(0.7F, 0.6F).fireImmune().setTrackingRange(8).build("flarefly"));
	public static final RegistryObject<EntityType<FogletEntity>> FOGLET = DEF_REG.register("foglet", () -> (EntityType<FogletEntity>) EntityType.Builder.of(FogletEntity::new, MobCategory.MONSTER).sized(0.6F, 1.2F).setTrackingRange(8).build("foglet"));
	public static final RegistryObject<EntityType<ForsakenEntity>> FORSAKEN = DEF_REG.register("forsaken", () -> (EntityType<ForsakenEntity>) EntityType.Builder.of(ForsakenEntity::new, MobCategory.MONSTER).sized(0.6F, 1.99F).fireImmune().setTrackingRange(8).build("forsaken"));
	public static final RegistryObject<EntityType<FrigidEntity>> FRIGID = DEF_REG.register("frigid", () -> (EntityType<FrigidEntity>) EntityType.Builder.of(FrigidEntity::new, MobCategory.MONSTER).sized(1.0F, 1.95F).setTrackingRange(8).build("frigid"));
	public static final RegistryObject<EntityType<GhoulEntity>> GHOUL = DEF_REG.register("ghoul", () -> (EntityType<GhoulEntity>) EntityType.Builder.of(GhoulEntity::new, MobCategory.MONSTER).sized(0.6F, 1.2F).setTrackingRange(8).build("ghoul"));
	public static final RegistryObject<EntityType<GraveRobberEntity>> GRAVEROBBER = DEF_REG.register("graverobber", () -> (EntityType<GraveRobberEntity>) EntityType.Builder.of(GraveRobberEntity::new, MobCategory.MONSTER).sized(0.6F, 1.95F).setTrackingRange(8).build("graverobber"));
	public static final RegistryObject<EntityType<ImpEntity>> IMP = DEF_REG.register("imp", () -> (EntityType<ImpEntity>) EntityType.Builder.of(ImpEntity::new, MobCategory.MONSTER).sized(0.6F, 1.2F).setTrackingRange(8).fireImmune().build("imp"));
	public static final RegistryObject<EntityType<IsnachiEntity>> ISNACHI = DEF_REG.register("isnachi", () -> (EntityType<IsnachiEntity>) EntityType.Builder.of(IsnachiEntity::new, MobCategory.MONSTER).sized(0.6F, 1.2F).setTrackingRange(8).build("isnachi"));
	public static final RegistryObject<EntityType<LampreyEntity>> LAMPREY = DEF_REG.register("lamprey", () -> (EntityType<LampreyEntity>) EntityType.Builder.of(LampreyEntity::new, MobCategory.WATER_AMBIENT).sized(0.8F, 0.3F).setTrackingRange(8).build("lamprey"));
	public static final RegistryObject<EntityType<LavaCowEntity>> LAVACOW = DEF_REG.register("lavacow", () -> (EntityType<LavaCowEntity>) EntityType.Builder.of(LavaCowEntity::new, MobCategory.CREATURE).sized(0.8F, 1.5F).setTrackingRange(8).fireImmune().build("lavacow"));
	public static final RegistryObject<EntityType<MimicEntity>> MIMIC = DEF_REG.register("mimic", () -> (EntityType<MimicEntity>) EntityType.Builder.of(MimicEntity::new, MobCategory.MONSTER).sized(1.0F, 1.0F).setTrackingRange(8).build("mimic"));
	public static final RegistryObject<EntityType<UndeadFishEntity>> MUMMIFIED_COD = DEF_REG.register("mummified_cod", () -> (EntityType<UndeadFishEntity>) EntityType.Builder.of(UndeadFishEntity::new, MobCategory.WATER_AMBIENT).sized(0.5F, 0.3F).setTrackingRange(4).build("mummified_cod"));
	public static final RegistryObject<EntityType<MummyEntity>> MUMMY = DEF_REG.register("mummy", () -> (EntityType<MummyEntity>) EntityType.Builder.of(MummyEntity::new, MobCategory.MONSTER).sized(1.0F, 1.95F).setTrackingRange(8).build("mummy"));
	public static final RegistryObject<EntityType<MummyLordEntity>> MUMMY_LORD = DEF_REG.register("mummy_lord", () -> (EntityType<MummyLordEntity>) EntityType.Builder.of(MummyLordEntity::new, MobCategory.MONSTER).sized(1.2F, 2.4F).setTrackingRange(8).build("mummy_lord"));
	public static final RegistryObject<EntityType<MycosisEntity>> MYCOSIS = DEF_REG.register("mycosis", () -> (EntityType<MycosisEntity>) EntityType.Builder.of(MycosisEntity::new, MobCategory.MONSTER).sized(1.0F, 1.95F).setTrackingRange(8).build("mycosis"));
	public static final RegistryObject<EntityType<OsvermisEntity>> OSVERMIS = DEF_REG.register("osvermis", () -> (EntityType<OsvermisEntity>) EntityType.Builder.of(OsvermisEntity::new, MobCategory.MONSTER).sized(0.8F, 2.0F).setTrackingRange(8).build("osvermis"));
	public static final RegistryObject<EntityType<ParasiteEntity>> PARASITE = DEF_REG.register("parasite", () -> (EntityType<ParasiteEntity>) EntityType.Builder.of(ParasiteEntity::new, MobCategory.MONSTER).sized(0.8F, 0.3F).setTrackingRange(8).build("parasite"));
	public static final RegistryObject<EntityType<PiranhaEntity>> PIRANHA = DEF_REG.register("piranha", () -> (EntityType<PiranhaEntity>) EntityType.Builder.of(PiranhaEntity::new, MobCategory.WATER_AMBIENT).sized(0.7F, 0.5F).setTrackingRange(8).build("piranha"));
	public static final RegistryObject<EntityType<PteraEntity>> PTERA = DEF_REG.register("ptera", () -> (EntityType<PteraEntity>) EntityType.Builder.of(PteraEntity::new, MobCategory.MONSTER).sized(1.6F, 0.8F).setTrackingRange(8).build("ptera"));
	public static final RegistryObject<EntityType<RavenEntity>> RAVEN = DEF_REG.register("raven", () -> (EntityType<RavenEntity>) EntityType.Builder.of(RavenEntity::new, MobCategory.CREATURE).sized(0.5F, 0.9F).setTrackingRange(8).build("raven"));
	public static final RegistryObject<EntityType<SalamanderEntity>> SALAMANDER = DEF_REG.register("salamander", () -> (EntityType<SalamanderEntity>) EntityType.Builder.of(SalamanderEntity::new, MobCategory.MONSTER).sized(1.95F, 1.6F).setTrackingRange(8).fireImmune().build("salamander"));
	public static final RegistryObject<EntityType<ScarabEntity>> SCARAB = DEF_REG.register("scarab", () -> (EntityType<ScarabEntity>) EntityType.Builder.of(ScarabEntity::new, MobCategory.MONSTER).sized(0.6F, 0.4F).setTrackingRange(8).build("scarab"));
	public static final RegistryObject<EntityType<ScarecrowEntity>> SCARECROW = DEF_REG.register("scarecrow", () -> (EntityType<ScarecrowEntity>) EntityType.Builder.of(ScarecrowEntity::new, MobCategory.MONSTER).sized(0.8F, 3.0F).setTrackingRange(8).build("scarecrow"));
	public static final RegistryObject<EntityType<SeaHagEntity>> SEAHAG = DEF_REG.register("seahag", () -> (EntityType<SeaHagEntity>) EntityType.Builder.of(SeaHagEntity::new, MobCategory.MONSTER).sized(0.75F, 1.75F).setTrackingRange(8).build("seahag"));
	public static final RegistryObject<EntityType<ShroomlingEntity>> SHROOMLING = DEF_REG.register("shroomling", () -> (EntityType<ShroomlingEntity>) EntityType.Builder.of(ShroomlingEntity::new, MobCategory.MONSTER).sized(0.6F, 1.0F).setTrackingRange(8).build("shroomling"));
	public static final RegistryObject<EntityType<ShroomLordEntity>> SHROOMLORD = DEF_REG.register("shroomlord", () -> (EntityType<ShroomLordEntity>) EntityType.Builder.of(ShroomLordEntity::new, MobCategory.MONSTER).sized(2.2F, 3.7F).setTrackingRange(8).build("shroomlord"));
	public static final RegistryObject<EntityType<SkeletonKingEntity>> SKELETONKING = DEF_REG.register("skeletonking", () -> (EntityType<SkeletonKingEntity>) EntityType.Builder.of(SkeletonKingEntity::new, MobCategory.MONSTER).sized(1.25F, 3.1F).fireImmune().setTrackingRange(8).build("skeletonking"));
	public static final RegistryObject<EntityType<SpectralCutlassEntity>> SPECTRAL_CUTLASS = DEF_REG.register("spectral_cutlass", () -> (EntityType<SpectralCutlassEntity>) EntityType.Builder.of(SpectralCutlassEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).setTrackingRange(10).fireImmune().build("spectral_cutlass"));
	public static final RegistryObject<EntityType<SpectralCutlassItemEntity>> SPECTRAL_CUTLASS_ITEM = DEF_REG.register("spectral_cutlass_item", () -> (EntityType<SpectralCutlassItemEntity>) EntityType.Builder.of(SpectralCutlassItemEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(6).updateInterval(20).fireImmune().build("spectral_cutlass_item"));
	public static final RegistryObject<EntityType<SwarmerEntity>> SWARMER = DEF_REG.register("swarmer", () -> (EntityType<SwarmerEntity>) EntityType.Builder.of(SwarmerEntity::new, MobCategory.WATER_AMBIENT).sized(1.0F, 0.8F).setTrackingRange(8).build("swarmer"));
	public static final RegistryObject<EntityType<UnburiedEntity>> UNBURIED = DEF_REG.register("unburied", () -> (EntityType<UnburiedEntity>) EntityType.Builder.of(UnburiedEntity::new, MobCategory.MONSTER).sized(1.0F, 1.95F).setTrackingRange(8).build("unburied"));
	public static final RegistryObject<EntityType<UndertakerEntity>> UNDERTAKER = DEF_REG.register("undertaker", () -> (EntityType<UndertakerEntity>) EntityType.Builder.of(UndertakerEntity::new, MobCategory.MONSTER).sized(2.4F, 3.0F).setTrackingRange(8).build("undertaker"));
	public static final RegistryObject<EntityType<VespaEntity>> VESPA = DEF_REG.register("vespa", () -> (EntityType<VespaEntity>) EntityType.Builder.of(VespaEntity::new, MobCategory.MONSTER).sized(1.6F, 1.0F).setTrackingRange(8).build("vespa"));
	public static final RegistryObject<EntityType<VoidGliderEntity>> VOID_GLIDER = DEF_REG.register("void_glider", () -> (EntityType<VoidGliderEntity>) EntityType.Builder.of(VoidGliderEntity::new, MobCategory.MONSTER).sized(1.6F, 0.25F).setTrackingRange(8).build("void_glider"));
	public static final RegistryObject<EntityType<WendigoEntity>> WENDIGO = DEF_REG.register("wendigo", () -> (EntityType<WendigoEntity>) EntityType.Builder.of(WendigoEntity::new, MobCategory.MONSTER).sized(1.6F, 2.6F).setTrackingRange(8).build("wendigo"));
	public static final RegistryObject<EntityType<WetaEntity>> WETA = DEF_REG.register("weta", () -> (EntityType<WetaEntity>) EntityType.Builder.of(WetaEntity::new, MobCategory.MONSTER).sized(0.8F, 0.5F).immuneTo(Blocks.SWEET_BERRY_BUSH, Blocks.CACTUS).setTrackingRange(8).build("weta"));
	public static final RegistryObject<EntityType<WispEntity>> WISP = DEF_REG.register("wisp", () -> (EntityType<WispEntity>) EntityType.Builder.of(WispEntity::new, MobCategory.MONSTER).sized(0.525F, 0.525F).setTrackingRange(8).fireImmune().build("wisp"));
	public static final RegistryObject<EntityType<WraithEntity>> WRAITH = DEF_REG.register("wraith", () -> (EntityType<WraithEntity>) EntityType.Builder.of(WraithEntity::new, MobCategory.MONSTER).sized(0.75F, 1.75F).setTrackingRange(8).build("wraith"));

	public static final RegistryObject<EntityType<BasicBombEntity>> BASIC_BOMB = DEF_REG.register("basic_bomb", () -> (EntityType) EntityType.Builder.of(BasicBombEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).setTrackingRange(4).setShouldReceiveVelocityUpdates(true).setUpdateInterval(10).build("basic_bomb"));
	public static final RegistryObject<EntityType<CactusThornEntity>> CACTUS_THORN = DEF_REG.register("cactus_thorn", () -> (EntityType) EntityType.Builder.of(CactusThornEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).setTrackingRange(4).setShouldReceiveVelocityUpdates(true).setUpdateInterval(1).build("cactus_thorn"));
	public static final RegistryObject<EntityType<FURArrowEntity>> FANG_ARROW = DEF_REG.register("fang_arrow", () -> (EntityType) EntityType.Builder.of(FURArrowEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).build("fang_arrow"));
	public static final RegistryObject<EntityType<FangDaggerEntity>> FANG_DAGGER = DEF_REG.register("fang_dagger", () -> (EntityType) EntityType.Builder.of(FangDaggerEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).build("fang_dagger"));
	public static final RegistryObject<EntityType<BasicBombEntity>> GHOST_BOMB = DEF_REG.register("ghost_bomb", () -> (EntityType) EntityType.Builder.of(BasicBombEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).setTrackingRange(4).setShouldReceiveVelocityUpdates(true).setUpdateInterval(10).build("ghost_bomb"));
	public static final RegistryObject<EntityType<FURArrowEntity>> GHOUL_ARROW = DEF_REG.register("ghoul_arrow", () -> (EntityType) EntityType.Builder.of(FURArrowEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).build("ghoul_arrow"));
	public static final RegistryObject<EntityType<BasicBombEntity>> HOLY_GRENADE = DEF_REG.register("holy_grenade", () -> (EntityType) EntityType.Builder.of(BasicBombEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).setTrackingRange(4).setShouldReceiveVelocityUpdates(true).setUpdateInterval(10).build("holy_grenade"));
	public static final RegistryObject<EntityType<LocustSwarmEntity>> LOCUST_SWARM = DEF_REG.register("locust_swarm", () -> (EntityType) EntityType.Builder.of(LocustSwarmEntity::new, MobCategory.MISC).sized(0.3125F, 0.3125F).clientTrackingRange(4).updateInterval(1).build("locust_swarm"));
	public static final RegistryObject<EntityType<MoltenGlobEntity>> MOLTEN_GLOB = DEF_REG.register("molten_glob", () -> (EntityType) EntityType.Builder.of(MoltenGlobEntity::new, MobCategory.MISC).sized(0.3125F, 0.3125F).clientTrackingRange(4).updateInterval(10).build("molten_glob"));
	public static final RegistryObject<EntityType<MoltenPoolEntity>> MOLTEN_POOL = DEF_REG.register("molten_pool", () -> (EntityType) EntityType.Builder.<MoltenPoolEntity>of(MoltenPoolEntity::new, MobCategory.MISC).fireImmune().sized(6.0F, 0.5F).clientTrackingRange(10).updateInterval(Integer.MAX_VALUE).build("molten_pool"));
	public static final RegistryObject<EntityType<MothScalesEntity>> MOTH_SCALES = DEF_REG.register("moth_scales", () -> (EntityType) EntityType.Builder.of(MothScalesEntity::new, MobCategory.MISC).sized(0.3125F, 0.3125F).clientTrackingRange(4).updateInterval(1).build("moth_scales"));
	public static final RegistryObject<EntityType<SandBurstEntity>> SANDBURST = DEF_REG.register("sandburst", () -> (EntityType) EntityType.Builder.<SandBurstEntity>of(SandBurstEntity::new, MobCategory.MISC).sized(0.5F, 0.8F).clientTrackingRange(6).updateInterval(2).build("sandburst"));
	public static final RegistryObject<EntityType<SludgeJetEntity>> SLUDGEJET = DEF_REG.register("sludgejet", () -> (EntityType) EntityType.Builder.of(SludgeJetEntity::new, MobCategory.MISC).sized(0.3125F, 0.3125F).clientTrackingRange(4).updateInterval(1).build("sludgejet"));
	public static final RegistryObject<EntityType<BasicBombEntity>> SONIC_BOMB = DEF_REG.register("sonic_bomb", () -> (EntityType) EntityType.Builder.of(BasicBombEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).setTrackingRange(4).setShouldReceiveVelocityUpdates(true).setUpdateInterval(10).build("sonic_bomb"));
	public static final RegistryObject<EntityType<SwarmerLauncherEntity>> SWARMER_LAUNCHER = DEF_REG.register("swarmer_launcher", () -> (EntityType) EntityType.Builder.of(SwarmerLauncherEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(10).build("swarmer_launcher"));
	public static final RegistryObject<EntityType<WarSmallFireballEntity>> WAR_SMALL_FIREBALL = DEF_REG.register("warsmallfireball", () -> (EntityType) EntityType.Builder.of(WarSmallFireballEntity::new, MobCategory.MISC).sized(0.3125F, 0.3125F).clientTrackingRange(4).updateInterval(10).build("warsmallfireball"));
	public static final RegistryObject<EntityType<DeathCoilEntity>> DEATHCOIL = DEF_REG.register("deathcoil", () -> (EntityType) EntityType.Builder.<DeathCoilEntity>of(DeathCoilEntity::new, MobCategory.MISC).sized(0.3125F, 0.3125F).clientTrackingRange(4).updateInterval(1).build("deathcoil"));
	public static final RegistryObject<EntityType<AcidJetEntity>> ACIDJET = DEF_REG.register("acidjet", () -> (EntityType) EntityType.Builder.of(AcidJetEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("acidjet"));
	public static final RegistryObject<EntityType<FlameJetEntity>> FLAMEJET = DEF_REG.register("flamejet", () -> (EntityType) EntityType.Builder.of(FlameJetEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("flamejet"));

	/*
	public static final EntityType<PinguEntity> PINGU = registerEntity(EntityType.Builder.of(PinguEntity::new, EntityClassification.MONSTER).sized(0.5F, 0.8F), "pingu");
	*/
	
    @SubscribeEvent
    public static void spawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(AVATON.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING, AvatonEntity::checkAvatonSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(BANSHEE.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING, FloatingMobEntity::checkBansheeSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(BEELZEBUB.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING, BeelzebubEntity::checkBeelzebubSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(BONE_TROUT.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, UndeadFishEntity::checkBoneTroutSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(CADAVOAR.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, CadavoarEntity::checkCadavoarSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(CACTOID.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, CactoidEntity::checkCactoidSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(CACTYRANT.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, CactyrantEntity::checkCactyrantSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(ENIGMOTH.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING, EnigmothEntity::checkEnigmothSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(FLAREFLY.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, FlareflyEntity::checkFlareflySpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(FOGLET.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING, FogletEntity::checkFogletSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(FORSAKEN.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(FRIGID.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING, FrigidEntity::checkFrigidSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        // Vanilla frogs need light above 8, which the Luminous Undergrove only has right beside its mushrooms.
        event.register(EntityType.FROG, (type, level, reason, pos, random) -> level.getBiome(pos).is(FURBiomeTagsProvider.SPAWNS_UNDERGROVE_VARIANT_FROGS)
        		&& level.getBlockState(pos.below()).is(BlockTags.FROGS_SPAWNABLE_ON), SpawnPlacementRegisterEvent.Operation.OR);
        event.register(GHOUL.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING, GhoulEntity::checkGhoulSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(GRAVEROBBER.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(IMP.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING, ImpEntity::checkImpSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(ISNACHI.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING, IsnachiEntity::checkIsnachiSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(LAMPREY.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SwarmerEntity::checkSwarmerSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        // Deep-cave-pool alternative (Carrion Hollow) — see SwarmerEntity#checkDeepWaterSpawnRules.
        event.register(LAMPREY.get(), SwarmerEntity::checkDeepWaterSpawnRules, SpawnPlacementRegisterEvent.Operation.OR);
        event.register(LAVACOW.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, LavaCowEntity::checkLavaCowSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(MIMIC.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, MimicEntity::checkMimicSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(MUMMIFIED_COD.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, UndeadFishEntity::checkUndeadFishSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(MUMMY.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, MummyEntity::checkMummySpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(MUMMY_LORD.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, MummyLordEntity::checkMummyLordSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(MYCOSIS.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING, MycosisEntity::checkMycosisSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(OSVERMIS.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, OsvermisEntity::checkOsvermisSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(PARASITE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ParasiteEntity::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(PIRANHA.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, PiranhaEntity::checkPiranhaSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(PTERA.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING, PteraEntity::checkPteraSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(RAVEN.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING, RavenEntity::checkRavenSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(SALAMANDER.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SalamanderEntity::checkSalamanderSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(SCARECROW.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING, ScarecrowEntity::checkScarecrowSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(SEAHAG.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING, SeaHagEntity::checkSeaHagSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(SHROOMLING.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING, ShroomlingEntity::checkShroomlingSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(SHROOMLORD.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ShroomLordEntity::checkShroomLordSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(SKELETONKING.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(SWARMER.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SwarmerEntity::checkSwarmerSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        // Deep-cave-pool alternative (Carrion Hollow, Deep Dark) — see SwarmerEntity#checkDeepWaterSpawnRules.
        event.register(SWARMER.get(), SwarmerEntity::checkDeepWaterSpawnRules, SpawnPlacementRegisterEvent.Operation.OR);
        event.register(UNDERTAKER.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING, UndertakerEntity::checkUndertakerSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(VESPA.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING, VespaEntity::checkVespaSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(VOID_GLIDER.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, VoidGliderEntity::checkVoidGliderSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(WENDIGO.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING, WendigoEntity::checkWendigoSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(WETA.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WetaEntity::checkWetaSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(WISP.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING, WispEntity::checkWispSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);
        event.register(WRAITH.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING, FloatingMobEntity::checkBansheeSpawnRules, SpawnPlacementRegisterEvent.Operation.AND);

        /*
        event.register(PINGU.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, PinguEntity::checkPinguSpawnRules);
        */
    }

    @SubscribeEvent
    public static void initializeAttributes(EntityAttributeCreationEvent event) {
        event.put(AVATON.get(), AvatonEntity.createAttributes().build());
        event.put(BANSHEE.get(), BansheeEntity.createAttributes().build());
        event.put(BEELZEBUB.get(), BeelzebubEntity.createAttributes().build());
        event.put(BEELZEBUBPUPA.get(), CocoonEntity.createAttributes().build());
        event.put(BONE_TROUT.get(), Cod.createAttributes().build());
        event.put(CACTOID.get(), CactoidEntity.createAttributes().build());
        event.put(CACTYRANT.get(), CactyrantEntity.createAttributes().build());
        event.put(CADAVOAR.get(), CadavoarEntity.createAttributes().build());
        event.put(COCOON.get(), CocoonEntity.createAttributes().build());
        event.put(ENIGMOTH.get(), EnigmothEntity.createAttributes().build());
        event.put(FLAREFLY.get(), FlareflyEntity.createAttributes().build());
        event.put(FOGLET.get(), FogletEntity.createAttributesFoglet().build());
        event.put(FORSAKEN.get(), ForsakenEntity.createAttributes().build());
        event.put(FRIGID.get(), FrigidEntity.createAttributes().build());
        event.put(GHOUL.get(), GhoulEntity.createAttributes().build());
        event.put(GRAVEROBBER.get(), GraveRobberEntity.createAttributes().build());
        event.put(IMP.get(), ImpEntity.createAttributesImp().build());
        event.put(ISNACHI.get(), IsnachiEntity.createAttributesIsnachi().build());
        event.put(LAMPREY.get(), LampreyEntity.createAttributes().build());
        event.put(LAVACOW.get(), LavaCowEntity.createAttributes().build());
        event.put(MIMIC.get(), MimicEntity.createAttributes().build());
        event.put(MUMMIFIED_COD.get(), Cod.createAttributes().build());
        event.put(MUMMY.get(), MummyEntity.createAttributes().build());
        event.put(MUMMY_LORD.get(), MummyLordEntity.createAttributes().build());
        event.put(MYCOSIS.get(), MycosisEntity.createAttributes().build());
        event.put(OSVERMIS.get(), OsvermisEntity.createAttributes().build());
        event.put(PARASITE.get(), ParasiteEntity.createAttributes().build());
        event.put(PIRANHA.get(), PiranhaEntity.createAttributes().build());
        event.put(PTERA.get(), PteraEntity.createAttributes().build());
        event.put(RAVEN.get(), RavenEntity.createAttributes().build());
        event.put(SALAMANDER.get(), SalamanderEntity.createAttributes().build());
        event.put(SCARAB.get(), ScarabEntity.createAttributes().build());
        event.put(SCARECROW.get(), ScarecrowEntity.createAttributes().build());
        event.put(SEAHAG.get(), SeaHagEntity.createAttributes().build());
        event.put(SHROOMLING.get(), ShroomlingEntity.createAttributes().build());
        event.put(SHROOMLORD.get(), ShroomLordEntity.createAttributes().build());
        event.put(SKELETONKING.get(), SkeletonKingEntity.createAttributes().build());
        event.put(SPECTRAL_CUTLASS.get(), SpectralCutlassEntity.createAttributes().build());
        event.put(SWARMER.get(), SwarmerEntity.createAttributes().build());
        event.put(UNBURIED.get(), UnburiedEntity.createAttributes().build());
        event.put(UNDERTAKER.get(), UndertakerEntity.createAttributes().build());
        event.put(VESPA.get(), VespaEntity.createAttributes().build());
        event.put(VOID_GLIDER.get(), VoidGliderEntity.createAttributes().build());
        event.put(WENDIGO.get(), WendigoEntity.createAttributes().build());
        event.put(WETA.get(), WetaEntity.createAttributes().build());
        event.put(WISP.get(), WispEntity.createAttributes().build());
        event.put(WRAITH.get(), SeaHagEntity.createAttributes().build());

        /*
        event.put(PINGU, PinguEntity.createAttributes().build());
        */
    }
}
