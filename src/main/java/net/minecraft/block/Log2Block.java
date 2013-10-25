package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;

public class Log2Block extends LogBlock {
    public static final String[] field_7468 = new String[]{"acacia", "big_oak"};

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_7462 = new Texture[field_7468.length];
        this.field_7463 = new Texture[field_7468.length];

        for (int var2 = 0; var2 < this.field_7462.length; var2++) {
            this.field_7462[var2] = var1.registerTexture(this.getTextureName() + "_" + field_7468[var2]);
            this.field_7463[var2] = var1.registerTexture(this.getTextureName() + "_" + field_7468[var2] + "_top");
        }
    }
}

