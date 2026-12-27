package com.Fishmod.fur.item;

import java.util.Set;

import com.Fishmod.fur.mod_LavaCow;
import com.Fishmod.fur.config.FURConfig;
import com.Fishmod.fur.entities.LavaCowEntity;
import com.Fishmod.fur.entities.ParasiteEntity;
import com.Fishmod.fur.entities.flying.EnigmothEntity;
import com.Fishmod.fur.entities.tameable.CocoonEntity;
import com.Fishmod.fur.init.FUREffectRegistry;
import com.Fishmod.fur.init.FUREntityRegistry;
import com.Fishmod.fur.init.FURItemRegistry;
import com.Fishmod.fur.init.FURSoundRegistry;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

public class FURPotionItem extends FURItem {
	
	/** Save-data keys for worn or carried items (and leads) used by vanilla, this mod and common horse-likes. */
	private static final Set<String> BELONGINGS = Set.of("ArmorItem", "ArmorItems", "ChestedHorse", "DecorItem", "HandItems",
			"Inventory", "Items", "Leash", "Saddle", "Saddled", "SaddleItem");

	private SoundEvent using_sound = null;
	private SimpleParticleType using_particle = ParticleTypes.SMOKE;
	
	public FURPotionItem(Properties properties, SoundEvent sound, SimpleParticleType particle) {
    	super(properties, 32, UseAnim.DRINK, 1);
    	this.using_sound = sound;
		this.using_particle = particle;
    }
 
    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.getItem().equals(FURItemRegistry.POTION_OF_MOOTEN_LAVA.get());
	}
	   
    private static boolean isOwnOrVanilla(LivingEntity target) {
    	ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(target.getType());
    	return id != null && (id.getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE) || id.getNamespace().equals(mod_LavaCow.MODID));
    }

    /** Whether using this potion on the target does anything. Decided the same way on both sides. */
    private boolean canUseOn(ItemStack stack, LivingEntity target) {
    	if (stack.is(FURItemRegistry.POTION_OF_FISSION.get())) {
    		return target instanceof AgeableMob && !target.isBaby() && (FURConfig.Fission_ModEntity.get() || isOwnOrVanilla(target));
    	}

    	if (stack.is(FURItemRegistry.POTION_OF_MOOTEN_LAVA.get())) {
    		return target instanceof Cow && !(target instanceof LavaCowEntity) && !target.isBaby();
    	}

    	if (stack.is(FURItemRegistry.CHARMING_CATALYST.get())) {
    		return (target instanceof ParasiteEntity parasite && (parasite.getSkin() == 2 || parasite.getSkin() == 3))
    				|| (target.getType().equals(FUREntityRegistry.ENIGMOTH.get()) && target.isBaby());
    	}

    	return false;
    }

    /** Whether the target is a larva that another player has tamed. */
    private static boolean isSomeoneElsesLarva(LivingEntity target, Player player) {
    	if (target instanceof ParasiteEntity parasite) {
    		return parasite.isTame() && !player.getUUID().equals(parasite.getOwnerUUID());
    	}

    	return target instanceof EnigmothEntity enigmoth && enigmoth.isTame() && !player.getUUID().equals(enigmoth.getOwnerUUID());
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
    	if (!target.isAlive() || !this.canUseOn(stack, target)) {
    		return InteractionResult.PASS;
    	}

    	if (stack.is(FURItemRegistry.CHARMING_CATALYST.get()) && isSomeoneElsesLarva(target, player)) {
    		return InteractionResult.CONSUME;
    	}

    	// Anything but a success here makes the client go on and drink the potion.
    	if (!(player.level() instanceof ServerLevel server)) {
    		return InteractionResult.SUCCESS;
    	}

    	double dx = target.getX();
    	double dy = target.getY();
    	double dz = target.getZ();
    	boolean used;

    	if (stack.is(FURItemRegistry.POTION_OF_FISSION.get())) {
    		used = this.split((AgeableMob)target, player, server);
    	} else if (stack.is(FURItemRegistry.POTION_OF_MOOTEN_LAVA.get())) {
    		used = this.igniteCow(target, server);
    	} else {
    		used = this.weaveCocoon(target, player, server);
    	}

    	if (!used) {
    		return InteractionResult.PASS;
    	}

    	this.spendOn(stack, player);
    	server.playSound(null, player.blockPosition(), this.using_sound, SoundSource.PLAYERS, 1.0F, 1.0F);
    	RandomSource random = player.getRandom();
    	for (int i = 0; i < 5; ++i) {
    		double d0 = random.nextGaussian() * 0.02D;
    		double d1 = random.nextGaussian() * 0.02D;
    		double d2 = random.nextGaussian() * 0.02D;
    		server.sendParticles(this.using_particle, dx + (double)(random.nextFloat() * player.getBbWidth() * 2.0F) - (double)player.getBbWidth(), dy + 1.0D + (double)(random.nextFloat() * player.getBbHeight()), dz + (double)(random.nextFloat() * player.getBbWidth() * 2.0F) - (double)player.getBbWidth(), 15, 0.0D, d0, d1, d2);
    	}

    	return InteractionResult.SUCCESS;
    }

    /** Potion of Fission: turns an adult into two young of itself. */
    private boolean split(AgeableMob parent, Player player, ServerLevel level) {
    	if (!(parent.getType().create(level) instanceof AgeableMob twin)) {
    		return false;
    	}

    	CompoundTag data = new CompoundTag();
    	parent.addAdditionalSaveData(data);
    	// The twin gets the looks and traits of the parent, not a second copy of what it wears and carries.
    	BELONGINGS.forEach(data::remove);
    	twin.readAdditionalSaveData(data);

    	twin.moveTo(parent.getX(), parent.getY() + 0.2F, parent.getZ(), parent.getYRot(), parent.getXRot());
    	twin.setBaby(true);
    	parent.setBaby(true);

    	if (parent instanceof TamableAnimal tamed && tamed.isTame() && twin instanceof TamableAnimal tamable && !tamable.isTame()) {
    		tamable.tame(player);
    	}

    	level.addFreshEntity(twin);
    	twin.playAmbientSound();
    	return true;
    }

    /** Potion of Mooten Lava: sets a cow on fire, or splits a fireproof one into two young Mootens. */
    private boolean igniteCow(LivingEntity cow, ServerLevel level) {
    	if (!cow.hasEffect(MobEffects.FIRE_RESISTANCE)) {
    		cow.setSecondsOnFire(12);
    		return true;
    	}

    	for (int i = 0; i < 2; i++) {
    		LavaCowEntity calf = FUREntityRegistry.LAVACOW.get().create(level);
    		if (calf == null) {
    			return false;
    		}

    		calf.setBaby(true);
    		calf.moveTo(cow.getX(), cow.getY() + 0.2F, cow.getZ(), cow.getYRot(), cow.getXRot());
    		level.addFreshEntity(calf);
    	}

    	cow.discard();
    	return true;
    }

    /** Charming Catalyst: makes a grown Parasite or an Enigmoth larva pupate for the player. */
    private boolean weaveCocoon(LivingEntity larva, Player player, ServerLevel level) {
    	boolean beelzebub = larva instanceof ParasiteEntity parasite && parasite.getSkin() == 3;
    	CocoonEntity pupa = beelzebub ? FUREntityRegistry.BEELZEBUBPUPA.get().create(level) : FUREntityRegistry.COCOON.get().create(level);
    	if (pupa == null) {
    		return false;
    	}

    	if (!beelzebub) {
    		pupa.setSkin(larva instanceof ParasiteEntity ? 0 : 1);
    	}

    	larva.playSound(FURSoundRegistry.PARASITE_WEAVE.get(), 1.0F, 1.0F);
    	pupa.moveTo(larva.getX(), larva.getY(), larva.getZ(), larva.getYRot(), larva.getXRot());
    	pupa.setCustomName(larva.getCustomName());
    	pupa.tame(player);
    	if (larva instanceof EnigmothEntity enigmoth) {
    		pupa.setEnigmothTraits(enigmoth.writeTraits());
    	}

    	level.addFreshEntity(pupa);
    	larva.discard();
    	return true;
    }

    /** Hands out the bottle before the potion is gone: the game clears the hand slot of a used-up stack afterwards. */
    private void spendOn(ItemStack stack, Player player) {
    	if (player instanceof ServerPlayer serverPlayer) {
    		CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayer, stack);
    	}

    	player.awardStat(Stats.ITEM_USED.get(this));
    	if (!player.getAbilities().instabuild) {
    		ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
    		if (!player.getInventory().add(bottle)) {
    			player.drop(bottle, false);
    		}

    		stack.shrink(1);
    	}
    }

    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
	}
    
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
	}
    
    private ItemStack returnItem(ItemStack stack, Level worldIn, LivingEntity entityLiving) {
        Player Player = entityLiving instanceof Player ? (Player)entityLiving : null;
        if (Player instanceof ServerPlayer) {
           CriteriaTriggers.CONSUME_ITEM.trigger((ServerPlayer)Player, stack);
        }
        
        if (Player != null) {
        	Player.awardStat(Stats.ITEM_USED.get(this));
            if (!Player.getAbilities().instabuild) {
               stack.shrink(1);
               if (stack.isEmpty()) {
                   return new ItemStack(Items.GLASS_BOTTLE);
               }
               
               Player.getInventory().add(new ItemStack(Items.GLASS_BOTTLE));
            }
        }
       
    	return stack;
    }
    
    /**
     * Called when the player finishes using this Item (E.g. finishes eating.). Not called when the player stops using
     * the Item before the action is complete.
     */
    @Override  
    public ItemStack finishUsingItem(ItemStack stack, Level worldIn, LivingEntity entityLiving) {
        if (!worldIn.isClientSide) {
        	if (stack.getItem().equals(FURItemRegistry.POTION_OF_FISSION.get())) {	 
        		entityLiving.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 225, 2));
        	} else if (stack.getItem().equals(FURItemRegistry.POTION_OF_MOOTEN_LAVA.get())) {
        		entityLiving.setSecondsOnFire(12);
        	} else if (stack.getItem().equals(FURItemRegistry.CHARMING_CATALYST.get())) {
        		entityLiving.addEffect(new MobEffectInstance(FUREffectRegistry.CHARMING_PHEROMONE.get(), 30 * 20, 0));
        	}
        }

        return this.returnItem(stack, worldIn, entityLiving); 
    }

}
