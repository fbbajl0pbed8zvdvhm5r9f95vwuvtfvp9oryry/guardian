package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;

public class Log1Block extends LogBlock {
    public static final String[] field_7471 = new String[]{"oak", "spruce", "birch", "jungle"};

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
        var3.add(new ItemStack(var1, 1, 3));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_7462 = new Texture[field_7471.length];
        this.field_7463 = new Texture[field_7471.length];

        for (int var2 = 0; var2 < this.field_7462.length; var2++) {
            this.field_7462[var2] = var1.registerTexture(this.getTextureName() + "_" + field_7471[var2]);
            this.field_7463[var2] = var1.registerTexture(this.getTextureName() + "_" + field_7471[var2] + "_top");
        }
    }
}

