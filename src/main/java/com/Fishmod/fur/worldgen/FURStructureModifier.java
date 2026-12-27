package com.Fishmod.fur.worldgen;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import com.Fishmod.fur.mod_LavaCow;
import com.Fishmod.fur.data.providers.FURStructureTagsProvider;
import com.Fishmod.fur.init.FUREntityRegistry;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.longs.LongSet;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSpawnOverride;
import net.minecraftforge.common.data.DatapackBuiltinEntriesProvider;
import net.minecraftforge.common.world.ModifiableStructureInfo;
import net.minecraftforge.common.world.StructureModifier;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class FURStructureModifier {
    private static final Codec<TagKey<Structure>> STRUCTURE_LIST_CODEC = TagKey.hashedCodec(Registries.STRUCTURE);
    private static final RegistrySetBuilder BUILDER = new RegistrySetBuilder().add(ForgeRegistries.Keys.STRUCTURE_MODIFIERS, context ->
    {
        context.register(key("add_seahag"), addStructureSpawns(new MobSpawnSettings.SpawnerData(FUREntityRegistry.SEAHAG.get(), 20, 1, 2), FURStructureTagsProvider.HAS_SEAHAG));
        context.register(key("add_mummy"), addStructureSpawns(new MobSpawnSettings.SpawnerData(FUREntityRegistry.MUMMY.get(), 40, 4, 8), FURStructureTagsProvider.HAS_MUMMY));
        context.register(key("add_mummy_lord"), addStructureSpawns(new MobSpawnSettings.SpawnerData(FUREntityRegistry.MUMMY_LORD.get(), 10, 1, 2), FURStructureTagsProvider.HAS_MUMMY_LORD));
        context.register(key("add_mimic"), addStructureSpawns(new MobSpawnSettings.SpawnerData(FUREntityRegistry.MIMIC.get(), 5, 1, 1), FURStructureTagsProvider.HAS_MIMIC));
        context.register(key("add_scarab"), addStructureSpawns(new MobSpawnSettings.SpawnerData(FUREntityRegistry.SCARAB.get(), 30, 2, 4), FURStructureTagsProvider.HAS_SCARAB));
        // Moved from ambient overworld-hostile biome spawning (FURBiomeModifier) to graveyard-only;
        // same weight/count as their old ADD_GHOUL/ADD_UNDERTAKER/ADD_WRAITH entries.
        context.register(key("add_ghoul"), addStructureSpawns(new MobSpawnSettings.SpawnerData(FUREntityRegistry.GHOUL.get(), 40, 4, 8), FURStructureTagsProvider.HAS_GHOUL));
        context.register(key("add_undertaker"), addStructureSpawns(new MobSpawnSettings.SpawnerData(FUREntityRegistry.UNDERTAKER.get(), 8, 1, 1), FURStructureTagsProvider.HAS_UNDERTAKER));
        context.register(key("add_wraith"), addStructureSpawns(new MobSpawnSettings.SpawnerData(FUREntityRegistry.WRAITH.get(), 20, 2, 4), FURStructureTagsProvider.HAS_WRAITH));
        // Raven also keeps its ambient FURBiomeModifier.ADD_RAVEN spawning outside the graveyard.
        context.register(key("add_raven"), addStructureSpawns(new MobSpawnSettings.SpawnerData(FUREntityRegistry.RAVEN.get(), 8, 2, 4), FURStructureTagsProvider.HAS_RAVEN));
    });

    public static void generateStructureModifiers(GatherDataEvent event)
    {
        event.getGenerator().addProvider(event.includeServer(), (DataProvider.Factory<StructureModifiers>) output -> new StructureModifiers(output, event.getLookupProvider()));
    }

    private static class StructureModifiers extends DatapackBuiltinEntriesProvider
    {
        public StructureModifiers(PackOutput output, CompletableFuture<HolderLookup.Provider> registries)
        {
            super(output, registries, BUILDER, Set.of(mod_LavaCow.MODID));
        }

        @Override
        public String getName()
        {
            return "Structure Modifier Registries: " + mod_LavaCow.MODID;
        }
    }

    private static StructureModifier addStructureSpawns(MobSpawnSettings.SpawnerData spawnerData, TagKey<Structure> structureTagKey)
    {
        return new Modifier(structureTagKey, spawnerData);
    }

    private static ResourceKey<StructureModifier> key(String key)
    {
        return ResourceKey.create(ForgeRegistries.Keys.STRUCTURE_MODIFIERS, new ResourceLocation(mod_LavaCow.MODID, key));
    }

    /**
     * Adds our mobs on top of the normal spawns inside vanilla/other mods' structures. A structure spawn
     * override replaces the biome's whole list for that category, so creating one there would stop zombies,
     * skeletons etc. from spawning (see {@link Modifier#modify}).
     */
    public static void addPotentialSpawns(LevelEvent.PotentialSpawns event)
    {
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        StructureManager structures = level.structureManager();
        Map<Structure, LongSet> present = structures.getAllStructuresAt(event.getPos());
        if (present.isEmpty()) return;

        Registry<Structure> registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        for (StructureModifier structureModifier : level.registryAccess().registryOrThrow(ForgeRegistries.Keys.STRUCTURE_MODIFIERS))
        {
            if (!(structureModifier instanceof Modifier modifier) || modifier.spawnerData.type.getCategory() != event.getMobCategory()) continue;

            for (Structure structure : present.keySet())
            {
                if (registry.wrapAsHolder(structure).is(modifier.structureTagKey)
                        && !isInOverride(structure, modifier.spawnerData)
                        && structures.getStructureWithPieceAt(event.getPos(), structure).isValid())
                {
                    event.addSpawnerData(modifier.spawnerData);
                    break;
                }
            }
        }
    }

    private static boolean isInOverride(Structure structure, MobSpawnSettings.SpawnerData spawnerData)
    {
        StructureSpawnOverride override = structure.spawnOverrides().get(spawnerData.type.getCategory());
        return override != null && override.spawns().unwrap().stream().anyMatch(data -> data.type == spawnerData.type);
    }

    public record Modifier(TagKey<Structure> structureTagKey, MobSpawnSettings.SpawnerData spawnerData) implements StructureModifier
    {
        private static final RegistryObject<Codec<? extends StructureModifier>> SERIALIZER = RegistryObject.create(new ResourceLocation(mod_LavaCow.MODID, "structure_spawns"), ForgeRegistries.Keys.STRUCTURE_MODIFIER_SERIALIZERS, mod_LavaCow.MODID);

        @Override
        public void modify(Holder<Structure> structure, Phase phase, ModifiableStructureInfo.StructureInfo.Builder builder)
        {
            if (phase != Phase.ADD || !structure.is(this.structureTagKey)) return;

            // Our own structures are meant to spawn only their themed mobs, and a structure that already has an
            // override (e.g. the Nether Fortress) just gets another entry. Everything else is left to
            // addPotentialSpawns, which keeps the biome's normal spawns.
            boolean ownStructure = structure.unwrapKey().map(key -> key.location().getNamespace().equals(mod_LavaCow.MODID)).orElse(false);
            if (ownStructure || builder.getStructureSettings().getSpawnOverrides(this.spawnerData.type.getCategory()) != null)
            {
                builder.getStructureSettings().getOrAddSpawnOverrides(this.spawnerData.type.getCategory()).addSpawn(this.spawnerData);
            }
        }

        @Override
        public Codec<? extends StructureModifier> codec()
        {
            return SERIALIZER.get();
        }

        public static Codec<Modifier> makeCodec()
        {
            //@formatter:off
            return RecordCodecBuilder.create(builder -> builder.group(
                            STRUCTURE_LIST_CODEC.fieldOf("structure").forGetter(Modifier::structureTagKey),
                            MobSpawnSettings.SpawnerData.CODEC.fieldOf("spawnerData").forGetter(Modifier::spawnerData))
                    .apply(builder, Modifier::new));
            //@formatter:on
        }
    }
}
