package com.Fishmod.fur.client.renderer.entity;

import com.Fishmod.fur.client.layer.HeldItemGeoLayer;
import com.Fishmod.fur.client.layer.HeldItemGeoLayer.Grip;
import com.Fishmod.fur.entities.UndertakerEntity;
import com.mojang.blaze3d.vertex.PoseStack;

import com.Fishmod.fur.client.model.UndertakerModel;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

@OnlyIn(Dist.CLIENT)
public class UndertakerRenderer extends GeoEntityRenderer<UndertakerEntity> {
	private static final String LEFT_HAND = "handle_l";
	private static final String RIGHT_HAND = "handle_r";
	
    public UndertakerRenderer(EntityRendererProvider.Context rendermanagerIn) {
    	super(rendermanagerIn, new UndertakerModel());
    	this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
        this.shadowRadius = 0.5F;
        
        this.addRenderLayer(new HeldItemGeoLayer<>(this, LEFT_HAND, RIGHT_HAND, new Grip(1.5F, -0.15F), new Grip(1.33F, 0.15F)));
    }
    
    @Override
    protected void applyRotations(UndertakerEntity entity, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTicks) {
    	super.applyRotations(entity, poseStack, ageInTicks, rotationYaw, partialTicks);
		poseStack.scale(1.5F, 1.5F, 1.5F);
	}   	
}
