package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class CraftingTableBlock extends Block {
    protected CraftingTableBlock(int var1) {
        super(var1, Material.WOOD);
        this.field_439 = 59;
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public int method_395(int var1) {
        if (var1 == 1) {
            return this.field_439 - 16;
        } else if (var1 == 0) {
            return Block.PLANKS.method_395(0);
        } else {
            return var1 != 2 && var1 != 4 ? this.field_439 : this.field_439 + 1;
        }
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isClient) {
            return true;
        }

        var5.method_3173(var2, var3, var4);
        return true;
    }
}

