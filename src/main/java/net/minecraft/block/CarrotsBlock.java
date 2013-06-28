package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.Item;

public class CarrotsBlock extends CropBlock {
    @Environment(EnvType.CLIENT)
    private Texture[] field_5528;

    public CarrotsBlock(int var1) {
        super(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var2 < 7) {
            if (var2 == 6) {
                var2 = 5;
            }

            return this.field_5528[var2 >> 1];
        } else {
            return this.field_5528[3];
        }
    }

    @Override
    protected int method_4164() {
        return Item.CARROTS.id;
    }

    @Override
    protected int method_4165() {
        return Item.CARROTS.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5528 = new Texture[4];

        for (int var2 = 0; var2 < this.field_5528.length; var2++) {
            this.field_5528[var2] = var1.registerTexture(this.getTextureName() + "_stage_" + var2);
        }
    }
}

