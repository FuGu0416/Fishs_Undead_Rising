package com.Fishmod.fur.entities.ai;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

/** Walks to a nearby dropped meat item, eats one of it and heals 10% of max health. */
public class EntityAIPickupMeat extends TargetGoal {
	private static final int TARGET_CHANCE = 10;

	private ItemEntity meat;
	private boolean eaten;

	public EntityAIPickupMeat(Mob creature, boolean checkSight) {
		super(creature, checkSight, false);
		this.setFlags(EnumSet.of(Goal.Flag.TARGET));
	}

	private static boolean isMeat(ItemEntity item) {
		ItemStack stack = item.getItem();
		FoodProperties food = stack.isEmpty() ? null : stack.getItem().getFoodProperties();
		return food != null && food.isMeat();
	}

	@Override
	public boolean canUse() {
		if (this.mob.getRandom().nextInt(TARGET_CHANCE) != 0) {
			return false;
		}

		double range = this.getFollowDistance();
		List<ItemEntity> list = this.mob.level().getEntitiesOfClass(ItemEntity.class, this.mob.getBoundingBox().inflate(range, 4.0D, range), EntityAIPickupMeat::isMeat);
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
