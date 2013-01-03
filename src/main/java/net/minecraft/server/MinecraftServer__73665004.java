package net.minecraft.server;

import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

public class MinecraftServer__73665004 extends DispenseItemBehavior {
    private final DispenseItemBehavior fallback;

    public MinecraftServer__73665004(MinecraftServer var1) {
        this.f_97407322 = var1;
        this.fallback = new DispenseItemBehavior();
    }

    @Override
    public ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        Direction var3 = Direction.byId(var1.getBlockMetadata());
        World var4 = var1.getWorld();
        int var5 = var1.getBlockX() + var3.getOffsetX();
        int var6 = var1.getBlockY();
        int var7 = var1.getBlockZ() + var3.getOffsetZ();
        Material var8 = var4.getMaterial(var5, var6, var7);
        int var9 = var4.getBlockMetadata(var5, var6, var7);
        Item var10;
        if (Material.WATER.equals(var8) && var9 == 0) {
            var10 = Item.WATER_BUCKET;
        } else {
            if (!Material.LAVA.equals(var8) || var9 != 0) {
                return super.dispenseItem(var1, var2);
            }

            var10 = Item.LAVA_BUCKET;
        }

        var4.removeBlock(var5, var6, var7);
        if (--var2.size == 0) {
            var2.id = var10.id;
            var2.size = 1;
        } else if (((DispenserBlockEntity)var1.getBlockEntity()).insertItem(new ItemStack(var10)) < 0) {
            this.fallback.dispense(var1, new ItemStack(var10));
        }

        return var2;
    }
}

