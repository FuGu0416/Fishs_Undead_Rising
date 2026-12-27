package com.Fishmod.fur.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

public class EffectFear extends MobEffect {

	public EffectFear() {
        super(MobEffectCategory.HARMFUL, 0xCD5A1E);
	}
    
    @Override
    public void applyEffectTick(LivingEntity entityLivingBaseIn, int amplifier) {       
        if(entityLivingBaseIn instanceof PathfinderMob mob) {
        	Vec3 vec = LandRandomPos.getPos(mob, 20, 5);
        	mob.setTarget(null);
        	mob.setLastHurtByMob(null);
        	if(vec != null) {
        		mob.getNavigation().moveTo(vec.x, vec.y, vec.z, 1.0D);
        	}
        }
    }
    
    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration % 10 == 0;
    }

    @Override
    public void removeAttributeModifiers(LivingEntity entity, AttributeMap attributeMap, int amplifier) {
        super.removeAttributeModifiers(entity, attributeMap, amplifier);
        LegacyModifiers.remove(attributeMap, Attributes.ATTACK_DAMAGE, LegacyModifiers.VANILLA_WEAKNESS, this);
        LegacyModifiers.remove(attributeMap, Attributes.MOVEMENT_SPEED, LegacyModifiers.VANILLA_SPEED, this);
    }
}
