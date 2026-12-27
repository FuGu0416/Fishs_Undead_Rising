package com.Fishmod.fur.client.renderer.entity;

import com.Fishmod.fur.client.layer.HeldItemGeoLayer;
import com.Fishmod.fur.client.layer.HeldItemGeoLayer.Grip;
import com.Fishmod.fur.entities.tameable.unburied.UnburiedEntity;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.Fishmod.fur.client.model.UnburiedModel;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.ItemArmorGeoLayer;

@OnlyIn(Dist.CLIENT)
public class AbstractUnburiedRenderer extends GeoEntityRenderer<UnburiedEntity> {
	// Pre-define our bone names for easy and consistent reference later
	private static final String LEFT_HAND = "handle_r";
	private static final String RIGHT_HAND = "handle_l";
	private static final String LEFT_BOOT = "boot_r";
	private static final String RIGHT_BOOT = "boot_l";
	private static final String LEFT_ARMOR_LEG = "armor_leg_r";
	private static final String RIGHT_ARMOR_LEG = "armor_leg_l";
	private static final String CHESTPLATE = "chestplate";
	private static final String RIGHT_SLEEVE = "sleeve_l";
	private static final String LEFT_SLEEVE = "sleeve_r";
	private static final String HELMET = "helmet";

    public AbstractUnburiedRenderer(EntityRendererProvider.Context rendermanagerIn) {
    	super(rendermanagerIn, new UnburiedModel());
        this.shadowRadius = 0.5F;

		// Add some armor rendering
		addRenderLayer(new ItemArmorGeoLayer<>(this) {
			@Nullable
			@Override
			protected ItemStack getArmorItemForBone(GeoBone bone, UnburiedEntity animatable) {
				// Return the items relevant to the bones being rendered for additional rendering
				return switch (bone.getName()) {
					case LEFT_BOOT, RIGHT_BOOT -> this.bootsStack;
					case LEFT_ARMOR_LEG, RIGHT_ARMOR_LEG -> this.leggingsStack;
					case CHESTPLATE, RIGHT_SLEEVE, LEFT_SLEEVE -> this.chestplateStack;
					case HELMET -> this.helmetStack;
					default -> null;
				};
			}

			// Return the equipment slot relevant to the bone we're using
			@Nonnull
			@Override
			protected EquipmentSlot getEquipmentSlotForBone(GeoBone bone, ItemStack stack, UnburiedEntity animatable) {
				return switch (bone.getName()) {
					case LEFT_BOOT, RIGHT_BOOT -> EquipmentSlot.FEET;
					case LEFT_ARMOR_LEG, RIGHT_ARMOR_LEG -> EquipmentSlot.LEGS;
					case RIGHT_SLEEVE, LEFT_SLEEVE, CHESTPLATE -> EquipmentSlot.CHEST;
					case HELMET -> EquipmentSlot.HEAD;
					default -> super.getEquipmentSlotForBone(bone, stack, animatable);
				};
			}

			// Return the ModelPart responsible for the armor pieces we want to render
			@Nonnull
			@Override
			protected ModelPart getModelPartForBone(GeoBone bone, EquipmentSlot slot, ItemStack stack, UnburiedEntity animatable, HumanoidModel<?> baseModel) {
				return switch (bone.getName()) {
					case LEFT_BOOT, LEFT_ARMOR_LEG -> baseModel.leftLeg;
					case RIGHT_BOOT, RIGHT_ARMOR_LEG -> baseModel.rightLeg;
					case RIGHT_SLEEVE -> baseModel.rightArm;
					case LEFT_SLEEVE -> baseModel.leftArm;
					case CHESTPLATE -> baseModel.body;
					case HELMET -> baseModel.head;
					default -> super.getModelPartForBone(bone, slot, stack, animatable, baseModel);
				};
			}
		});

		// Add some held item rendering
		this.addRenderLayer(new HeldItemGeoLayer<>(this, LEFT_HAND, RIGHT_HAND, Grip.PLAIN, Grip.PLAIN));
    }
}
