package com.Fishmod.mod_LavaCow.entities.ai;

import java.util.Comparator;
import java.util.List;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityTameable;

/** Walks to the closest dropped item, as long as the mob's main hand is empty. */
public class EntityAITargetItem extends EntityAITarget {
    protected EntityItem targetEntity;

    public EntityAITargetItem(EntityCreature creature, boolean checkSight) {
        super(creature, checkSight, false);
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        if (this.taskOwner.isRiding() || this.taskOwner.getControllingPassenger() != null
                || (this.taskOwner instanceof EntityTameable && ((EntityTameable) this.taskOwner).isSitting())
                || !this.taskOwner.getHeldItemMainhand().isEmpty()) {
            return false;
        }

        double range = this.getTargetDistance();
        List<EntityItem> list = this.taskOwner.world.getEntitiesWithinAABB(EntityItem.class, this.taskOwner.getEntityBoundingBox().grow(range, 4.0D, range),
                item -> item != null && item.isEntityAlive() && !item.getItem().isEmpty());

        this.targetEntity = list.stream().min(Comparator.comparingDouble(this.taskOwner::getDistanceSq)).orElse(null);

        return this.targetEntity != null;
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.targetEntity != null && this.targetEntity.isEntityAlive() && this.taskOwner.getHeldItemMainhand().isEmpty() && !this.taskOwner.getNavigator().noPath();
    }

    @Override
    public void startExecuting() {
        this.moveToItem();
        super.startExecuting();
    }

    @Override
    public void resetTask() {
        this.taskOwner.getNavigator().clearPath();
        this.targetEntity = null;
        super.resetTask();
    }

    @Override
    public void updateTask() {
        if (this.targetEntity == null) {
            return;
        }

        this.moveToItem();

        if (this.taskOwner.onGround && this.taskOwner.canEntityBeSeen(this.targetEntity)) {
            this.taskOwner.getMoveHelper().setMoveTo(this.targetEntity.posX, this.targetEntity.posY, this.targetEntity.posZ, 1.0D);
        }
    }

    private void moveToItem() {
        this.taskOwner.getNavigator().tryMoveToXYZ(this.targetEntity.posX, this.targetEntity.posY, this.targetEntity.posZ, 1.0D);
    }
}
