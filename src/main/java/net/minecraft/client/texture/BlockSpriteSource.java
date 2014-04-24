package net.minecraft.client.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.texture.TextureAtlas;

@Environment(EnvType.CLIENT)
public class BlockSpriteSource implements SpriteSource {
    @Override
    public void registerSprites(TextureAtlas var1) {
        for (Block var3 : Block.REGISTRY) {
            if (var3.getRenderType() != -1) {
                var3.registerSprites(var1);
            }
        }

        Minecraft.getInstance().worldRenderer.registerSprites(var1);
        EntityRenderDispatcher.INSTANCE.registerSprites(var1);
    }
}

