package com.Fishmod.fur.item;

import com.Fishmod.fur.block.ScarecrowHeadBlock;
import com.Fishmod.fur.block.ScarecrowHeadBlock.Types;
import com.Fishmod.fur.entities.tameable.ScarecrowEntity;
import com.Fishmod.fur.init.FURBlockRegistry;
import com.Fishmod.fur.init.FUREntityRegistry;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class UndyingHeartItem extends FURItem {

	public UndyingHeartItem(Properties properties) {
		super(properties);
	}

	/**
	* Called when this item is used when targetting a Block
	*/
	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Level level = ctx.getLevel();
		BlockPos pos = ctx.getClickedPos();
		Player player = ctx.getPlayer();
		ItemStack itemstack = ctx.getItemInHand();
		
		if (player != null && level.getBlockState(pos.above()).getBlock() instanceof ScarecrowHeadBlock head
				&& isHay(level.getBlockState(pos)) && isHay(level.getBlockState(pos.below()))) {
			Types type = head.type;
			
	        if (!player.isCreative()) {
	            itemstack.shrink(1);
	        }
			
			level.destroyBlock(pos, false);
			level.destroyBlock(pos.below(), false);
			level.destroyBlock(pos.above(), false);
			
			if(!level.isClientSide) {
	        	ScarecrowEntity scarecrowentity = FUREntityRegistry.SCARECROW.get().create(level);
	        	if (scarecrowentity == null) {
	        		return InteractionResult.CONSUME;
	        	}

	        	scarecrowentity.tame(player);
	        	scarecrowentity.moveTo(pos.getX() + 0.5D, pos.below().getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
	        	scarecrowentity.setSkin(type.ordinal());
	        	level.addFreshEntity(scarecrowentity);
	        	
	            for(ServerPlayer serverplayerentity1 : level.getEntitiesOfClass(ServerPlayer.class, scarecrowentity.getBoundingBox().inflate(5.0D))) {
	                CriteriaTriggers.SUMMONED_ENTITY.trigger(serverplayerentity1, scarecrowentity);
	            }
        	}
			
			return InteractionResult.CONSUME;
		}
						
		return super.useOn(ctx);		
	}

	private static boolean isHay(BlockState state) {
		return state.is(Blocks.HAY_BLOCK) || state.is(FURBlockRegistry.DISEASED_HAY_BLOCK.get());
	}
}
