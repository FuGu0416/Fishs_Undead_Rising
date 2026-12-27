package com.Fishmod.fur.client.renderer.entity;

import com.Fishmod.fur.client.layer.HeldItemGeoLayer;
import com.Fishmod.fur.client.layer.HeldItemGeoLayer.Grip;

import com.Fishmod.fur.client.model.ForsakenModel;
import com.Fishmod.fur.entities.ForsakenEntity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

@OnlyIn(Dist.CLIENT)
public class ForsakenRenderer extends GeoEntityRenderer<ForsakenEntity> {
	private static final String LEFT_HAND = "handle_l";
	private static final String RIGHT_HAND = "handle_r";

	public ForsakenRenderer(EntityRendererProvider.Context context) {
		super(context, new ForsakenModel());
		this.shadowRadius = 0.5F;

		this.addRenderLayer(new HeldItemGeoLayer<>(this, LEFT_HAND, RIGHT_HAND, new Grip(1.5F, -0.15F), new Grip(1.33F, 0.15F)));
	}
}
