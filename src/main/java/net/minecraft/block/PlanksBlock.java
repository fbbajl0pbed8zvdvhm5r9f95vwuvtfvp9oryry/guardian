package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;

public class PlanksBlock extends Block {
    public static final String[] field_512 = new String[]{"oak", "spruce", "birch", "jungle"};
    public static final String[] field_5641 = new String[]{"wood", "wood_spruce", "wood_birch", "wood_jungle"};
    @Environment(EnvType.CLIENT)
    private Texture[] field_5642;

    public PlanksBlock(int var1) {
        super(var1, Material.WOOD);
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
    public void appendItemStacks(int var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
        var3.add(new ItemStack(var1, 1, 3));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5642 = new Texture[field_5641.length];

        for (int var2 = 0; var2 < this.field_5642.length; var2++) {
            this.field_5642[var2] = var1.registerTexture(field_5641[var2]);
        }
    }
}

