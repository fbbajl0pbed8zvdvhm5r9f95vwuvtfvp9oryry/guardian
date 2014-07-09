package net.minecraft;

import net.minecraft.block.Block;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

final class Bootstrap__73665004 extends DispenseItemBehavior {
    private final DispenseItemBehavior fallback = new DispenseItemBehavior();

    @Override
    public ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        World var3 = var1.getWorld();
        BlockPos var4 = var1.getPos().offset(DispenserBlock.getDirection(var1.getBlockMetadata()));
        BlockState var5 = var3.getBlockState(var4);
        Block var6 = var5.getBlock();
        Material var7 = var6.getMaterial();
        Item var8;
        if (Material.WATER.equals(var7) && var6 instanceof LiquidBlock && (Integer)var5.get(LiquidBlock.LEVEL) == 0) {
            var8 = Items.WATER_BUCKET;
        } else {
            if (!Material.LAVA.equals(var7) || !(var6 instanceof LiquidBlock) || (Integer)var5.get(LiquidBlock.LEVEL) != 0) {
                return super.dispenseItem(var1, var2);
            }

            var8 = Items.LAVA_BUCKET;
        }

        var3.removeBlock(var4);
        if (--var2.size == 0) {
            var2.setItem(var8);
            var2.size = 1;
        } else if (((DispenserBlockEntity)var1.getBlockEntity()).insertItem(new ItemStack(var8)) < 0) {
            this.fallback.dispense(var1, new ItemStack(var8));
        }

        return var2;
    }
}

