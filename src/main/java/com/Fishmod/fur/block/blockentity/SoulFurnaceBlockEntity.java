package com.Fishmod.fur.block.blockentity;

import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import com.Fishmod.fur.block.SoulFurnaceBlock;
import com.Fishmod.fur.block.blockentity.container.SoulFurnaceMenu;
import com.Fishmod.fur.block.blockentity.container.SoulFurnaceRecipe;
import com.Fishmod.fur.init.FURBlockEntityRegistry;
import com.Fishmod.fur.init.FURRecipeTypeRegistry;
import com.google.common.collect.Lists;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import static java.util.Map.entry;

public class SoulFurnaceBlockEntity extends BlockEntity implements MenuProvider, WorldlyContainer {
	private static final int DEFAULT_COOK_TIME = 200;
    public static final int CONTAINER_SLOT = 6;
    public static final int RESULT_SLOT = 7;
    
	public static final Map<Item, Item> INGREDIENT_REMAINDER_OVERRIDES = Map.ofEntries(
			entry(Items.POWDER_SNOW_BUCKET, Items.BUCKET),
			entry(Items.AXOLOTL_BUCKET, Items.BUCKET),
			entry(Items.COD_BUCKET, Items.BUCKET),
			entry(Items.PUFFERFISH_BUCKET, Items.BUCKET),
			entry(Items.SALMON_BUCKET, Items.BUCKET),
			entry(Items.TROPICAL_FISH_BUCKET, Items.BUCKET),
			entry(Items.SUSPICIOUS_STEW, Items.BOWL),
			entry(Items.MUSHROOM_STEW, Items.BOWL),
			entry(Items.RABBIT_STEW, Items.BOWL),
			entry(Items.BEETROOT_SOUP, Items.BOWL),
			entry(Items.POTION, Items.GLASS_BOTTLE),
			entry(Items.SPLASH_POTION, Items.GLASS_BOTTLE),
			entry(Items.LINGERING_POTION, Items.GLASS_BOTTLE),
			entry(Items.EXPERIENCE_BOTTLE, Items.GLASS_BOTTLE)
	);
	
    private NonNullList<ItemStack> items = NonNullList.withSize(8, ItemStack.EMPTY);
    private int progress;
    private int maxProgress = DEFAULT_COOK_TIME;
    protected final ContainerData cookingPotData;
    private static final int[] INPUT_SLOTS = {0,1,2,3,4,5};
    private static final int[] CONTAINER_SLOTS = {6};
    /** The inputs are only here for the empty buckets, bowls and bottles, see {@link #canTakeItemThroughFace}. */
    private static final int[] OUTPUT_SLOTS = {7,0,1,2,3,4,5};
    private final Object2IntOpenHashMap<ResourceLocation> recipesUsed = new Object2IntOpenHashMap<>();
    private final RecipeManager.CachedCheck<Container, SoulFurnaceRecipe> recipeCheck = RecipeManager.createCheck(FURRecipeTypeRegistry.SOUL_FURNACE.get());
    
    public SoulFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(FURBlockEntityRegistry.SOUL_FURNACE.get(), pos, state);
        this.cookingPotData = this.dataAccess();
    }
    
    public static void tick(Level level, BlockPos pos, BlockState state, SoulFurnaceBlockEntity be) {
        SoulFurnaceRecipe recipe = be.getCookableRecipe();

        if (recipe == null) {
        	be.progress = 0;
        } else {
        	be.maxProgress = Math.max(1, recipe.getTime());

        	if (++be.progress >= be.maxProgress) {
        		be.craft(recipe);
        		recipe = be.getCookableRecipe();
        	}
        }

        boolean cooking = recipe != null;
        if (state.getValue(SoulFurnaceBlock.LIT) != cooking) {
        	level.setBlockAndUpdate(pos, state.setValue(SoulFurnaceBlock.LIT, cooking));
        }
    }

    /** The recipe the current contents can cook right now, or null. */
    @Nullable
    private SoulFurnaceRecipe getCookableRecipe() {
    	if (this.hasNoIngredients()) {
    		return null;
    	}

        SoulFurnaceRecipe recipe = this.recipeCheck.getRecipeFor(this, this.level).orElse(null);

        if (recipe == null) return null;
        // A recipe without a container leaves that slot alone, whatever is in it.
        if (!recipe.getContainer().isEmpty() && !recipe.getContainer().test(this.items.get(CONTAINER_SLOT))) return null;

        ItemStack result = recipe.getResultItem(this.level.registryAccess());
        ItemStack output = this.items.get(RESULT_SLOT);

        if (!output.isEmpty()
        		&& (!ItemStack.isSameItemSameTags(output, result) || output.getCount() + result.getCount() > output.getMaxStackSize())) {
        	return null;
        }

        return recipe;
    }

    private boolean hasNoIngredients() {
    	for (int slot : INPUT_SLOTS) {
    		if (!this.items.get(slot).isEmpty()) {
    			return false;
    		}
    	}

    	return true;
    }

    private void craft(SoulFurnaceRecipe recipe) {
        ItemStack result = recipe.getResultItem(this.level.registryAccess()).copy();

        if (this.items.get(RESULT_SLOT).isEmpty()) {
        	this.items.set(RESULT_SLOT, result);
        } else {
        	this.items.get(RESULT_SLOT).grow(result.getCount());
        }
        
        if (!recipe.getContainer().isEmpty()) {
        	this.items.get(CONTAINER_SLOT).shrink(1);
        }

        this.recipesUsed.addTo(recipe.getId(), 1);

        this.progress = 0;
        
		for (int i = 0; i < CONTAINER_SLOT; ++i) {
			ItemStack slotStack = this.items.get(i);
			if (slotStack.isEmpty()) continue;

			ItemStack remainder = getRemainder(slotStack);
			slotStack.shrink(1);

			if (remainder.isEmpty()) continue;

			// Left in the slot like in a crafting grid. With more of the ingredient still in there it has to be dropped.
			if (slotStack.isEmpty()) {
				this.items.set(i, remainder);
			} else {
				this.dropInFront(remainder);
			}
		}
		
        setChanged();
    }
    
	private static ItemStack getRemainder(ItemStack ingredient) {
		if (ingredient.hasCraftingRemainingItem()) {
			return ingredient.getCraftingRemainingItem();
		}

		Item override = INGREDIENT_REMAINDER_OVERRIDES.get(ingredient.getItem());
		return override == null ? ItemStack.EMPTY : new ItemStack(override);
	}

	/** Spawned outside the furnace: an item that starts inside a solid block gets squeezed out in a random direction. */
	private void dropInFront(ItemStack stack) {
		Direction direction = this.getBlockState().getValue(SoulFurnaceBlock.FACING);
		BlockPos front = this.worldPosition.relative(direction);
		if (this.level.getBlockState(front).isCollisionShapeFullBlock(this.level, front)) {
			direction = Direction.UP;
		}

		double x = this.worldPosition.getX() + 0.5D + direction.getStepX() * 0.7D;
		double y = this.worldPosition.getY() + (direction == Direction.UP ? 1.1D : 0.4D);
		double z = this.worldPosition.getZ() + 0.5D + direction.getStepZ() * 0.7D;
		this.level.addFreshEntity(new ItemEntity(this.level, x, y, z, stack, direction.getStepX() * 0.08D, 0.1D, direction.getStepZ() * 0.08D));
	}

    @Override
    public void load(CompoundTag compound) {
        super.load(compound);
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(compound, this.items);
        this.progress = compound.getInt("Progress");
        this.maxProgress = compound.contains("MaxProgress") ? compound.getInt("MaxProgress") : DEFAULT_COOK_TIME;
        CompoundTag compoundtag = compound.getCompound("RecipesUsed");

        for(String s : compoundtag.getAllKeys()) {
           this.recipesUsed.put(new ResourceLocation(s), compoundtag.getInt(s));
        }
    }

    @Override
    public void saveAdditional(CompoundTag compound) {
        super.saveAdditional(compound);
        compound.putInt("Progress", this.progress);
        compound.putInt("MaxProgress", this.maxProgress);
        ContainerHelper.saveAllItems(compound, this.items);
        CompoundTag compoundtag = new CompoundTag();
        this.recipesUsed.forEach((recipeId, count) -> {
           compoundtag.putInt(recipeId.toString(), count);
        });
        compound.put("RecipesUsed", compoundtag);
    }

	@Override
	public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
	    return new SoulFurnaceMenu(id, inv, this, this.cookingPotData);
	}
	
	public ItemStack getContainer() {
		return this.items.get(CONTAINER_SLOT);
	}

	@Override
	public int getContainerSize() {
		return this.items.size();
	}

	@Override
	public boolean isEmpty() {
		for(ItemStack itemstack : this.items) {
			if (!itemstack.isEmpty()) {
				return false;
			}
		}

		return true;
	}

	@Override
	public ItemStack getItem(int i) {
		return this.items.get(i);
	}

	@Override
	public ItemStack removeItem(int i, int j) {
		ItemStack removed = ContainerHelper.removeItem(this.items, i, j);
		if (!removed.isEmpty()) {
			this.setChanged();
		}

		return removed;
	}

	@Override
	public ItemStack removeItemNoUpdate(int i) {
		return ContainerHelper.takeItem(this.items, i);
	}

	@Override
	public void setItem(int i, ItemStack stack) {
	      ItemStack itemstack = this.items.get(i);
	      boolean flag = !stack.isEmpty() && ItemStack.isSameItemSameTags(itemstack, stack);
	      this.items.set(i, stack);
	      if (stack.getCount() > this.getMaxStackSize()) {
	    	  stack.setCount(this.getMaxStackSize());
	      }

	      if (i < CONTAINER_SLOT && !flag) {
	         this.progress = 0;
	      }

	      this.setChanged();
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return slot != RESULT_SLOT;
	}

	@Override
	public boolean stillValid(Player player) {
		return Container.stillValidBlockEntity(this, player);
	}

	@Override
	public void clearContent() {
		this.items.clear();
		this.setChanged();
	}
	
	public void awardUsedRecipesAndPopExperience(ServerPlayer player) {
		List<Recipe<?>> list = this.getRecipesToAwardAndPopExperience(player.serverLevel(), player.position());
		player.awardRecipes(list);

		for(Recipe<?> recipe : list) {
			player.triggerRecipeCrafted(recipe, this.items);
		}

		this.recipesUsed.clear();
	}

	public List<Recipe<?>> getRecipesToAwardAndPopExperience(ServerLevel level, Vec3 vec3) {
		List<Recipe<?>> list = Lists.newArrayList();

		for(Object2IntMap.Entry<ResourceLocation> entry : this.recipesUsed.object2IntEntrySet()) {
			level.getRecipeManager().byKey(entry.getKey()).ifPresent((recipe) -> {
				if (recipe instanceof SoulFurnaceRecipe cooked) {
					list.add(recipe);
					createExperience(level, vec3, entry.getIntValue(), cooked.getExperience());
				}
			});
		}

		return list;
	}

	private static void createExperience(ServerLevel level, Vec3 vec3, int count, float experience) {
		int i = Mth.floor((float)count * experience);
		float f = Mth.frac((float)count * experience);
		if (f != 0.0F && Math.random() < (double)f) {
			++i;
		}

		ExperienceOrb.award(level, vec3, i);
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
	    return (side == Direction.DOWN) ? OUTPUT_SLOTS : ((side == Direction.UP) ? INPUT_SLOTS : CONTAINER_SLOTS);
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
	    return slot < RESULT_SLOT;
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
	    return slot == RESULT_SLOT || (slot < CONTAINER_SLOT && (stack.is(Items.BUCKET) || stack.is(Items.BOWL) || stack.is(Items.GLASS_BOTTLE)));
	}
	
    public NonNullList<ItemStack> getDroppableInventory() {
        return this.items;
    }
	
	@Override
	public Component getDisplayName() {
		return Component.translatable("block.fur.soul_furnace");
	}
	
	protected final ContainerData dataAccess() {
		return new ContainerData() {
			public int get(int index) {
				return switch (index) {
					case 0 -> SoulFurnaceBlockEntity.this.progress;
					case 1 -> SoulFurnaceBlockEntity.this.maxProgress;
					default -> 0;
				};
			}
	
			public void set(int index, int value) {
				switch (index) {
					case 0 -> SoulFurnaceBlockEntity.this.progress = value;
					case 1 -> SoulFurnaceBlockEntity.this.maxProgress = value;
				}
			}
	
			public int getCount() {
				return 2;
			}
		};
	}
}
