package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;

public class WoolBlock extends Block {
    public WoolBlock() {
        super(35, 64, Material.WOOL);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getSprite(int var1, int var2) {
        if (var2 == 0) {
            return this.sprite;
        }

        var2 = ~(var2 & 15);
        return 113 + ((var2 & 8) >> 3) + (var2 & 7) * 16;
    }

    @Override
    protected int getDropItemMetadata(int var1) {
        return var1;
    }

    public static int getBlockMetadataForItemMetadata(int var0) {
        return ~var0 & 15;
    }

    public static int getItemMetadataForBlockMetadata(int var0) {
        return ~var0 & 15;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(int var1, CreativeModeTab var2, List var3) {
        for (int var4 = 0; var4 < 16; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }
}

