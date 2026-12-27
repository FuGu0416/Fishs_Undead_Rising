package com.Fishmod.fur.entities.ai;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.item.ItemEntity;

/** Fetches a nearby dropped item while the mob's main hand is empty. */
public class EntityAITargetItem extends TargetGoal {
	private static final int TARGET_CHANCE = 10;
	/** Goal ticks between path refreshes. */
	private static final int REPATH_INTERVAL = 5;

	protected ItemEntity targetEntity;
	private int repathTimer;

	public EntityAITargetItem(Mob creature, boolean checkSight) {
		super(creature, checkSight, false);
		this.setFlags(EnumSet.of(Goal.Flag.MOVE));
	}

	@Override
	public boolean canUse() {
		if (this.mob.isPassenger() || this.mob.getControllingPassenger() != null
				|| (this.mob instanceof TamableAnimal tamable && tamable.isInSittingPose())
				|| !this.mob.getMainHandItem().isEmpty()
				|| this.mob.getRandom().nextInt(TARGET_CHANCE) != 0) {
			return false;
		}

		double range = this.getFollowDistance();
		List<ItemEntity> list = this.mob.level().getEntitiesOfClass(ItemEntity.class, this.mob.getBoundingBox().inflate(range, 4.0D, range),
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
		if (--this.repathTimer <= 0) {
			this.moveToItem();
		}

		if (this.mob.onGround() && this.mob.hasLineOfSight(this.targetEntity)) {
			this.mob.getMoveControl().setWantedPosition(this.targetEntity.getX(), this.targetEntity.getY(), this.targetEntity.getZ(), 1.0D);
		}
	}

	private void moveToItem() {
		this.repathTimer = REPATH_INTERVAL;
		this.mob.getNavigation().moveTo(this.targetEntity.getX(), this.targetEntity.getY(), this.targetEntity.getZ(), 1.0D);
	}
}
