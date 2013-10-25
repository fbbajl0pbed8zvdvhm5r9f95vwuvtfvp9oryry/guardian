package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;

public class SandBlock extends FallingBlock {
    public static final String[] VARIANTS = new String[]{"default", "red"};
    @Environment(EnvType.CLIENT)
    private static Texture defaultTexture;
    @Environment(EnvType.CLIENT)
    private static Texture redTexture;

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return var2 == 1 ? redTexture : defaultTexture;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        defaultTexture = var1.registerTexture("sand");
        redTexture = var1.registerTexture("red_sand");
    }

    @Override
    public int method_431(int var1) {
        return var1;
    }

    @Override
    public MaterialColor getMapColor(int var1) {
        return var1 == 1 ? MaterialColor.DIRT : MaterialColor.SAND;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
    }
}

