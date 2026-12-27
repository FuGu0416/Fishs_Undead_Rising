package com.Fishmod.mod_LavaCow.entities.ai;

import com.Fishmod.mod_LavaCow.entities.tameable.FURTameableEntity;

import net.minecraft.entity.EntityPredicate;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.goal.TargetGoal;

/**
 * Makes a minion summoned by another mob attack whatever its summoner is attacking.
 *
 * <p>The owner has to be looked up on every check: goals are created inside the {@code MobEntity}
 * constructor, before the summoner has been assigned, so an owner cached in a field is always null.
 */
public class CopyOwnerTargetGoal extends TargetGoal {
	private final EntityPredicate copyOwnerTargeting = (new EntityPredicate()).allowUnseeable().ignoreInvisibilityTesting();
	private final FURTameableEntity minion;
	private LivingEntity ownerTarget;

	public CopyOwnerTargetGoal(FURTameableEntity minion) {
		super(minion, false);
		this.minion = minion;
	}

	@Override
	public boolean canUse() {
		LivingEntity owner = this.minion.getOwner();

		if (owner instanceof MobEntity && ((MobEntity) owner).isAggressive() && this.canAttack(((MobEntity) owner).getTarget(), this.copyOwnerTargeting)) {
			this.ownerTarget = ((MobEntity) owner).getTarget();
			return true;
		}

		return false;
	}

	@Override
	public void start() {
		this.minion.setTarget(this.ownerTarget);
		super.start();
	}
}
