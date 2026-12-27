package com.Fishmod.fur.item;

import java.util.function.Supplier;

import com.Fishmod.fur.config.FURConfig;
import com.Fishmod.fur.core.SpawnUtil;
import com.Fishmod.fur.init.FURItemRegistry;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

public class MoltenHammerItem extends FURWeaponItem {

	public MoltenHammerItem(Properties properties, Tier material, int damage, float attackspeed, double reach, Supplier<Item> repair, Boolean hasDesc) {
		super(properties, material, damage, attackspeed, reach, repair, hasDesc);
	}
	
    /**
     * Current implementations of this method in child classes do not use the entry argument beside ev. They just raise
     * the damage on the stack.
     */
	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {	
		int i = attacker.getMainHandItem().getEnchantmentLevel(Enchantments.FIRE_ASPECT);			
		target.setSecondsOnFire((i + 2) * 4);
		target.playSound(SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, 1.0F, 0.85F);
			
        return super.hurtEnemy(stack, target, attacker);
    }

    private static boolean canHit(Player player, LivingEntity target) {
    	if (target == player || target.isSpectator()) {
    		return false;
    	}

    	if (target instanceof Player other) {
    		return FURConfig.MoltenHammer_PVP.get() && player.canHarmPlayer(other);
    	}

    	return !(target instanceof TamableAnimal pet && pet.isOwnedBy(player));
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity living, int remainingticks) {
    	if (!(living instanceof Player player) || (this.getUseDuration(stack) - remainingticks) < 6) return;
    	
		float f = BowItem.getPowerForTime((this.getUseDuration(stack) - remainingticks));
		double radius = 5.0D * f;
		float damage;
		int cooldown;
		SimpleParticleType particle;
		SimpleParticleType particle1;
		
		if (stack.getItem() == FURItemRegistry.SOULFORGED_HAMMER.get()) {
			damage = FURConfig.SoulFireHammer_Damage.get().floatValue();
			cooldown = FURConfig.SoulFireHammer_Cooldown.get();
			particle = ParticleTypes.SOUL_FIRE_FLAME;
			particle1 = ParticleTypes.SOUL;
		} else { // Molten Hammer
			damage = FURConfig.MoltenHammer_Damage.get().floatValue();
			cooldown = FURConfig.MoltenHammer_Cooldown.get();
			particle = ParticleTypes.FLAME;
			particle1 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
		}
		
		int fire_aspect = stack.getEnchantmentLevel(Enchantments.FIRE_ASPECT);
		int knockback = stack.getEnchantmentLevel(Enchantments.KNOCKBACK);

		if (!level.isClientSide()) {
			for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius), entity -> canHit(player, entity))) {
				target.setSecondsOnFire(2 * fire_aspect);
				target.hurt(target.damageSources().playerAttack(player), damage + EnchantmentHelper.getDamageBonus(stack, target.getMobType()));

				if (knockback > 0) {
					target.knockback(knockback * 0.5D, player.getX() - target.getX(), player.getZ() - target.getZ());
				}

				// Post-attack enchantment procs (bane-of-arthropods slowdown, corrosive corrode, and
				// any future doPostAttack enchantment) — same hook vanilla melee uses.
				EnchantmentHelper.doPostDamageEffects(player, target);
			}
		}
		
		SpawnUtil.LavaBurst(level, player.getX(), player.getY() + 1.0D, player.getZ(), radius, particle);
		SpawnUtil.LavaBurst(level, player.getX(), player.getY() + 1.0D, player.getZ(), radius * 0.5D, particle1);

        stack.hurtAndBreak(16, player, (entity) -> {
			entity.broadcastBreakEvent(EquipmentSlot.MAINHAND);
		});
        
        player.playSound(SoundEvents.GENERIC_EXPLODE, 1.0F, 1.0F);
        player.getCooldowns().addCooldown(this, cooldown * 20);
    }
    
    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getDamageValue() >= stack.getMaxDamage() - 1) {
            return InteractionResultHolder.fail(stack);
        } else {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
    }    
}
