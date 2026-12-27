package com.Fishmod.fur.client.renderer.entity;

import com.Fishmod.fur.client.layer.HeldItemGeoLayer;
import com.Fishmod.fur.client.layer.HeldItemGeoLayer.Grip;
import com.Fishmod.fur.entities.tameable.ScarecrowEntity;

import com.Fishmod.fur.client.layer.ScarecrowCollarLayer;
import com.Fishmod.fur.client.model.ScarecrowModel;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

@OnlyIn(Dist.CLIENT)
public class ScarecrowRenderer extends GeoEntityRenderer<ScarecrowEntity> {
	// Pre-define our bone names for easy and consistent reference later
	private static final String LEFT_HAND = "handle_l";
	private static final String RIGHT_HAND = "handle_r";
	
    public ScarecrowRenderer(EntityRendererProvider.Context rendermanagerIn) {
    	super(rendermanagerIn, new ScarecrowModel());
        this.shadowRadius = 0.5F;
        
    	this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
    	this.addRenderLayer(new ScarecrowCollarLayer<>(this));   	
        
 		// Add some held item rendering
        this.addRenderLayer(new HeldItemGeoLayer<>(this, LEFT_HAND, RIGHT_HAND, new Grip(1.33F, 0.15F), new Grip(1.33F, 0.15F)));
    }
}
