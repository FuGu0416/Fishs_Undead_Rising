package com.Fishmod.mod_LavaCow.item;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import com.Fishmod.mod_LavaCow.config.FURConfig;
import com.Fishmod.mod_LavaCow.entities.LavaCowEntity;
import com.Fishmod.mod_LavaCow.entities.ParasiteEntity;
import com.Fishmod.mod_LavaCow.entities.flying.EnigmothEntity;
import com.Fishmod.mod_LavaCow.entities.VespaCocoonEntity;
import com.Fishmod.mod_LavaCow.init.FUREffectRegistry;
import com.Fishmod.mod_LavaCow.init.FUREntityRegistry;
import com.Fishmod.mod_LavaCow.init.FURItemRegistry;
import com.Fishmod.mod_LavaCow.init.FURSoundRegistry;
import com.Fishmod.mod_LavaCow.mod_LavaCow;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.UseAction;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.stats.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DrinkHelper;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;


public class FissionPotionItem extends FURItem {
	
	/** Save-data keys for worn or carried items (and leads) used by vanilla, this mod and common horse-likes. */
	private static final List<String> BELONGINGS = Arrays.asList("ArmorItem", "ArmorItems", "ChestedHorse", "DecorItem", "HandItems",
			"Inventory", "Items", "Leash", "Saddle", "Saddled", "SaddleItem");

	private SoundEvent using_sound = null;
	private BasicParticleType using_particle = ParticleTypes.SMOKE;
	
	public FissionPotionItem(Properties PropertiesIn, SoundEvent soundIn, BasicParticleType particleIn) {
    	super(PropertiesIn, 32, UseAction.DRINK, 1);
    	this.using_sound = soundIn;
		this.using_particle = particleIn;
    }
 
    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.getItem().equals(FURItemRegistry.POTION_OF_MOOTEN_LAVA);
     }
	   
    private static boolean isOwnOrVanilla(LivingEntity target) {
    	ResourceLocation id = target.getType().getRegistryName();
    	return id != null && (id.getNamespace().equals("minecraft") || id.getNamespace().equals(mod_LavaCow.MODID));
    }

    /** Whether using this potion on the target does anything. Decided the same way on both sides. */
    private boolean canUseOn(ItemStack stack, LivingEntity target) {
    	if (stack.getItem().equals(FURItemRegistry.FISSIONPOTION)) {
    		return target instanceof AgeableEntity && !target.isBaby() && (FURConfig.Fission_ModEntity.get() || isOwnOrVanilla(target));
    	}

    	if (stack.getItem().equals(FURItemRegistry.POTION_OF_MOOTEN_LAVA)) {
    		return target instanceof CowEntity && !(target instanceof LavaCowEntity) && !target.isBaby();
    	}

    	if (stack.getItem().equals(FURItemRegistry.CHARMING_CATALYST)) {
    		return (target instanceof ParasiteEntity && (((ParasiteEntity)target).getSkin() == 2 || ((ParasiteEntity)target).getSkin() == 3))
    				|| (target.getType().equals(FUREntityRegistry.ENIGMOTH) && target.isBaby());
    	}

    	return false;
    }

    /** Whether the target is a larva that another player has tamed. */
    private static boolean isSomeoneElsesLarva(LivingEntity target, PlayerEntity player) {
    	if (target instanceof ParasiteEntity) {
    		return ((ParasiteEntity)target).isTame() && !player.getUUID().equals(((ParasiteEntity)target).getOwnerUUID());
    	}

    	return target instanceof EnigmothEntity && ((EnigmothEntity)target).isTame() && !player.getUUID().equals(((EnigmothEntity)target).getOwnerUUID());
    }

    @Override
    public ActionResultType interactLivingEntity(ItemStack stack, PlayerEntity playerIn, LivingEntity target, Hand hand) {
    	if (!target.isAlive() || !this.canUseOn(stack, target)) {
    		return ActionResultType.PASS;
    	}

    	if (stack.getItem().equals(FURItemRegistry.CHARMING_CATALYST) && isSomeoneElsesLarva(target, playerIn)) {
    		return ActionResultType.CONSUME;
    	}

    	// Anything but a success here makes the client go on and drink the potion.
    	if (!(playerIn.level instanceof ServerWorld)) {
    		return ActionResultType.SUCCESS;
    	}

    	ServerWorld world = (ServerWorld)playerIn.level;
    	double dx = target.getX();
    	double dy = target.getY();
    	double dz = target.getZ();
    	boolean used;

    	if (stack.getItem().equals(FURItemRegistry.FISSIONPOTION)) {
    		used = this.split((AgeableEntity)target, playerIn, world);
    	} else if (stack.getItem().equals(FURItemRegistry.POTION_OF_MOOTEN_LAVA)) {
    		used = this.igniteCow(target, world);
    	} else {
    		used = this.weaveCocoon(target, playerIn, world);
    	}

    	if (!used) {
    		return ActionResultType.PASS;
    	}

    	this.spendOn(stack, playerIn);
    	world.playSound(null, playerIn.blockPosition(), this.using_sound, SoundCategory.PLAYERS, 1.0F, 1.0F);
    	Random random = playerIn.getRandom();
    	for (int i = 0; i < 5; ++i) {
    		double d0 = random.nextGaussian() * 0.02D;
    		double d1 = random.nextGaussian() * 0.02D;
    		double d2 = random.nextGaussian() * 0.02D;
    		world.sendParticles(this.using_particle, dx + (double)(random.nextFloat() * playerIn.getBbWidth() * 2.0F) - (double)playerIn.getBbWidth(), dy + 1.0D + (double)(random.nextFloat() * playerIn.getBbHeight()), dz + (double)(random.nextFloat() * playerIn.getBbWidth() * 2.0F) - (double)playerIn.getBbWidth(), 15, 0.0D, d0, d1, d2);
    	}

    	return ActionResultType.SUCCESS;
    }

    /** Potion of Fission: turns an adult into two young of itself. */
    private boolean split(AgeableEntity parent, PlayerEntity player, ServerWorld world) {
    	Entity created = parent.getType().create(world);
    	if (!(created instanceof AgeableEntity)) {
    		return false;
    	}

    	AgeableEntity twin = (AgeableEntity)created;
    	CompoundNBT data = new CompoundNBT();
    	parent.addAdditionalSaveData(data);
    	// The twin gets the looks and traits of the parent, not a second copy of what it wears and carries.
    	BELONGINGS.forEach(data::remove);
    	twin.readAdditionalSaveData(data);

    	twin.moveTo(parent.getX(), parent.getY() + 0.2F, parent.getZ(), parent.yRot, parent.xRot);
    	twin.setBaby(true);
    	parent.setBaby(true);

    	if (parent instanceof TameableEntity && ((TameableEntity)parent).isTame() && twin instanceof TameableEntity && !((TameableEntity)twin).isTame()) {
    		((TameableEntity)twin).tame(player);
    	}

    	world.addFreshEntity(twin);
    	twin.playAmbientSound();
    	return true;
    }

    /** Potion of Mooten Lava: sets a cow on fire, or splits a fireproof one into two young Mootens. */
    private boolean igniteCow(LivingEntity cow, ServerWorld world) {
    	if (!cow.hasEffect(Effects.FIRE_RESISTANCE)) {
    		cow.setSecondsOnFire(12);
    		return true;
    	}

    	for (int i = 0; i < 2; i++) {
    		AgeableEntity calf = FUREntityRegistry.LAVACOW.create(world);
    		if (calf == null) {
    			return false;
    		}

    		calf.setBaby(true);
    		calf.moveTo(cow.getX(), cow.getY() + 0.2F, cow.getZ(), cow.yRot, cow.xRot);
    		world.addFreshEntity(calf);
    	}

    	cow.remove();
    	return true;
    }

    /** Charming Catalyst: makes a grown Parasite or an Enigmoth larva pupate for the player. */
    private boolean weaveCocoon(LivingEntity larva, PlayerEntity player, ServerWorld world) {
    	boolean beelzebub = larva instanceof ParasiteEntity && ((ParasiteEntity)larva).getSkin() == 3;
    	VespaCocoonEntity pupa = beelzebub ? FUREntityRegistry.BEELZEBUBPUPA.create(world) : FUREntityRegistry.VESPACOCOON.create(world);
    	if (pupa == null) {
    		return false;
    	}

    	if (!beelzebub) {
    		pupa.setSkin(larva instanceof ParasiteEntity ? 0 : 1);
    	}

    	larva.playSound(FURSoundRegistry.PARASITE_WEAVE, 1.0F, 1.0F);
    	pupa.moveTo(larva.getX(), larva.getY(), larva.getZ(), larva.yRot, larva.xRot);
    	pupa.setCustomName(larva.getCustomName());
    	pupa.tame(player);
    	if (larva instanceof EnigmothEntity) {
    		pupa.setEnigmothTraits(((EnigmothEntity)larva).writeTraits());
    	}

    	world.addFreshEntity(pupa);
    	larva.remove();
    	return true;
    }

    /** Hands out the bottle before the potion is gone: the game clears the hand slot of a used-up stack afterwards. */
    private void spendOn(ItemStack stack, PlayerEntity player) {
    	if (player instanceof ServerPlayerEntity) {
    		CriteriaTriggers.CONSUME_ITEM.trigger((ServerPlayerEntity)player, stack);
    	}

    	player.awardStat(Stats.ITEM_USED.get(this));
    	if (!player.abilities.instabuild) {
    		ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
    		if (!player.inventory.add(bottle)) {
    			player.drop(bottle, false);
    		}

    		stack.shrink(1);
    	}
    }
    
    public UseAction getUseAnimation(ItemStack p_77661_1_) {
        return UseAction.DRINK;
	}
    
    public ActionResult<ItemStack> use(World p_77659_1_, PlayerEntity p_77659_2_, Hand p_77659_3_) {
        return DrinkHelper.useDrink(p_77659_1_, p_77659_2_, p_77659_3_);
	}
    
    private ItemStack returnItem(ItemStack stack, World worldIn, LivingEntity entityLiving) {
        PlayerEntity playerentity = entityLiving instanceof PlayerEntity ? (PlayerEntity)entityLiving : null;
        if (playerentity instanceof ServerPlayerEntity) {
           CriteriaTriggers.CONSUME_ITEM.trigger((ServerPlayerEntity)playerentity, stack);
        }
        
        if (playerentity != null) {
        	playerentity.awardStat(Stats.ITEM_USED.get(this));
            if (!playerentity.abilities.instabuild) {
               stack.shrink(1);
               if (stack.isEmpty()) {
                   return new ItemStack(Items.GLASS_BOTTLE);
               }
               
               playerentity.inventory.add(new ItemStack(Items.GLASS_BOTTLE));
            }
        }
       
    	return stack;
    }
    
    /**
     * Called when the player finishes using this Item (E.g. finishes eating.). Not called when the player stops using
     * the Item before the action is complete.
     */
    @Override  
    public ItemStack finishUsingItem(ItemStack stack, World worldIn, LivingEntity entityLiving) {
        if (!worldIn.isClientSide) {
        	if (stack.getItem().equals(FURItemRegistry.FISSIONPOTION)) {	 
        		entityLiving.addEffect(new EffectInstance(Effects.REGENERATION, 225, 2));
        	} else if (stack.getItem().equals(FURItemRegistry.POTION_OF_MOOTEN_LAVA)) {
        		entityLiving.setSecondsOnFire(12);
        	} else if (stack.getItem().equals(FURItemRegistry.CHARMING_CATALYST)) {      
        		entityLiving.addEffect(new EffectInstance(FUREffectRegistry.CHARMING_PHEROMONE, 30 * 20, 0));
        	}
        }

        return this.returnItem(stack, worldIn, entityLiving); 
    }

}
