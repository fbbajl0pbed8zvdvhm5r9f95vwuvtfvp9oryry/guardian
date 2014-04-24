package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;

public class LayeredBlockItem extends BlockItem {
    private final String spriteName;

    public LayeredBlockItem(Block var1, String var2) {
        super(var1);
        this.spriteName = var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getAtlasType() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1) {
        return this.sprite;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.spriteName);
    }
}

