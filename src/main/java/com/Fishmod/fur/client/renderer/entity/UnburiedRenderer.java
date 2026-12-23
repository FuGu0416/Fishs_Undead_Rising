package com.Fishmod.fur.client.renderer.entity;

import com.Fishmod.fur.client.renderer.layer.OptionalGlowingGeoLayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;

public class UnburiedRenderer extends AbstractUnburiedRenderer {
	public UnburiedRenderer(Context rendermanagerIn) {
		super(rendermanagerIn);
		this.addRenderLayer(new OptionalGlowingGeoLayer<>(this));
	}
}
