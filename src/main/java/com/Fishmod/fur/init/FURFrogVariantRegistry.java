package com.Fishmod.fur.init;

import com.Fishmod.fur.mod_LavaCow;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.FrogVariant;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class FURFrogVariantRegistry {
	public static final DeferredRegister<FrogVariant> DEF_REG = DeferredRegister.create(Registries.FROG_VARIANT, mod_LavaCow.MODID);

	/** Luminous Undergrove frog; assigned by {@link com.Fishmod.fur.mixin.FrogVariantMixin}. */
	public static final RegistryObject<FrogVariant> UNDERGROVE = DEF_REG.register("undergrove",
			() -> new FrogVariant(new ResourceLocation(mod_LavaCow.MODID, "textures/mobs/frog/undergrove_frog.png")));
}
