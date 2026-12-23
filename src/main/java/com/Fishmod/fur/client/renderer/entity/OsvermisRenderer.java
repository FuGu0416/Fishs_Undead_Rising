package com.Fishmod.fur.client.renderer.entity;

import com.Fishmod.fur.client.renderer.layer.OptionalGlowingGeoLayer;
import com.Fishmod.fur.client.model.OsvermisModel;
import com.Fishmod.fur.entities.OsvermisEntity;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * Sinking and surfacing are animated by the {@code dig_in}/{@code dig_out} clips. The renderer only
 * stops drawing the worm once {@link OsvermisEntity#isHidden()}. Shadow shrinks to nothing at the
 * same point, and {@code isHidden()} is the same
 * check {@link OsvermisEntity#hurt} uses to go untouchable, so visibility and invulnerability can
 * no longer disagree the way 1.16.5's separate 1.5/3.0 thresholds did.
 */
@OnlyIn(Dist.CLIENT)
public class OsvermisRenderer extends GeoEntityRenderer<OsvermisEntity> {

    public OsvermisRenderer(EntityRendererProvider.Context context) {
        super(context, new OsvermisModel());
        this.shadowRadius = 0.5F;

        // Only the Soul Sand Valley skin has a "_glowmask".
        this.addRenderLayer(new OptionalGlowingGeoLayer<>(this));
    }

    @Override
    public void render(OsvermisEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        boolean hidden = entity.isHidden();
        this.shadowRadius = hidden ? 0.0F : 0.5F;

        if (!hidden) {
            super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        }
    }
}
