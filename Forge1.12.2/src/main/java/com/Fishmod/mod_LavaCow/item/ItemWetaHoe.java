package com.Fishmod.mod_LavaCow.item;

import java.util.List;

import javax.annotation.Nullable;

import com.Fishmod.mod_LavaCow.mod_LavaCow;
import com.Fishmod.mod_LavaCow.init.FishItems;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockNetherWart;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemWetaHoe extends ItemHoe {

    public ItemWetaHoe(String registryName) {
        super(FishItems.TOOL_WETA);
        this.setCreativeTab(mod_LavaCow.TAB_ITEMS);
        setTranslationKey(mod_LavaCow.MODID + "." + registryName);
        setRegistryName(registryName);
    }

    /**
     * Called when this item is used when targeting a Block
     */
    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World worldIn, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!isHarvestable(worldIn, pos) || !player.canPlayerEdit(pos.offset(facing), facing, player.getHeldItem(hand))) {
            return super.onItemUse(player, worldIn, pos, hand, facing, hitX, hitY, hitZ);
        }

        boolean harvested = false;
        for (BlockPos target : BlockPos.getAllInBox(pos.add(-1, -1, -1), pos.add(1, 1, 1))) {
            if (!isRipe(worldIn, target)) {
                continue;
            }

            harvested = true;
            if (!worldIn.isRemote) {
                Block block = worldIn.getBlockState(target).getBlock();
                boolean grass = isWildGrass(worldIn, target);
                worldIn.destroyBlock(target, true);
                if (!grass) {
                    worldIn.setBlockState(target, block.getDefaultState(), 3);
                }
            }
        }

        if (!harvested) {
            return super.onItemUse(player, worldIn, pos, hand, facing, hitX, hitY, hitZ);
        }

        if (!worldIn.isRemote) {
            player.getHeldItem(hand).damageItem(1, player);
        }

        return EnumActionResult.SUCCESS;
    }

    private static boolean isHarvestable(World world, BlockPos pos) {
        Block block = world.getBlockState(pos).getBlock();
        return block instanceof BlockCrops || block instanceof BlockNetherWart || isWildGrass(world, pos);
    }

    private static boolean isRipe(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        if (state.getBlock() instanceof BlockCrops) {
            return ((BlockCrops) state.getBlock()).isMaxAge(state);
        }

        if (state.getBlock() instanceof BlockNetherWart) {
            return state.getValue(BlockNetherWart.AGE) >= 3;
        }

        return isWildGrass(world, pos);
    }

    /** Grass, ferns and the like. Flowers, saplings, mushrooms and stems are plants too, but not ones to mow. */
    private static boolean isWildGrass(World world, BlockPos pos) {
        Block block = world.getBlockState(pos).getBlock();
        return block instanceof BlockBush && block.isReplaceable(world, pos);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> list, ITooltipFlag flag) {
        list.add(TextFormatting.YELLOW + I18n.format("tootip." + mod_LavaCow.MODID + ".weta_hoe"));
    }
}
