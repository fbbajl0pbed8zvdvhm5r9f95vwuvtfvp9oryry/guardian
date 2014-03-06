package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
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

public class StainedGlassBlock extends TransparentBlock {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "black", "red", "green", "brown", "blue", "purple", "cyan", "silver", "gray", "pink", "lime", "yellow", "light_blue", "magenta", "orange", "white"
    );
    private static final Sprite[] TEXTURES = new Sprite[16];

    public StainedGlassBlock(Material var1) {
        super("glass", var1, false);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return TEXTURES[var2 % TEXTURES.length];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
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
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        for (int var2 = 0; var2 < TEXTURES.length; var2++) {
            TEXTURES[var2] = var1.registerSprite(this.getSpriteName() + "_" + DyeItem.COLOR_NAMES[getColorFromId(var2)]);
        }
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 43;
    }
}

