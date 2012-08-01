package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.stat.Stats;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

public class IceBlock extends TransparentBlock {
    public IceBlock(int var1, int var2) {
        super(var1, var2, Material.ICE, false);
        this.slipperiness = 0.98F;
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_479() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        return super.shouldRenderSide(var1, var2, var3, var4, 1 - var5);
    }

    @Override
    public void method_424(World var1, PlayerEntity var2, int var3, int var4, int var5, int var6) {
        var2.incrementStat(Stats.BLOCK_STATS[this.id], 1);
        var2.addExhaustion(0.025F);
        if (this.requiresSilkTouch() && EnchantmentHelper.method_3534(var2.inventory)) {
            ItemStack var9 = this.method_448(var6);
            if (var9 != null) {
                this.method_422(var1, var3, var4, var5, var9);
            }
        } else {
            if (var1.dimension.waterVaporizes) {
                var1.method_3690(var3, var4, var5, 0);
                return;
            }

            int var7 = EnchantmentHelper.method_3535(var2.inventory);
            this.canStayPlaced(var1, var3, var4, var5, var6, var7);
            Material var8 = var1.getMaterial(var3, var4 - 1, var5);
            if (var8.blocksMovement() || var8.isFluid()) {
                var1.method_3690(var3, var4, var5, Block.field_334.id);
            }
        }
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (var1.method_3667(LightType.BLOCK, var2, var3, var4) > 11 - Block.field_494[this.id]) {
            if (var1.dimension.waterVaporizes) {
                var1.method_3690(var2, var3, var4, 0);
                return;
            }

            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.method_3690(var2, var3, var4, Block.WATER.id);
        }
    }

    @Override
    public int getPistonInteractionType() {
        return 0;
    }
}

