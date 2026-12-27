package com.Fishmod.mod_LavaCow.effect;

import java.util.UUID;

import net.minecraft.entity.ai.attributes.Attribute;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.AttributeModifierManager;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.potion.Effect;

/**
 * Some effects used to share their modifier UUIDs with vanilla Slowness/Weakness/Speed. Effect modifiers
 * are saved with the entity, so one applied before the UUIDs changed would never be removed again.
 */
final class LegacyModifiers {
	static final UUID VANILLA_SLOWNESS = UUID.fromString("7107DE5E-7CE8-4030-940E-514C1F160890");
	static final UUID VANILLA_WEAKNESS = UUID.fromString("22653B89-116E-49DC-9B6B-9971489B5BE5");
	static final UUID VANILLA_SPEED = UUID.fromString("91AEAA56-376B-4498-935B-2F7F68070635");

	private LegacyModifiers() {
	}

	/** Removes the modifier only if {@code effect} itself put it there, never vanilla's own. */
	static void remove(AttributeModifierManager attributes, Attribute attribute, UUID uuid, Effect effect) {
		ModifiableAttributeInstance instance = attributes.getInstance(attribute);
		AttributeModifier modifier = instance == null ? null : instance.getModifier(uuid);

		if (modifier != null && modifier.getName().startsWith(effect.getDescriptionId())) {
			instance.removeModifier(uuid);
		}
	}
}
