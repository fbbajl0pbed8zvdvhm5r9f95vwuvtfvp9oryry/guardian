package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

public class IceBlock extends TransparentBlock {
    public IceBlock() {
        super(Material.ICE, false);
        this.slipperiness = 0.98F;
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, BlockPos var3, BlockState var4, BlockEntity var5) {
        var2.incrementStat(Stats.BLOCKS_MINED[Block.getId(this)]);
        var2.addFatigue(0.025F);
        if (this.hasSilkTouchDrops() && EnchantmentHelper.hasSilkTouch(var2)) {
            ItemStack var8 = this.getSilkTouchDrop(var4);
            if (var8 != null) {
                this.dropItem(var1, var3, var8);
            }
        } else {
            if (var1.dimension.yeetsWater()) {
                var1.removeBlock(var3);
                return;
            }

            int var6 = EnchantmentHelper.getFortuneLevel(var2);
            this.dropItems(var1, var3, var4, var6);
            Material var7 = var1.getBlockState(var3.down()).getBlock().getMaterial();
            if (var7.blocksMovement() || var7.isLiquid()) {
                var1.setBlockState(var3, Blocks.FLOWING_WATER.defaultState());
            }
        }
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (var1.getLight(LightType.BLOCK, var2) > 11 - this.getOpacity()) {
            if (var1.dimension.yeetsWater()) {
                var1.removeBlock(var2);
            } else {
                this.dropItems(var1, var2, var1.getBlockState(var2), 0);
                var1.setBlockState(var2, Blocks.WATER.defaultState());
            }
        }
    }

    @Override
    public int getPistonMoveBehavior() {
        return 0;
    }
}

