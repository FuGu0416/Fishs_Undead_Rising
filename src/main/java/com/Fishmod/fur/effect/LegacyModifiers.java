package com.Fishmod.fur.effect;

import java.util.UUID;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/**
 * Some effects used to share their modifier UUIDs with vanilla Slowness/Weakness/Speed. Effect modifiers
 * are saved with the entity, so one applied before the UUIDs changed would never be removed again.
 */
final class LegacyModifiers {
	static final UUID VANILLA_SLOWNESS = UUID.fromString("7107DE5E-7CE8-4030-940E-514C1F160890");
	static final UUID VANILLA_WEAKNESS = UUID.fromString("22653B89-116E-49DC-9B6B-9971489B5BE5");
	static final UUID VANILLA_SPEED = UUID.fromString("91AEAA56-376B-4498-935B-2F7F68070635");
	static final UUID VANILLA_STRENGTH = UUID.fromString("648D7064-6A60-4F59-8ABE-C2C23A6DD7A9");

	private LegacyModifiers() {
	}

	/** Removes the modifier only if {@code effect} itself put it there, never vanilla's own. */
	static void remove(AttributeMap attributes, Attribute attribute, UUID uuid, MobEffect effect) {
		AttributeInstance instance = attributes.getInstance(attribute);
		AttributeModifier modifier = instance == null ? null : instance.getModifier(uuid);

		if (modifier != null && modifier.getName().startsWith(effect.getDescriptionId())) {
			instance.removeModifier(uuid);
		}
	}
}
