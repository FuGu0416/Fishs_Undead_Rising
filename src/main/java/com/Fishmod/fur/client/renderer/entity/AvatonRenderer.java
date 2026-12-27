package com.Fishmod.fur.client.renderer.entity;

import com.Fishmod.fur.client.model.AvatonModel;
import com.Fishmod.fur.entities.floating.AvatonEntity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

@OnlyIn(Dist.CLIENT)
public class AvatonRenderer extends GeoEntityRenderer<AvatonEntity> {
	
    public AvatonRenderer(EntityRendererProvider.Context rendermanagerIn) {
    	super(rendermanagerIn, new AvatonModel());
        this.shadowRadius = 0.0F;
    }
}
