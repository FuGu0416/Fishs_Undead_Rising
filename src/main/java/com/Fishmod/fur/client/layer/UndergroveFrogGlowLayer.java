package com.Fishmod.fur.client.layer;

import com.Fishmod.fur.mod_LavaCow;
import com.Fishmod.fur.init.FURFrogVariantRegistry;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.FrogModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Glowing eyes, spots and feet plus a faint sheen on the skin, drawn on the vanilla frog renderer for the Undergrove variant only. */
@OnlyIn(Dist.CLIENT)
public class UndergroveFrogGlowLayer extends LayerGenericGlowing<Frog, FrogModel<Frog>> {
	private static final ResourceLocation GLOW = new ResourceLocation(mod_LavaCow.MODID, "textures/mobs/frog/undergrove_frog_glowmask.png");

	public UndergroveFrogGlowLayer(RenderLayerParent<Frog, FrogModel<Frog>> parent) {
		super(parent, GLOW);
	}

	@Override
	public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Frog frog, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
		if (frog.getVariant() == FURFrogVariantRegistry.UNDERGROVE.get() && !frog.isInvisible()) {
			super.render(poseStack, buffer, packedLight, frog, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
		}
	}
}
