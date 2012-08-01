package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;

public class PlanksBlock extends Block {
    public static final String[] VARIANTS = new String[]{"oak", "spruce", "birch", "jungle"};

    public PlanksBlock(int var1) {
        super(var1, 4, Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getSprite(int var1, int var2) {
        switch (var2) {
            case 1:
                return 198;
            case 2:
                return 214;
            case 3:
                return 199;
            default:
                return 4;
        }
    }

    @Override
    protected int getDropItemMetadata(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(int var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
        var3.add(new ItemStack(var1, 1, 3));
    }
}

