package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;

public class StainedGlassPaneBlock extends PaneBlock {
    private static final Sprite[] SIDE_SPRITES = new Sprite[16];
    private static final Sprite[] TOP_SPRITES = new Sprite[16];

    public StainedGlassPaneBlock() {
        super("glass", "glass_pane_top", Material.GLASS, false);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSpriteForColor(Direction var1, int var2) {
        return SIDE_SPRITES[var2 % SIDE_SPRITES.length];
    }

    @Environment(EnvType.CLIENT)
    public Sprite getTopSprite(int var1) {
        return TOP_SPRITES[~var1 & 15];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        int var3 = ~var2 & 15;
        return this.getSpriteForColor(var1, var3);
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    public static int getDyeColor(int var0) {
        return var0 & 15;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (int var4 = 0; var4 < SIDE_SPRITES.length; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        super.registerSprites(var1);

        for (int var2 = 0; var2 < SIDE_SPRITES.length; var2++) {
            SIDE_SPRITES[var2] = var1.registerSprite(this.getSpriteName() + "_" + DyeItem.COLOR_NAMES[getDyeColor(var2)]);
            TOP_SPRITES[var2] = var1.registerSprite(this.getSpriteName() + "_pane_top_" + DyeItem.COLOR_NAMES[getDyeColor(var2)]);
        }
    }
}

