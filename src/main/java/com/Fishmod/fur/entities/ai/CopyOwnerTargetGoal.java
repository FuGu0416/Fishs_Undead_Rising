package com.Fishmod.fur.entities.ai;

import com.Fishmod.fur.entities.tameable.FURTameableEntity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Monster;

/**
 * Makes a minion summoned by another monster attack whatever its summoner is attacking.
 *
 * <p>The owner has to be looked up on every check: goals are created inside the {@code Mob}
 * constructor, before the summoner has been assigned, so an owner cached in a field is always null.
 */
public class CopyOwnerTargetGoal extends TargetGoal {
	private final TargetingConditions copyOwnerTargeting = TargetingConditions.forNonCombat().ignoreLineOfSight().ignoreInvisibilityTesting();
	private final FURTameableEntity minion;
	private LivingEntity ownerTarget;

	public CopyOwnerTargetGoal(FURTameableEntity minion) {
		super(minion, false);
		this.minion = minion;
	}

	@Override
	public boolean canUse() {
		if (this.minion.getOwner() instanceof Monster owner && owner.isAggressive() && this.canAttack(owner.getTarget(), this.copyOwnerTargeting)) {
			this.ownerTarget = owner.getTarget();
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
