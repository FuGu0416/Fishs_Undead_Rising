package com.Fishmod.mod_LavaCow.entities.ai;

import java.util.Comparator;
import java.util.List;

import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.ai.goal.TargetGoal;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.item.Food;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundEvents;

/** Walks to a nearby dropped meat item, eats one of it and heals 10% of max health. */
public class EntityAIPickupMeat extends TargetGoal {
	private static final int TARGET_CHANCE = 10;

	private ItemEntity meat;
	private boolean eaten;

	public EntityAIPickupMeat(CreatureEntity creature, boolean checkSight) {
		super(creature, checkSight, false);
	}

	private static boolean isMeat(ItemEntity item) {
		ItemStack stack = item.getItem();
		Food food = stack.isEmpty() ? null : stack.getItem().getFoodProperties();
		return food != null && food.isMeat();
	}

	@Override
	public boolean canUse() {
		if (this.mob.getRandom().nextInt(TARGET_CHANCE) != 0) {
			return false;
		}

		double range = this.getFollowDistance();
		List<ItemEntity> list = this.mob.level.getEntitiesOfClass(ItemEntity.class, this.mob.getBoundingBox().inflate(range, 4.0D, range), EntityAIPickupMeat::isMeat);
		this.meat = list.stream().min(Comparator.comparingDouble(this.mob::distanceToSqr)).orElse(null);

		return this.meat != null;
	}

	@Override
	public boolean canContinueToUse() {
		return !this.eaten && this.meat != null && this.meat.isAlive() && !this.mob.getNavigation().isDone();
	}

	@Override
	public void start() {
		this.eaten = false;
		this.mob.getNavigation().moveTo(this.meat.getX(), this.meat.getY(), this.meat.getZ(), 1.0D);
		super.start();
	}

	@Override
	public void stop() {
		this.meat = null;
		super.stop();
	}

	@Override
	public void tick() {
		if (!this.eaten && this.meat.isAlive() && this.mob.distanceToSqr(this.meat) < 1.5D) {
			this.meat.getItem().shrink(1);
			this.mob.playSound(SoundEvents.GENERIC_EAT, 1.0F, 1.0F);
			this.mob.heal(this.mob.getMaxHealth() * 0.1F);
			// canContinueToUse() ends the goal from here.
			this.eaten = true;
		}
	}
}
