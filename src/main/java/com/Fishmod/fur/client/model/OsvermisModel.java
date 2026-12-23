package com.Fishmod.fur.client.model;

import com.Fishmod.fur.mod_LavaCow;
import com.Fishmod.fur.entities.OsvermisEntity;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class OsvermisModel extends GeoModel<OsvermisEntity> {
    private static final ResourceLocation TEXTURE                  = new ResourceLocation(mod_LavaCow.MODID, "textures/mobs/osvermis/osvermis.png");
    private static final ResourceLocation TEXTURE_SOUL_SAND_VALLEY = new ResourceLocation(mod_LavaCow.MODID, "textures/mobs/osvermis/osvermis1.png");
    private static final ResourceLocation TEXTURE_DESERT           = new ResourceLocation(mod_LavaCow.MODID, "textures/mobs/osvermis/osvermis2.png");
    private static final ResourceLocation ANIMATIONS         = new ResourceLocation(mod_LavaCow.MODID, "animations/osvermis.animation.json");
    private static final ResourceLocation MODEL               = new ResourceLocation(mod_LavaCow.MODID, "geo/osvermis.geo.json");

    @Override
    public ResourceLocation getTextureResource(OsvermisEntity object) {
        return switch (object.getSkin()) {
            case 1 -> TEXTURE_SOUL_SAND_VALLEY;
            case 2 -> TEXTURE_DESERT;
            default -> TEXTURE;
        };
    }

    @Override
    public ResourceLocation getAnimationResource(OsvermisEntity animatable) {
        return ANIMATIONS;
    }

    @Override
    public ResourceLocation getModelResource(OsvermisEntity animatable) {
        return MODEL;
    }
}
