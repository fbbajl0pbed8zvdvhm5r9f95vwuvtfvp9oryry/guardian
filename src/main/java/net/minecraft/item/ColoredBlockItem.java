package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ColoredBlock;
import net.minecraft.client.render.texture.Sprite;

public class ColoredBlockItem extends BlockItem {
    public ColoredBlockItem(Block var1) {
        super(var1);
        this.setMaxDamage(0);
        this.setHasCustomData(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1) {
        return Blocks.WOOL.getSprite(2, ColoredBlock.getBlockMetadataForItemMetadata(var1));
    }

    @Override
    public int getBlockMetadata(int var1) {
        return var1;
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        return super.getTranslationKey() + "." + DyeItem.TRANSLATION_KEYS[ColoredBlock.getBlockMetadataForItemMetadata(var1.getMetadata())];
    }
}

