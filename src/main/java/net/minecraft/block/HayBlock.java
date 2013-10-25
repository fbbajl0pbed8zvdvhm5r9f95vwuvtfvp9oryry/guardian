package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.itemgroup.ItemGroup;

public class HayBlock extends PillarBlock {
    public HayBlock() {
        super(Material.GRASS);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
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

