package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;

public class ColoredBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "black", "red", "green", "brown", "blue", "purple", "cyan", "silver", "gray", "pink", "lime", "yellow", "light_blue", "magenta", "orange", "white"
    );
    @Environment(EnvType.CLIENT)
    private Sprite[] blockSprite;

    public ColoredBlock(Material var1) {
        super(var1);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return this.blockSprite[var2 % this.blockSprite.length];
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

    public static int getBlockMetadataForItemMetadata(int var0) {
        return getItemMetadataForBlockMetadata(var0);
    }

    public static int getItemMetadataForBlockMetadata(int var0) {
        return ~var0 & 15;
    }

    @Override
    public MapColor getMapColor(int var1) {
        return MapColor.forDyeColor(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (int var4 = 0; var4 < 16; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.blockSprite = new Sprite[16];

        for (int var2 = 0; var2 < this.blockSprite.length; var2++) {
            this.blockSprite[var2] = var1.registerSprite(this.getSpriteName() + "_" + DyeItem.COLOR_NAMES[getItemMetadataForBlockMetadata(var2)]);
        }
    }

    @Override
    public int getRenderType() {
        return 43;
    }
}

