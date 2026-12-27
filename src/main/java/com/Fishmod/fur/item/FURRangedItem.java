package com.Fishmod.fur.item;

import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import com.Fishmod.fur.entities.projectiles.CactusThornEntity;
import com.Fishmod.fur.entities.projectiles.DeathCoilEntity;
import com.Fishmod.fur.entities.projectiles.EnchantableFireBallEntity;
import com.Fishmod.fur.init.FUREntityRegistry;
import com.Fishmod.fur.init.FURItemRegistry;
import com.Fishmod.fur.init.FURSoundRegistry;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class FURRangedItem extends CrossbowItem {
		
	private Supplier<Item> ammo = null;
	private final Supplier<EntityType<? extends Entity>> shot;

	public FURRangedItem(Supplier<Item> ammo, Supplier<EntityType<?>> shot, Item.Properties properties) {
		super(properties);
        this.ammo = ammo;
        this.shot = shot;
	}

	public ItemStack getProjectile(ItemStack stack, Player player) {
	   if (!(stack.getItem() instanceof ProjectileWeaponItem) || this.ammo == null) {
		   return ItemStack.EMPTY;
       } else {
    	   Predicate<ItemStack> predicate = ((ProjectileWeaponItem)stack.getItem()).getSupportedHeldProjectiles();
    	   ItemStack itemstack = ProjectileWeaponItem.getHeldProjectile(player, predicate);
    	   if (!itemstack.isEmpty()) {
    		   return itemstack;
    	   } else {
    		   predicate = ((ProjectileWeaponItem)stack.getItem()).getAllSupportedProjectiles();

    		   for(int i = 0; i < player.getInventory().getContainerSize(); ++i) {
    			   ItemStack itemstack1 = player.getInventory().getItem(i);
	               if (predicate.test(itemstack1)) {
	            	   return itemstack1;
	               }
	            }

	            return player.getAbilities().instabuild ? new ItemStack(this.ammo.get()) : ItemStack.EMPTY;
    	   }
       }
	}
			
	@Override		
    public Predicate<ItemStack> getAllSupportedProjectiles() {
	    return (stack) -> {
	        return this.ammo != null && stack.getItem().equals(this.ammo.get());
	    };
	}
	
    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }
	
    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        EnchantmentCategory category = enchantment.category;
        
        if (stack.getItem().equals(FURItemRegistry.THORN_SHOOTER.get())) {
	        return category.equals(EnchantmentCategory.BOW)
	            || category.equals(EnchantmentCategory.CROSSBOW);
        } else if (stack.getItem().equals(FURItemRegistry.WAR.get())) {
	        return enchantment != Enchantments.PIERCING &&
	        	   enchantment != Enchantments.FLAMING_ARROWS &&
	        		(category.equals(EnchantmentCategory.BOW)
	            || category.equals(EnchantmentCategory.CROSSBOW));
        } else if (stack.getItem().equals(FURItemRegistry.SWARMER_LAUNCHER.get())) {
	        return enchantment != Enchantments.PIERCING &&
	               enchantment != Enchantments.MULTISHOT &&
	               (category.equals(EnchantmentCategory.BOW)
	            || category.equals(EnchantmentCategory.CROSSBOW));
        } else if (stack.getItem().equals(FURItemRegistry.FORSAKEN_STAFF.get())) {
	        // Death Coil honours Power (damage), Punch (knockback) and Flame (fire) from shoot_forsaken_staff.
	        // Piercing/Multishot don't apply — a single coil that removes itself on impact.
	        return enchantment != Enchantments.PIERCING &&
	               enchantment != Enchantments.MULTISHOT &&
	               (category.equals(EnchantmentCategory.BOW)
	            || category.equals(EnchantmentCategory.CROSSBOW));
        }

        return super.canApplyAtEnchantingTable(stack, enchantment);
    }
	
	public static boolean isCharged(ItemStack stack) {
		CompoundTag compoundtag = stack.getTag();
		return compoundtag != null && compoundtag.getBoolean("Charged");
	}
		
	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entityLiving, int timeLeft) {
	}
	
	@Override
	public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
	    if (!(user instanceof Player player) || level.isClientSide()) return;

		int interval = Math.max(1, 7 - stack.getEnchantmentLevel(Enchantments.QUICK_CHARGE));
	    if (remaining % interval == 0 && stack.getItem().equals(FURItemRegistry.THORN_SHOOTER.get())) {
	    	this.fireVolley(level, player, stack, step -> this.shoot_thorn_shooter(level, player, stack, isFree(player, stack), step));
	    }
	}

	/** Creative players and Infinity spend no ammo. */
	private static boolean isFree(Player player, ItemStack stack) {
		return player.getAbilities().instabuild || stack.getEnchantmentLevel(Enchantments.INFINITY_ARROWS) > 0;
	}

	/**
	 * Fires one projectile, plus one more to each side per Multishot level, for as long as the ammo lasts.
	 * @param shooter fires a single projectile; its argument is the number of steps off the line of aim
	 * @return whether there was anything to fire
	 */
	private boolean fireVolley(Level level, Player player, ItemStack stack, IntConsumer shooter) {
		boolean free = isFree(player, stack);
		ItemStack ammoStack = this.getProjectile(stack, player);

		if (ammoStack.isEmpty() && !free) {
			return false;
		}

		if (level.isClientSide()) {
			return true;
		}

		int multishot_lvl = stack.getEnchantmentLevel(Enchantments.MULTISHOT);
		for (int shot = 0; shot <= multishot_lvl * 2; shot++) {
			// 0, 1, -1, 2, -2...
			shooter.accept(shot % 2 == 0 ? -shot / 2 : (shot + 1) / 2);

			if (!free) {
				ammoStack.shrink(1);
				if (ammoStack.isEmpty()) {
					player.getInventory().removeItem(ammoStack);
					break;
				}
			}
		}

		return true;
	}
		
	/**
	* Called when the player stops using an Item (stops holding the right mouse button).
	*/
	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		stack.getOrCreateTag().putBoolean("Charged", true);
		if (stack.getItem().equals(FURItemRegistry.THORN_SHOOTER.get())) {
		    player.startUsingItem(hand);
		} else if (stack.getItem().equals(FURItemRegistry.FORSAKEN_STAFF.get())) {
			int power_lvl = stack.getEnchantmentLevel(Enchantments.POWER_ARROWS);

			if (!level.isClientSide) {
				this.shoot_forsaken_staff(level, player, stack);
			}

			player.getCooldowns().addCooldown(this, 40 - (power_lvl * 2));
		} else if (stack.getItem().equals(FURItemRegistry.WAR.get())) {
			if (!this.fireVolley(level, player, stack, step -> this.shoot_war(level, player, stack, step))) {
				return super.use(level, player, hand);
			}

			player.getCooldowns().addCooldown(this, 20 - (stack.getEnchantmentLevel(Enchantments.QUICK_CHARGE) * 2));
		} else if (stack.getItem().equals(FURItemRegistry.SWARMER_LAUNCHER.get())) {
			if (!this.fireVolley(level, player, stack, step -> this.shoot_swarmer_launcher(level, player, stack, step))) {
				return super.use(level, player, hand);
			}

			player.getCooldowns().addCooldown(this, 20 - (stack.getEnchantmentLevel(Enchantments.QUICK_CHARGE) * 2));
		}
	    
	    return InteractionResultHolder.consume(player.getItemInHand(hand));
	}
	
	private void shoot_thorn_shooter(Level level, Player player, ItemStack stack, boolean flag, int step) {
		int power_lvl = stack.getEnchantmentLevel(Enchantments.POWER_ARROWS);
		int punch_lvl = stack.getEnchantmentLevel(Enchantments.PUNCH_ARROWS);
		int flame_lvl = stack.getEnchantmentLevel(Enchantments.FLAMING_ARROWS);
		int piercing_lvl = stack.getEnchantmentLevel(Enchantments.PIERCING);
    	CactusThornEntity abstractarrowentity = new CactusThornEntity(level, player);
    	abstractarrowentity.shootFromRotation(player, player.getXRot(), player.getYRot() + (10.0F * step), 0.0F, 2.0F, 2.0F);                       
    	level.playSound(null, player.getX(), player.getY(), player.getZ(), FURSoundRegistry.RANDOM_THORN_SHOOT.get(), SoundSource.PLAYERS, 1.0F, 1.0F / (player.getRandom().nextFloat() * 0.4F + 1.2F));
    	
        if (power_lvl > 0) {
        	abstractarrowentity.setBaseDamage(abstractarrowentity.getBaseDamage() + (double)power_lvl * 0.1D + 0.1D);
        }
   
        if (punch_lvl > 0) {
        	abstractarrowentity.setKnockback(punch_lvl);
        }

        if (flame_lvl > 0) {
        	abstractarrowentity.setSecondsOnFire(100);
        }
        
        if (piercing_lvl > 0) {
        	abstractarrowentity.setPierceLevel((byte) piercing_lvl);
        }
        
        if (player.getRandom().nextFloat() < 0.25F) {
            stack.hurtAndBreak(1, player, (entity) -> {
                entity.broadcastBreakEvent(player.getUsedItemHand());
            });
        }
        
        if (flag) {
            abstractarrowentity.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        }
        
        level.addFreshEntity(abstractarrowentity);
	}
	
	private void shoot_war(Level level, Player player, ItemStack stack, int step) {
		this.shoot_fireball(level, player, stack, 2.5D, 0.0D, 0.1D, step, SoundEvents.BLAZE_SHOOT);
	}

	private void shoot_swarmer_launcher(Level level, Player player, ItemStack stack, int step) {
		this.shoot_fireball(level, player, stack, 2.0D, 0.15D, 0.5D, step, FURSoundRegistry.RANDOM_PIRANHA_SHOOT.get());
	}

	/**
	 * @param lift upward speed added on top of the aim
	 * @param drop how far below the eyes it leaves the weapon
	 */
	private void shoot_fireball(Level level, Player player, ItemStack stack, double speed, double lift, double drop, int step, SoundEvent sound) {
		if (!(this.shot.get().create(level) instanceof EnchantableFireBallEntity fireball)) {
			return;
		}

		Vec3 lookVec = player.getLookAngle();
		int power_lvl = stack.getEnchantmentLevel(Enchantments.POWER_ARROWS);
		int punch_lvl = stack.getEnchantmentLevel(Enchantments.PUNCH_ARROWS);
		int flame_lvl = stack.getEnchantmentLevel(Enchantments.FLAMING_ARROWS);

		fireball.setOwner(player);
		fireball.setDeltaMovement(fireball.getDeltaMovement().add(lookVec.scale(speed).yRot((float) Math.toRadians(10) * step)).add(0.0D, lift, 0.0D));
		fireball.moveTo(player.getX() + lookVec.x * 1.0D, player.getEyeY() - drop, player.getZ() + lookVec.z * 1.0D);
		level.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F / (player.getRandom().nextFloat() * 0.4F + 1.2F));

		if (power_lvl > 0) {
			fireball.setDamage(fireball.getDamage() * (1.0F + (power_lvl + 1) * 0.25F));
		}

		if (punch_lvl > 0) {
			fireball.setKnockbackStrength(punch_lvl);
		}

		if (flame_lvl > 0) {
			fireball.setFlame(true);
		}

		level.addFreshEntity(fireball);

		stack.hurtAndBreak(1, player, (entity) -> {
			entity.broadcastBreakEvent(player.getUsedItemHand());
		});
	}

	private void shoot_forsaken_staff(Level level, Player player, ItemStack stack) {
		int power_lvl = stack.getEnchantmentLevel(Enchantments.POWER_ARROWS);
		int punch_lvl = stack.getEnchantmentLevel(Enchantments.PUNCH_ARROWS);
		int flame_lvl = stack.getEnchantmentLevel(Enchantments.FLAMING_ARROWS);
		Vec3 lookVec = player.getLookAngle();

		DeathCoilEntity coil = new DeathCoilEntity(FUREntityRegistry.DEATHCOIL.get(), level);
		coil.moveTo(player.getX() + lookVec.x * 1.0D, player.getY() + (double) player.getBbHeight(), player.getZ() + lookVec.z * 1.0D);
		coil.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 0.75F, 1.0F);
		coil.setOwner(player);

		if (power_lvl > 0) {
			coil.setDamage(coil.getDamage() * (1.0F + (power_lvl + 1) * 0.25F));
		}

		if (punch_lvl > 0) {
			coil.setKnockbackStrength(punch_lvl);
		}

		if (flame_lvl > 0) {
			coil.setSecondsOnFire(100);
		}

		level.addFreshEntity(coil);
		stack.hurtAndBreak(1, player, (entity) -> {
			entity.broadcastBreakEvent(player.getUsedItemHand());
		});
		level.playSound(null, player.getX(), player.getY(), player.getZ(), FURSoundRegistry.SKELETONKING_SPELL_TOSS.get(), SoundSource.PLAYERS, 1.0F, 1.0F / (player.getRandom().nextFloat() * 0.4F + 1.2F));
	}

    /**
    * How long it takes to use or consume an item
    */
	@Override
    public int getUseDuration(ItemStack stack) {
		return 72000;
    }
	
    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }
   
	@Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable(this.getDescriptionId() +  ".desc").withStyle(ChatFormatting.YELLOW));
	}
}
