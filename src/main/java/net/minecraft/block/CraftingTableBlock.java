package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.world.World;

public class CraftingTableBlock extends Block {
    protected CraftingTableBlock(int var1) {
        super(var1, Material.WOOD);
        this.sprite = 59;
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public int getSprite(int var1) {
        if (var1 == 1) {
            return this.sprite - 16;
        } else if (var1 == 0) {
            return Block.PLANKS.getSprite(0);
        } else {
            return var1 != 2 && var1 != 4 ? this.sprite : this.sprite + 1;
        }
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isMultiplayer) {
            return true;
        }

        var5.openCraftingTableMenu(var2, var3, var4);
        return true;
    }
}

