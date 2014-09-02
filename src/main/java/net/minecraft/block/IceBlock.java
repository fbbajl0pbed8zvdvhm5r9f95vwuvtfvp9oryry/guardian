package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

public class IceBlock extends TransparentBlock {
    public IceBlock() {
        super(Material.ICE, false);
        this.slipperiness = 0.98F;
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.TRANSLUCENT;
    }

    @Override
    public void harvest(World var1, PlayerEntity var2, BlockPos var3, BlockState var4, BlockEntity var5) {
        var2.incrementStat(Stats.BLOCK_STATS[Block.getIdByBlock(this)]);
        var2.addExhaustion(0.025F);
        if (this.requiresSilkTouch() && EnchantmentHelper.hasSilkTouch(var2)) {
            ItemStack var8 = this.createStackFromBlock(var4);
            if (var8 != null) {
                onBlockBreak(var1, var3, var8);
            }
        } else {
            if (var1.dimension.doesWaterVaporize()) {
                var1.setAir(var3);
                return;
            }

            int var6 = EnchantmentHelper.getFortune(var2);
            this.dropAsItem(var1, var3, var4, var6);
            Material var7 = var1.getBlockState(var3.down()).getBlock().getMaterial();
            if (var7.blocksMovement() || var7.isFluid()) {
                var1.setBlockState(var3, Blocks.FLOWING_WATER.getDefaultState());
            }
        }
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (var1.getLightAtPos(LightType.BLOCK, var2) > 11 - this.getOpacity()) {
            if (var1.dimension.doesWaterVaporize()) {
                var1.setAir(var2);
            } else {
                this.dropAsItem(var1, var2, var1.getBlockState(var2), 0);
                var1.setBlockState(var2, Blocks.WATER.getDefaultState());
            }
        }
    }

    @Override
    public int getPistonInteractionType() {
        return 0;
    }
}

