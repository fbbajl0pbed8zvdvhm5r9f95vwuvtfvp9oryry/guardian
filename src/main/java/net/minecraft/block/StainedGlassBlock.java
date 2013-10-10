package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.WorldView;

public class StainedGlassBlock extends TransparentBlock {
    private static final Sprite[] TEXTURES = new Sprite[16];

    public StainedGlassBlock(Material var1) {
        super("glass", var1, false);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        return TEXTURES[var2 % TEXTURES.length];
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    public static int getColorFromId(int var0) {
        return ~var0 & 15;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (int var4 = 0; var4 < TEXTURES.length; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getRenderLayer() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        for (int var2 = 0; var2 < TEXTURES.length; var2++) {
            TEXTURES[var2] = var1.registerSprite(this.getSpriteName() + "_" + DyeItem.COLOR_NAMES[getColorFromId(var2)]);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, int var2, int var3, int var4, int var5) {
        return var1.getBlock(var2, var3, var4).getRenderLayer() != 0 && var1.getBlock(var2, var3, var4).isCube()
            ? false
            : super.shouldRenderFace(var1, var2, var3, var4, var5);
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }
}

