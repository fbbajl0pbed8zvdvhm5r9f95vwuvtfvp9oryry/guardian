package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class IceBlock extends TransparentBlock {
    public IceBlock() {
        super("ice", Material.ICE, false);
        this.slipperiness = 0.98F;
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        return super.shouldRenderFace(var1, var2, Direction.byId(1 - var3.getId()));
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, BlockPos var3, int var4) {
        var2.incrementStat(Stats.BLOCKS_MINED[Block.getId(this)], 1);
        var2.addFatigue(0.025F);
        if (this.hasSilkTouchDrops() && EnchantmentHelper.hasSilkTouch(var2)) {
            ItemStack var7 = this.getSilkTouchDrop(var4);
            if (var7 != null) {
                this.dropItem(var1, var3, var7);
            }
        } else {
            if (var1.dimension.yeetsWater()) {
                var1.removeBlock(var3);
                return;
            }

            int var5 = EnchantmentHelper.getFortuneLevel(var2);
            this.dropItems(var1, var3, var4, var5);
            Material var6 = var1.getBlock(var3.down()).getMaterial();
            if (var6.blocksMovement() || var6.isLiquid()) {
                var1.setBlock(var3, Blocks.FLOWING_WATER);
            }
        }
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        if (var1.getLight(LightType.BLOCK, var2) > 11 - this.getOpacity()) {
            if (var1.dimension.yeetsWater()) {
                var1.removeBlock(var2);
                return;
            }

            this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
            var1.setBlock(var2, Blocks.WATER);
        }
    }

    @Override
    public int getPistonMoveBehavior() {
        return 0;
    }

    @Override
    public int getRenderType() {
        return 43;
    }
}

