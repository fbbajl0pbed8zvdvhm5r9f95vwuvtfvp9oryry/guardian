package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;

public class StonebrickBlock extends Block {
    public static final String[] VARIANTS = new String[]{"default", "mossy", "cracked", "chiseled"};

    public StonebrickBlock(int var1) {
        super(var1, 54, Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getSprite(int var1, int var2) {
        switch (var2) {
            case 1:
                return 100;
            case 2:
                return 101;
            case 3:
                return 213;
            default:
                return 54;
        }
    }

    @Override
    protected int getDropItemMetadata(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(int var1, CreativeModeTab var2, List var3) {
        for (int var4 = 0; var4 < 4; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }
}

