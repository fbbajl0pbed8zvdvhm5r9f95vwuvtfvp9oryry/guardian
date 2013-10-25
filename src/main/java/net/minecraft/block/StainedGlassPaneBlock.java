package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;

public class StainedGlassPaneBlock extends PaneBlock {
    private static final Texture[] field_7489 = new Texture[16];
    private static final Texture[] field_7490 = new Texture[16];

    public StainedGlassPaneBlock() {
        super("glass", "glass_pane_top", Material.GLASS, false);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture method_6444(int var1, int var2) {
        return field_7489[var2 % field_7489.length];
    }

    @Environment(EnvType.CLIENT)
    public Texture method_6511(int var1) {
        return field_7490[~var1 & 15];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return this.method_6444(var1, ~var2 & 15);
    }

    @Override
    public int method_431(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    public static int method_6512(int var0) {
        return var0 & 15;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (int var4 = 0; var4 < field_7489.length; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_479() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        super.registerTextures(var1);

        for (int var2 = 0; var2 < field_7489.length; var2++) {
            field_7489[var2] = var1.registerTexture(this.getTextureName() + "_" + DyeItem.field_6171[method_6512(var2)]);
            field_7490[var2] = var1.registerTexture(this.getTextureName() + "_pane_top_" + DyeItem.field_6171[method_6512(var2)]);
        }
    }
}

