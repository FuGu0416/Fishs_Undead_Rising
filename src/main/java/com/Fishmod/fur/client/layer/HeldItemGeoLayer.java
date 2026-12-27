package com.Fishmod.fur.client.layer;

import javax.annotation.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;

/** Renders whatever a mob holds on its two hand bones. */
@OnlyIn(Dist.CLIENT)
public class HeldItemGeoLayer<T extends Mob & GeoAnimatable> extends BlockAndItemGeoLayer<T> {
	private final String leftHand;
	private final String rightHand;
	private final Grip mainHandGrip;
	private final Grip offhandGrip;

	/** How large an item is drawn, and how far it is then shifted along the hand. */
	public record Grip(float scale, float offset) {
		public static final Grip PLAIN = new Grip(1.0F, 0.0F);
	}

	public HeldItemGeoLayer(GeoRenderer<T> renderer, String leftHand, String rightHand, Grip mainHandGrip, Grip offhandGrip) {
		super(renderer);
		this.leftHand = leftHand;
		this.rightHand = rightHand;
		this.mainHandGrip = mainHandGrip;
		this.offhandGrip = offhandGrip;
	}

	@Nullable
	@Override
	protected ItemStack getStackForBone(GeoBone bone, T animatable) {
		if (bone.getName().equals(this.leftHand)) {
			return animatable.isLeftHanded() ? animatable.getMainHandItem() : animatable.getOffhandItem();
		}

		if (bone.getName().equals(this.rightHand)) {
			return animatable.isLeftHanded() ? animatable.getOffhandItem() : animatable.getMainHandItem();
		}

		return null;
	}

	@Override
	protected ItemDisplayContext getTransformTypeForStack(GeoBone bone, ItemStack stack, T animatable) {
		return ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
	}

	@Override
	protected void renderStackForBone(PoseStack poseStack, GeoBone bone, ItemStack stack, T animatable,
			MultiBufferSource bufferSource, float partialTick, int packedLight, int packedOverlay) {
		boolean mainHand = stack == animatable.getMainHandItem();
		Grip grip = mainHand ? this.mainHandGrip : this.offhandGrip;

		poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));

		if (stack.getItem() instanceof ShieldItem) {
			poseStack.translate(0.0D, 0.125D, mainHand ? -0.25D : 0.25D);
			if (!mainHand) {
				poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
			}
		}

		poseStack.scale(grip.scale(), grip.scale(), grip.scale());
		poseStack.translate(0.0F, grip.offset(), 0.0F);

		super.renderStackForBone(poseStack, bone, stack, animatable, bufferSource, partialTick, packedLight, packedOverlay);
	}
}
