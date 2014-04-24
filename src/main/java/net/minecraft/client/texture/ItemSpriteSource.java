package net.minecraft.client.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.LayeredBlockItem;

@Environment(EnvType.CLIENT)
public class ItemSpriteSource implements SpriteSource {
    @Override
    public void registerSprites(TextureAtlas var1) {
        for (Item var3 : Item.REGISTRY) {
            if (!(var3 instanceof BlockItem) || var3 instanceof LayeredBlockItem) {
                var3.registerSprites(var1);
            }
        }
    }
}

