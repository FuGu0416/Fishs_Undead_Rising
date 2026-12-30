package com.Fishmod.fur.mixin;

import javax.annotation.Nullable;

import com.Fishmod.fur.data.providers.FURBiomeTagsProvider;
import com.Fishmod.fur.init.FURFrogVariantRegistry;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.level.ServerLevelAccessor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla hard-codes its three biome-to-variant checks in {@code Frog#finalizeSpawn}. Tadpoles call that same
 * method on the frog they grow into (without firing Forge's FinalizeSpawn event), so this one hook covers
 * natural spawns, spawn eggs and grown-up tadpoles alike.
 */
@Mixin(Frog.class)
public class FrogVariantMixin {

	@Inject(method = "finalizeSpawn", at = @At("RETURN"))
	private void fur_applyUndergroveVariant(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
			@Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag, CallbackInfoReturnable<SpawnGroupData> cir) {
		Frog frog = (Frog) (Object) this;
		if (level.getBiome(frog.blockPosition()).is(FURBiomeTagsProvider.SPAWNS_UNDERGROVE_VARIANT_FROGS)) {
			frog.setVariant(FURFrogVariantRegistry.UNDERGROVE.get());
		}
	}
}
