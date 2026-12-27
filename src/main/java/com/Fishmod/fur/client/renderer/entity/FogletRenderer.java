package com.Fishmod.fur.client.renderer.entity;

import com.Fishmod.fur.client.model.FogletModel;
import com.Fishmod.fur.entities.FogletEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

@OnlyIn(Dist.CLIENT)
public class FogletRenderer extends GeoEntityRenderer<FogletEntity> {
	
	
    public FogletRenderer(EntityRendererProvider.Context rendermanagerIn) {
        super(rendermanagerIn, new FogletModel());
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
        this.shadowRadius = 0.5F;
    }    

	/**
	 * Applies rotation transformations to the renderer prior to render time to account for various entity states
	 */
	protected void applyRotations(FogletEntity animatable, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTick) {
		if (animatable.getIsHanging()) {
			poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
			poseStack.translate(0.0D, -1.2D, 0.0D);
		}
		
		super.applyRotations(animatable, poseStack, ageInTicks, rotationYaw, partialTick);
	}

    @Override
    public float getMotionAnimThreshold(FogletEntity animatable) {
        return 0.0005f;
    }
}
