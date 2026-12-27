package com.Fishmod.fur.client.renderer.entity;

import com.Fishmod.fur.client.model.ScarabModel;
import com.Fishmod.fur.entities.tameable.ScarabEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

@OnlyIn(Dist.CLIENT)
public class ScarabRenderer extends GeoEntityRenderer<ScarabEntity> {
	
    public ScarabRenderer(EntityRendererProvider.Context rendermanagerIn) {
    	super(rendermanagerIn, new ScarabModel());
    	this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
        this.shadowRadius = 0.5F;
    }
}
