package com.Fishmod.mod_LavaCow.item;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.block.BlockState;
import net.minecraft.block.BushBlock;
import net.minecraft.block.CropsBlock;
import net.minecraft.block.NetherWartBlock;
import net.minecraft.block.TallFlowerBlock;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.HoeItem;
import net.minecraft.item.IItemTier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUseContext;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class WetaHoeItem extends HoeItem {
	private Item repair_material;
	
	public WetaHoeItem(Properties p_i48487_1_, String registryName, IItemTier materialIn, int damageIn, float attackspeedIn, Item repair) {
		super(materialIn, damageIn, attackspeedIn, p_i48487_1_);
		this.repair_material = repair;
		this.setRegistryName(registryName);
	}

	/**
	* Called when this item is used when targeting a Block
	*/
	@Override
	public ActionResultType useOn(ItemUseContext p_195939_1_) {
		World worldIn = p_195939_1_.getLevel();
		BlockPos pos = p_195939_1_.getClickedPos();

		if (!isHarvestable(worldIn.getBlockState(pos))) {
			return super.useOn(p_195939_1_);
		}

		boolean harvested = false;
		for (BlockPos target : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
			BlockState state = worldIn.getBlockState(target);
			if (!isRipe(state)) {
				continue;
			}

			harvested = true;
			if (!worldIn.isClientSide()) {
				worldIn.destroyBlock(target, true, p_195939_1_.getPlayer());
				if (!isWildGrass(state)) {
					worldIn.setBlock(target, state.getBlock().defaultBlockState(), 3);
				}
			}
		}

		if (!harvested) {
			return super.useOn(p_195939_1_);
		}

		if (p_195939_1_.getPlayer() != null) {
			p_195939_1_.getItemInHand().hurtAndBreak(1, p_195939_1_.getPlayer(), (p_220045_0_) -> p_220045_0_.broadcastBreakEvent(p_195939_1_.getHand()));
		}

		return ActionResultType.sidedSuccess(worldIn.isClientSide());
	}
    
	private static boolean isHarvestable(BlockState state) {
		return state.getBlock() instanceof CropsBlock || state.getBlock() instanceof NetherWartBlock || isWildGrass(state);
	}

	private static boolean isRipe(BlockState state) {
		if (state.getBlock() instanceof CropsBlock) {
			return ((CropsBlock) state.getBlock()).isMaxAge(state);
		}

		if (state.getBlock() instanceof NetherWartBlock) {
			return state.getValue(NetherWartBlock.AGE) >= 3;
		}

		return isWildGrass(state);
	}

	/** Grass, ferns and the like. Flowers, saplings, mushrooms, stems and bushes are plants too, but not ones to mow. */
	private static boolean isWildGrass(BlockState state) {
		return state.getBlock() instanceof BushBlock && state.getMaterial().isReplaceable() && !(state.getBlock() instanceof TallFlowerBlock);
	}

	@Override
	public boolean isValidRepairItem(ItemStack par1ItemStack, ItemStack par2ItemStack) {
		return par2ItemStack.getItem().equals(this.repair_material);
	}
	
	@Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable World worldIn, List<ITextComponent> tooltip, ITooltipFlag flagIn) {
    	tooltip.add(new TranslationTextComponent("tooltip." + this.getRegistryName()).withStyle(TextFormatting.YELLOW));
	}	      
}
