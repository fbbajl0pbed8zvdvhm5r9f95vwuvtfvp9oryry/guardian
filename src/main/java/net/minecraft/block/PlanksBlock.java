package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;

public class PlanksBlock extends Block {
    public static final String[] field_7493 = new String[]{"oak", "spruce", "birch", "jungle", "acacia", "big_oak"};
    @Environment(EnvType.CLIENT)
    private Texture[] field_5642;

    public PlanksBlock() {
        super(Material.WOOD);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var2 < 0 || var2 >= this.field_5642.length) {
            var2 = 0;
        }

        return this.field_5642[var2];
    }

    @Override
    public int method_431(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
        var3.add(new ItemStack(var1, 1, 3));
        var3.add(new ItemStack(var1, 1, 4));
        var3.add(new ItemStack(var1, 1, 5));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5642 = new Texture[field_7493.length];

        for (int var2 = 0; var2 < this.field_5642.length; var2++) {
            this.field_5642[var2] = var1.registerTexture(this.getTextureName() + "_" + field_7493[var2]);
        }
    }
}

