package com.Fishmod.fur.command;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import com.Fishmod.fur.mod_LavaCow;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraftforge.event.ForgeEventFactory;

/** The operator-only {@code /fur} command. */
public final class FURCommands {
	/** Same level as /give and /summon. */
	private static final int PERMISSION_LEVEL = 2;

	private FURCommands() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralArgumentBuilder<CommandSourceStack> spawns = Commands.literal("spawns")
				.executes(context -> listSpawns(context.getSource(), BlockPos.containing(context.getSource().getPosition()), MobCategory.values()))
				.then(Commands.argument("pos", BlockPosArgument.blockPos())
						.executes(context -> listSpawns(context.getSource(), BlockPosArgument.getLoadedBlockPos(context, "pos"), MobCategory.values())));

		for (MobCategory category : MobCategory.values()) {
			// Nothing in the MISC category spawns naturally.
			if (category == MobCategory.MISC) continue;

			spawns.then(Commands.literal(category.getName())
					.executes(context -> listSpawns(context.getSource(), BlockPos.containing(context.getSource().getPosition()), category))
					.then(Commands.argument("pos", BlockPosArgument.blockPos())
							.executes(context -> listSpawns(context.getSource(), BlockPosArgument.getLoadedBlockPos(context, "pos"), category))));
		}

		dispatcher.register(Commands.literal(mod_LavaCow.MODID)
				.requires(source -> source.hasPermission(PERMISSION_LEVEL))
				.then(spawns));
	}

	/** Lists what can be picked for a natural spawn at the position. Returns the number of entries. */
	private static int listSpawns(CommandSourceStack source, BlockPos pos, MobCategory... categories) {
		ServerLevel level = source.getLevel();
		String biome = level.getBiome(pos).unwrapKey().map(key -> key.location().toString()).orElse("?");
		source.sendSuccess(() -> Component.translatable("commands.fur.spawns.header", biome, pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.YELLOW), false);

		int count = 0;
		for (MobCategory category : categories) {
			WeightedRandomList<SpawnerData> spawns = getSpawns(level, category, pos);
			List<SpawnerData> entries = spawns.unwrap().stream()
					.sorted(Comparator.comparingInt((SpawnerData data) -> data.getWeight().asInt()).reversed())
					.toList();
			int total = entries.stream().mapToInt(data -> data.getWeight().asInt()).sum();
			if (total <= 0) continue;

			source.sendSuccess(() -> Component.translatable("commands.fur.spawns.category", category.getName(), total).withStyle(ChatFormatting.GRAY), false);
			for (SpawnerData data : entries) {
				source.sendSuccess(() -> describe(data, total), false);
			}
			count += entries.size();
		}

		if (count == 0) {
			source.sendSuccess(() -> Component.translatable("commands.fur.spawns.empty").withStyle(ChatFormatting.GRAY), false);
		}
		return count;
	}

	/** Same list as the private NaturalSpawner#mobsAt: biome or structure spawns, plus those added by events. */
	private static WeightedRandomList<SpawnerData> getSpawns(ServerLevel level, MobCategory category, BlockPos pos) {
		StructureManager structures = level.structureManager();
		WeightedRandomList<SpawnerData> spawns = NaturalSpawner.isInNetherFortressBounds(pos, level, category, structures)
				? level.registryAccess().registryOrThrow(Registries.STRUCTURE).getOrThrow(BuiltinStructures.FORTRESS).spawnOverrides().get(MobCategory.MONSTER).spawns()
				: level.getChunkSource().getGenerator().getMobsAt(level.getBiome(pos), structures, category, pos);
		return ForgeEventFactory.getPotentialSpawns(level, category, pos, spawns);
	}

	private static MutableComponent describe(SpawnerData data, int total) {
		ResourceLocation id = EntityType.getKey(data.type);
		int weight = data.getWeight().asInt();
		String percent = String.format(Locale.ROOT, "%.1f", weight * 100.0D / total);
		String group = data.minCount == data.maxCount ? String.valueOf(data.minCount) : data.minCount + "-" + data.maxCount;
		MutableComponent name = Component.literal(id.toString()).withStyle(style -> style
				.withColor(id.getNamespace().equals(mod_LavaCow.MODID) ? ChatFormatting.GREEN : ChatFormatting.WHITE)
				.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, data.type.getDescription())));

		return Component.translatable("commands.fur.spawns.entry", name, weight, percent, group);
	}
}
