package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.Direction;

public class CarrotsBlock extends WheatBlock {
    @Environment(EnvType.CLIENT)
    private Sprite[] growthStageSprite;

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var2 < 7) {
            if (var2 == 6) {
                var2 = 5;
            }

            return this.growthStageSprite[var2 >> 1];
        } else {
            return this.growthStageSprite[3];
        }
    }

    @Override
    protected Item getSeedItem() {
        return Items.CARROT;
    }

    @Override
    protected Item getPlantItem() {
        return Items.CARROT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.growthStageSprite = new Sprite[4];

        for (int var2 = 0; var2 < this.growthStageSprite.length; var2++) {
            this.growthStageSprite[var2] = var1.registerSprite(this.getSpriteName() + "_stage_" + var2);
        }
    }
}

