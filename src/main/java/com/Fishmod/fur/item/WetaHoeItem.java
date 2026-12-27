package com.Fishmod.fur.item;

import java.util.List;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class WetaHoeItem extends HoeItem {
	private Supplier<Item> repair_material;

	public WetaHoeItem(Properties properties, Tier material, int damage, float attackspeed, Supplier<Item> repair) {
		super(material, damage, attackspeed, properties);
		this.repair_material = repair;
	}

	/**
	* Called when this item is used when targeting a Block
	*/
	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Level level = ctx.getLevel();
		BlockPos pos = ctx.getClickedPos();

		if (!isHarvestable(level.getBlockState(pos))) {
			return super.useOn(ctx);
		}

		boolean harvested = false;
		for (BlockPos target : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
			BlockState state = level.getBlockState(target);
			if (!isRipe(state)) {
				continue;
			}

			harvested = true;
			if (!level.isClientSide()) {
				level.destroyBlock(target, true, ctx.getPlayer());
				if (!isWildGrass(state)) {
					level.setBlock(target, state.getBlock().defaultBlockState(), 3);
				}
			}
		}

		if (!harvested) {
			return super.useOn(ctx);
		}

		if (ctx.getPlayer() != null) {
			ctx.getItemInHand().hurtAndBreak(1, ctx.getPlayer(), (entity) -> entity.broadcastBreakEvent(ctx.getHand()));
		}

		return InteractionResult.sidedSuccess(level.isClientSide());
	}
    
	private static boolean isHarvestable(BlockState state) {
		return state.getBlock() instanceof CropBlock || state.getBlock() instanceof NetherWartBlock || isWildGrass(state);
	}

	private static boolean isRipe(BlockState state) {
		if (state.getBlock() instanceof CropBlock crop) {
			return crop.isMaxAge(state);
		}

		if (state.getBlock() instanceof NetherWartBlock) {
			return state.getValue(NetherWartBlock.AGE) >= NetherWartBlock.MAX_AGE;
		}

		return isWildGrass(state);
	}

	/** Grass, ferns and the like. Flowers, saplings, mushrooms, stems and bushes are plants too, but not ones to mow. */
	private static boolean isWildGrass(BlockState state) {
		return state.getBlock() instanceof BushBlock && state.canBeReplaced();
	}

	@Override
	public boolean isValidRepairItem(ItemStack par1ItemStack, ItemStack par2ItemStack) {
		return par2ItemStack.getItem().equals(this.repair_material.get());
	}
	
	@Override
    @OnlyIn(Dist.CLIENT)
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flagIn) {
    	tooltip.add(Component.translatable(this.getDescriptionId() +  ".desc").withStyle(ChatFormatting.YELLOW));
	}	      
}
