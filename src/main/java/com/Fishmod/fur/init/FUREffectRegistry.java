package com.Fishmod.fur.init;

import com.Fishmod.fur.mod_LavaCow;
import com.Fishmod.fur.config.FURConfig;
import com.Fishmod.fur.core.FURBrewingRecipe;
import com.Fishmod.fur.effect.EffectCharmingPheromone;
import com.Fishmod.fur.effect.EffectCorroded;
import com.Fishmod.fur.effect.EffectFear;
import com.Fishmod.fur.effect.EffectFlourished;
import com.Fishmod.fur.effect.EffectFragile;
import com.Fishmod.fur.effect.EffectImmolation;
import com.Fishmod.fur.effect.EffectInfested;
import com.Fishmod.fur.effect.EffectPossessed;
import com.Fishmod.fur.effect.EffectSoiled;
import com.Fishmod.fur.effect.EffectSoulSiphon;
import com.Fishmod.fur.effect.EffectSpiritForm;
import com.Fishmod.fur.effect.EffectSporerot;
import com.Fishmod.fur.effect.EffectThorned;
import com.Fishmod.fur.effect.EffectVenomous;
import com.Fishmod.fur.effect.EffectVoidDust;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class FUREffectRegistry {
    public static final DeferredRegister<MobEffect> EFFECT_DEF_REG = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, mod_LavaCow.MODID);
    public static final DeferredRegister<Potion> POTION_DEF_REG = DeferredRegister.create(ForgeRegistries.POTIONS, mod_LavaCow.MODID);
    
	public static final RegistryObject<MobEffect> CORRODED = EFFECT_DEF_REG.register("corroded", ()-> new EffectCorroded());
	public static final RegistryObject<MobEffect> SOILED = EFFECT_DEF_REG.register("soiled", ()-> new EffectSoiled());
	public static final RegistryObject<MobEffect> INFESTED = EFFECT_DEF_REG.register("infested", ()-> new EffectInfested().addAttributeModifier(Attributes.MOVEMENT_SPEED, "1E1F7C3A-52C4-4B0D-9C6E-6A0D5B7F2E41", (double)-0.1F, AttributeModifier.Operation.MULTIPLY_TOTAL));
	public static final RegistryObject<MobEffect> FRAGILE = EFFECT_DEF_REG.register("fragile", ()-> new EffectFragile());
	public static final RegistryObject<MobEffect> FEAR = EFFECT_DEF_REG.register("fear", ()-> new EffectFear().addAttributeModifier(Attributes.ATTACK_DAMAGE, "8B7D2F60-3A9E-4E57-8C15-2D94E0A6B713", -4.0D, AttributeModifier.Operation.ADDITION).addAttributeModifier(Attributes.MOVEMENT_SPEED, "C0F4A5D8-7E21-4C9B-A3D6-58B1F09E4C27", (double)-0.05F, AttributeModifier.Operation.MULTIPLY_TOTAL));
	public static final RegistryObject<MobEffect> THORNED = EFFECT_DEF_REG.register("thorned", ()-> new EffectThorned());
	public static final RegistryObject<MobEffect> IMMOLATION = EFFECT_DEF_REG.register("immolation", ()-> new EffectImmolation());
	public static final RegistryObject<MobEffect> CHARMING_PHEROMONE = EFFECT_DEF_REG.register("charming_pheromone", ()-> new EffectCharmingPheromone());
	public static final RegistryObject<MobEffect> FLOURISHED = EFFECT_DEF_REG.register("flourished", ()-> new EffectFlourished());
	public static final RegistryObject<MobEffect> VOID_DUST = EFFECT_DEF_REG.register("void_dust", ()-> new EffectVoidDust());
	public static final RegistryObject<MobEffect> VENOMOUS = EFFECT_DEF_REG.register("venomous", ()-> new EffectVenomous());
	public static final RegistryObject<MobEffect> POSSESSED = EFFECT_DEF_REG.register("possessed", ()-> new EffectPossessed().addAttributeModifier(Attributes.MOVEMENT_SPEED, "5A93E17B-0D46-4F82-B7C9-E3641D8A05FC", (double)0.2F, AttributeModifier.Operation.MULTIPLY_TOTAL).addAttributeModifier(Attributes.ATTACK_DAMAGE, "D26B08E4-91F3-4A7C-8E50-7BC5A2F13D96", 1.0D, AttributeModifier.Operation.ADDITION));
	public static final RegistryObject<MobEffect> SOUL_SIPHON = EFFECT_DEF_REG.register("soul_siphon", ()-> new EffectSoulSiphon());
	public static final RegistryObject<MobEffect> SPOREROT = EFFECT_DEF_REG.register("sporerot", ()-> new EffectSporerot().addAttributeModifier(Attributes.MOVEMENT_SPEED, "0CAA59A6-6C88-4488-9518-CAC342D2D71B", (double)-0.15F, AttributeModifier.Operation.MULTIPLY_TOTAL));
	public static final RegistryObject<MobEffect> SPIRIT_FORM = EFFECT_DEF_REG.register("spirit_form", ()-> new EffectSpiritForm());

	/**
	 * Builds a FEAR instance with the vanilla potion swirl hidden (ambient off, particles off, icon on).
	 * The in-world effect is drawn with a custom particle in {@code FURServerEvents#onELiving}, so the
	 * swirl is suppressed here — always create FEAR through this so no application site re-shows it.
	 */
	public static MobEffectInstance fear(int duration, int amplifier) {
		return new MobEffectInstance(FEAR.get(), duration, amplifier, false, false, true);
	}

	/** As {@link #fear} but for IMMOLATION — swirl hidden, custom flame particle drawn instead. */
	public static MobEffectInstance immolation(int duration, int amplifier) {
		return new MobEffectInstance(IMMOLATION.get(), duration, amplifier, false, false, true);
	}

	public static final RegistryObject<Potion> CORROSIVE_POTION = POTION_DEF_REG.register("corrosive", ()-> new Potion(new MobEffectInstance(CORRODED.get(), 900)));
	public static final RegistryObject<Potion> STRONG_CORROSIVE_POTION = POTION_DEF_REG.register("strong_corrosive", ()-> new Potion(new MobEffectInstance(CORRODED.get(), 900, 1)));
	public static final RegistryObject<Potion> LONG_CORROSIVE_POTION = POTION_DEF_REG.register("long_corrosive", ()-> new Potion(new MobEffectInstance(CORRODED.get(), 1800)));
	public static final RegistryObject<Potion> FOULODOR_POTION = POTION_DEF_REG.register("foulodor", ()-> new Potion(new MobEffectInstance(SOILED.get(), 900)));
	public static final RegistryObject<Potion> STRONG_FOULODOR_POTION = POTION_DEF_REG.register("strong_foulodor", ()-> new Potion(new MobEffectInstance(SOILED.get(), 900, 1)));
	public static final RegistryObject<Potion> LONG_FOULODOR_POTION = POTION_DEF_REG.register("long_foulodor", ()-> new Potion(new MobEffectInstance(SOILED.get(), 1800)));
	public static final RegistryObject<Potion> INFESTATION_POTION = POTION_DEF_REG.register("infestation", ()-> new Potion(new MobEffectInstance(INFESTED.get(), 1800)));
	public static final RegistryObject<Potion> STRONG_INFESTATION_POTION = POTION_DEF_REG.register("strong_infestation", ()-> new Potion(new MobEffectInstance(INFESTED.get(), 1800, 1)));
	public static final RegistryObject<Potion> LONG_INFESTATION_POTION = POTION_DEF_REG.register("long_infestation", ()-> new Potion(new MobEffectInstance(INFESTED.get(), 3600)));
	public static final RegistryObject<Potion> FRAGILE_POTION = POTION_DEF_REG.register("fragile", ()-> new Potion(new MobEffectInstance(FRAGILE.get(), 900)));
	public static final RegistryObject<Potion> STRONG_FRAGILE_POTION = POTION_DEF_REG.register("strong_fragile", ()-> new Potion(new MobEffectInstance(FRAGILE.get(), 900, 1)));
	public static final RegistryObject<Potion> LONG_FRAGILE_POTION = POTION_DEF_REG.register("long_fragile", ()-> new Potion(new MobEffectInstance(FRAGILE.get(), 1800)));
	public static final RegistryObject<Potion> THORN_POTION = POTION_DEF_REG.register("thorn", ()-> new Potion(new MobEffectInstance(THORNED.get(), 3600)));
	public static final RegistryObject<Potion> STRONG_THORN_POTION = POTION_DEF_REG.register("strong_thorn", ()-> new Potion(new MobEffectInstance(THORNED.get(), 1800, 1)));
	public static final RegistryObject<Potion> LONG_THORN_POTION = POTION_DEF_REG.register("long_thorn", ()-> new Potion(new MobEffectInstance(THORNED.get(), 9600)));
	public static final RegistryObject<Potion> IMMOLATION_POTION = POTION_DEF_REG.register("immolation", ()-> new Potion(immolation(3600, 0)));
	public static final RegistryObject<Potion> STRONG_IMMOLATION_POTION = POTION_DEF_REG.register("strong_immolation", ()-> new Potion(immolation(1800, 1)));
	public static final RegistryObject<Potion> LONG_IMMOLATION_POTION = POTION_DEF_REG.register("long_immolation", ()-> new Potion(immolation(9600, 0)));
	public static final RegistryObject<Potion> VOID_DUST_POTION = POTION_DEF_REG.register("void_dust", ()-> new Potion(new MobEffectInstance(VOID_DUST.get(), 900)));
	public static final RegistryObject<Potion> STRONG_VOID_DUST_POTION = POTION_DEF_REG.register("strong_void_dust", ()-> new Potion(new MobEffectInstance(VOID_DUST.get(), 450, 2)));
	public static final RegistryObject<Potion> LONG_VOID_DUST_POTION = POTION_DEF_REG.register("long_void_dust", ()-> new Potion(new MobEffectInstance(VOID_DUST.get(), 1800)));
	public static final RegistryObject<Potion> VENOMOUS_POTION = POTION_DEF_REG.register("venomous", ()-> new Potion(new MobEffectInstance(VENOMOUS.get(), 3600)));
	public static final RegistryObject<Potion> STRONG_VENOMOUS_POTION = POTION_DEF_REG.register("strong_venomous", ()-> new Potion(new MobEffectInstance(VENOMOUS.get(), 1800, 1)));
	public static final RegistryObject<Potion> LONG_VENOMOUS_POTION = POTION_DEF_REG.register("long_venomous", ()-> new Potion(new MobEffectInstance(VENOMOUS.get(), 9600)));
	public static final RegistryObject<Potion> SOUL_SIPHON_POTION = POTION_DEF_REG.register("soul_siphon", ()-> new Potion(new MobEffectInstance(SOUL_SIPHON.get(), 400)));
	public static final RegistryObject<Potion> STRONG_SOUL_SIPHON_POTION = POTION_DEF_REG.register("strong_soul_siphon", ()-> new Potion(new MobEffectInstance(SOUL_SIPHON.get(), 200, 1)));
	public static final RegistryObject<Potion> LONG_SOUL_SIPHON_POTION = POTION_DEF_REG.register("long_soul_siphon", ()-> new Potion(new MobEffectInstance(SOUL_SIPHON.get(), 800)));
	public static final RegistryObject<Potion> SPOREROT_POTION = POTION_DEF_REG.register("sporerot", ()-> new Potion(new MobEffectInstance(SPOREROT.get(), 900)));
	public static final RegistryObject<Potion> STRONG_SPOREROT_POTION = POTION_DEF_REG.register("strong_sporerot", ()-> new Potion(new MobEffectInstance(SPOREROT.get(), 900, 1)));
	public static final RegistryObject<Potion> LONG_SPOREROT_POTION = POTION_DEF_REG.register("long_sporerot", ()-> new Potion(new MobEffectInstance(SPOREROT.get(), 1800)));

    public static ItemStack createPotion(RegistryObject<Potion> potion){
        return  PotionUtils.setPotion(new ItemStack(Items.POTION), potion.get());
    }

    public static ItemStack createPotion(Potion potion){
        return  PotionUtils.setPotion(new ItemStack(Items.POTION), potion);
    }
    
    public static ItemStack createPotion(Item potionType, Potion potion){
        return  PotionUtils.setPotion(new ItemStack(potionType), potion);
    }
    
    /** Registers the brewing recipes; call from the main thread, since the registry behind it is not thread safe. */
    public static void onInitItems() {
        if (!FURConfig.Potion_Enable.get()) {
            return;
        }

        /* Brew into special potions */
        BrewingRecipeRegistry.addRecipe(new FURBrewingRecipe(Ingredient.of(createPotion(Items.POTION, Potions.AWKWARD)), Ingredient.of(new ItemStack(FURItemRegistry.FISSION_REAGENT.get())), new ItemStack(FURItemRegistry.POTION_OF_FISSION.get())));
        BrewingRecipeRegistry.addRecipe(Ingredient.of(new ItemStack(FURItemRegistry.POTION_OF_FISSION.get())), Ingredient.of(new ItemStack(FURItemRegistry.MOOTEN_REAGENT.get())), new ItemStack(FURItemRegistry.POTION_OF_MOOTEN_LAVA.get()));
        BrewingRecipeRegistry.addRecipe(new FURBrewingRecipe(Ingredient.of(createPotion(Items.POTION, Potions.AWKWARD)), Ingredient.of(new ItemStack(FURItemRegistry.PHEROMONE_GLAND.get())), new ItemStack(FURItemRegistry.CHARMING_CATALYST.get())));

        /* Brew into typical potions */
        brew(Items.POTION, Potions.AWKWARD, FURItemRegistry.PTERA_WING_RAW.get(), Potions.SLOW_FALLING);
        brewWithVariants(FURItemRegistry.ACIDIC_HEART.get(), CORROSIVE_POTION.get(), LONG_CORROSIVE_POTION.get(), STRONG_CORROSIVE_POTION.get());
        brewWithVariants(FURItemRegistry.FOUL_BRISTLE.get(), FOULODOR_POTION.get(), LONG_FOULODOR_POTION.get(), STRONG_FOULODOR_POTION.get());
        brew(Potions.AWKWARD, FURItemRegistry.POISON_SPORE.get(), Potions.LONG_POISON);
        brew(Potions.SLOWNESS, FURItemRegistry.VESPA_OVUM.get(), INFESTATION_POTION.get());
        brewVariants(INFESTATION_POTION.get(), LONG_INFESTATION_POTION.get(), STRONG_INFESTATION_POTION.get());
        brewWithVariants(FURItemRegistry.FUNERITE_SHARD.get(), FRAGILE_POTION.get(), LONG_FRAGILE_POTION.get(), STRONG_FRAGILE_POTION.get());
        brewWithVariants(FURItemRegistry.CACTUS_FRUIT.get(), THORN_POTION.get(), LONG_THORN_POTION.get(), STRONG_THORN_POTION.get());
        brew(Potions.FIRE_RESISTANCE, FURItemRegistry.IMP_HORN.get(), IMMOLATION_POTION.get());
        brewVariants(IMMOLATION_POTION.get(), LONG_IMMOLATION_POTION.get(), STRONG_IMMOLATION_POTION.get());
        brew(Potions.LONG_FIRE_RESISTANCE, FURItemRegistry.IMP_HORN.get(), LONG_IMMOLATION_POTION.get());
        brewWithVariants(FURItemRegistry.ENIGMOTH_DUST.get(), VOID_DUST_POTION.get(), LONG_VOID_DUST_POTION.get(), STRONG_VOID_DUST_POTION.get());
        brewWithVariants(FURItemRegistry.POISON_STINGER.get(), VENOMOUS_POTION.get(), LONG_VENOMOUS_POTION.get(), STRONG_VENOMOUS_POTION.get());
        brewWithVariants(FURItemRegistry.UNDYING_HEART.get(), SOUL_SIPHON_POTION.get(), LONG_SOUL_SIPHON_POTION.get(), STRONG_SOUL_SIPHON_POTION.get());
        brewWithVariants(FURBlockRegistry.GLOWSHROOM.get(), SPOREROT_POTION.get(), LONG_SPOREROT_POTION.get(), STRONG_SPOREROT_POTION.get());
    }

    /** Awkward Potion to {@code base}, plus its prolonged and strengthened versions. */
    private static void brewWithVariants(ItemLike ingredient, Potion base, Potion prolonged, Potion strong) {
        brew(Potions.AWKWARD, ingredient, base);
        brewVariants(base, prolonged, strong);
    }

    private static void brewVariants(Potion base, Potion prolonged, Potion strong) {
        brew(base, Items.REDSTONE, prolonged);
        brew(base, Items.GLOWSTONE_DUST, strong);
    }

    /** One recipe for each of the drinkable, lingering and splash bottles. */
    private static void brew(Potion from, ItemLike ingredient, Potion to) {
        brew(Items.POTION, from, ingredient, to);
        brew(Items.LINGERING_POTION, from, ingredient, to);
        brew(Items.SPLASH_POTION, from, ingredient, to);
    }

    private static void brew(Item bottle, Potion from, ItemLike ingredient, Potion to) {
        BrewingRecipeRegistry.addRecipe(new FURBrewingRecipe(Ingredient.of(createPotion(bottle, from)), Ingredient.of(ingredient), createPotion(bottle, to)));
    }
}
