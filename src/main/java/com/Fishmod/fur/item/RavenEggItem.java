package com.Fishmod.fur.item;

import java.util.List;

import javax.annotation.Nullable;

import com.Fishmod.fur.entities.tameable.RavenEntity;
import com.Fishmod.fur.init.FURItemRegistry;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Laid by breeding ravens. Used on a block, it hatches a chick that is already tamed to the player. */
public class RavenEggItem extends Item {
	private static final String TAG_VARIANT = "Variant";

	public RavenEggItem(Properties properties) {
		super(properties);
	}

	/** An egg whose chick will have the given {@link RavenEntity#getSkin() skin}. Skin 0 carries no tag, so it stacks with untagged eggs. */
	public static ItemStack withSkin(int skin) {
		ItemStack stack = new ItemStack(FURItemRegistry.RAVEN_EGG.get());
		if (skin != 0) {
			stack.getOrCreateTag().putInt(TAG_VARIANT, skin);
		}
		return stack;
	}

	private static int getSkin(ItemStack stack) {
		return stack.hasTag() ? stack.getTag().getInt(TAG_VARIANT) : 0;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		Player player = context.getPlayer();
		ItemStack stack = context.getItemInHand();
		BlockPos clicked = context.getClickedPos();

		if (player == null || !player.mayUseItemAt(clicked, context.getClickedFace(), stack)) {
			return InteractionResult.PASS;
		}

		if (level instanceof ServerLevel server) {
			BlockPos pos = level.getBlockState(clicked).getCollisionShape(level, clicked).isEmpty()
					? clicked : clicked.relative(context.getClickedFace());
			RavenEntity chick = RavenEntity.createChick(server, getSkin(stack));
			if (chick == null) {
				return InteractionResult.FAIL;
			}

			chick.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
			if (!level.noCollision(chick)) {
				return InteractionResult.FAIL;
			}

			chick.tame(player);
			server.addFreshEntity(chick);
			level.playSound(null, pos, SoundEvents.TURTLE_EGG_HATCH, SoundSource.NEUTRAL, 0.7F, 0.9F + level.random.nextFloat() * 0.2F);
			level.gameEvent(player, GameEvent.ENTITY_PLACE, pos);

			if (!player.getAbilities().instabuild) {
				stack.shrink(1);
			}
		}

		return InteractionResult.sidedSuccess(level.isClientSide());
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable(this.getDescriptionId() + ".desc").withStyle(ChatFormatting.YELLOW));
	}
}
