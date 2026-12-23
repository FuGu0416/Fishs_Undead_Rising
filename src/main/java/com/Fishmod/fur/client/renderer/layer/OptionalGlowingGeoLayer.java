package com.Fishmod.fur.client.renderer.layer;

import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * {@link AutoGlowingGeoLayer} for mobs whose skins don't all have a "_glowmask". GeckoLib renders a
 * glow layer with no mask file as solid black over the whole model, so those skins are skipped.
 */
public class OptionalGlowingGeoLayer<T extends GeoAnimatable> extends AutoGlowingGeoLayer<T> {
    // Per renderer instance; renderers are rebuilt on resource reload, which drops this cache.
    private final Map<ResourceLocation, Boolean> hasMask = new HashMap<>();

    public OptionalGlowingGeoLayer(GeoRenderer<T> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, T animatable, BakedGeoModel bakedModel, RenderType renderType,
            MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        boolean masked = this.hasMask.computeIfAbsent(getTextureResource(animatable), texture -> Minecraft.getInstance()
                .getResourceManager()
                .getResource(new ResourceLocation(texture.getNamespace(), texture.getPath().replace(".png", "_glowmask.png")))
                .isPresent());
        if (masked) {
            super.render(poseStack, animatable, bakedModel, renderType, bufferSource, buffer, partialTick, packedLight, packedOverlay);
        }
    }
}
