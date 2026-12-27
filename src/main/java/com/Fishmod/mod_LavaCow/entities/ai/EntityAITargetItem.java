package com.Fishmod.mod_LavaCow.entities.ai;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.TargetGoal;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.passive.TameableEntity;

/** Walks to the closest dropped item the mob is able to take, as long as its main hand is empty. */
public class EntityAITargetItem extends TargetGoal {
	private static final int TARGET_CHANCE = 10;

	protected ItemEntity targetEntity;

	public EntityAITargetItem(CreatureEntity creature, boolean checkSight) {
		super(creature, checkSight, false);
		this.setFlags(EnumSet.of(Goal.Flag.MOVE));
	}

	@Override
	public boolean canUse() {
		if (this.mob.isPassenger() || this.mob.getControllingPassenger() != null
				|| (this.mob instanceof TameableEntity && ((TameableEntity) this.mob).isInSittingPose())
				|| !this.mob.getMainHandItem().isEmpty()
				|| this.mob.getRandom().nextInt(TARGET_CHANCE) != 0) {
			return false;
		}

		double range = this.getFollowDistance();
		List<ItemEntity> list = this.mob.level.getEntitiesOfClass(ItemEntity.class, this.mob.getBoundingBox().inflate(range, 4.0D, range),
				item -> !item.getItem().isEmpty() && this.mob.canTakeItem(item.getItem()));
		this.targetEntity = list.stream().min(Comparator.comparingDouble(this.mob::distanceToSqr)).orElse(null);

		return this.targetEntity != null;
	}

	@Override
	public boolean canContinueToUse() {
		return this.targetEntity != null && this.targetEntity.isAlive() && this.mob.getMainHandItem().isEmpty() && !this.mob.getNavigation().isDone();
	}

	@Override
	public void start() {
		this.moveToItem();
		super.start();
	}

	@Override
	public void stop() {
		this.mob.getNavigation().stop();
		this.targetEntity = null;
		super.stop();
	}

	@Override
	public void tick() {
		this.moveToItem();

		if (this.mob.isOnGround() && this.mob.canSee(this.targetEntity)) {
			this.mob.getMoveControl().setWantedPosition(this.targetEntity.getX(), this.targetEntity.getY(), this.targetEntity.getZ(), 1.0D);
		}
	}

	private void moveToItem() {
		this.mob.getNavigation().moveTo(this.targetEntity.getX(), this.targetEntity.getY(), this.targetEntity.getZ(), 1.0D);
	}
}
