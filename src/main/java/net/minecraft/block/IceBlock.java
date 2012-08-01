package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class IceBlock extends TransparentBlock {
    public IceBlock(int var1, int var2) {
        super(var1, var2, Material.ICE, false);
        this.slipperiness = 0.98F;
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getRenderLayer() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, int var2, int var3, int var4, int var5) {
        return super.shouldRenderFace(var1, var2, var3, var4, 1 - var5);
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, int var3, int var4, int var5, int var6) {
        var2.incrementStat(Stats.BLOCKS_MINED[this.id], 1);
        var2.addFatigue(0.025F);
        if (this.hasSilkTouchDrops() && EnchantmentHelper.hasSilkTouch(var2.inventory)) {
            ItemStack var9 = this.getSilkTouchDrop(var6);
            if (var9 != null) {
                this.dropItem(var1, var3, var4, var5, var9);
            }
        } else {
            if (var1.dimension.yeetsWater) {
                var1.setBlock(var3, var4, var5, 0);
                return;
            }

            int var7 = EnchantmentHelper.getFortuneLevel(var2.inventory);
            this.dropItems(var1, var3, var4, var5, var6, var7);
            Material var8 = var1.getMaterial(var3, var4 - 1, var5);
            if (var8.blocksMovement() || var8.isLiquid()) {
                var1.setBlock(var3, var4, var5, Block.FLOWING_WATER.id);
            }
        }
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (var1.getLight(LightType.BLOCK, var2, var3, var4) > 11 - Block.OPACITIES[this.id]) {
            if (var1.dimension.yeetsWater) {
                var1.setBlock(var2, var3, var4, 0);
                return;
            }

            this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
            var1.setBlock(var2, var3, var4, Block.WATER.id);
        }
    }

    @Override
    public int getPistonMoveBehavior() {
        return 0;
    }
}

