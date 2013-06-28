package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.itemgroup.ItemGroup;

public class HayBlock extends PillarBlock {
    public HayBlock(int var1) {
        super(var1, Material.GRASS);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int getBlockType() {
        return 31;
    }

    @Environment(EnvType.CLIENT)
    @Override
    protected Texture method_5542(int var1) {
        return this.side;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_6253 = var1.registerTexture(this.getTextureName() + "_top");
        this.side = var1.registerTexture(this.getTextureName() + "_side");
    }
}

