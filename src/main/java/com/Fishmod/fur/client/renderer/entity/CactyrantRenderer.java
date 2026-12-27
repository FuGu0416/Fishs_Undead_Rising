package com.Fishmod.fur.client.renderer.entity;

import com.Fishmod.fur.entities.CactyrantEntity;
import com.Fishmod.fur.client.model.CactyrantModel;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

@OnlyIn(Dist.CLIENT)
public class CactyrantRenderer extends GeoEntityRenderer<CactyrantEntity> {
	
    public CactyrantRenderer(EntityRendererProvider.Context rendermanagerIn) {
    	super(rendermanagerIn, new CactyrantModel());
        this.shadowRadius = 0.5F;
    }
    
    @Override
	public boolean isShaking(CactyrantEntity entity) {
    	return super.isShaking(entity) || entity.isShaking();
	}
}
