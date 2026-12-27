package com.Fishmod.fur.client.renderer.entity;

import com.Fishmod.fur.client.model.PteraModel;
import com.Fishmod.fur.entities.flying.PteraEntity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PteraRenderer extends FlyingMobRenderer<PteraEntity> {
	
    public PteraRenderer(EntityRendererProvider.Context rendermanagerIn) {
    	super(rendermanagerIn, new PteraModel());
        this.shadowRadius = 0.5F;
    }
}
