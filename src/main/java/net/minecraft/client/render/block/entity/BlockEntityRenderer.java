package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public abstract class BlockEntityRenderer {
    protected BlockEntityRenderDispatcher dispatcher;

    public abstract void render(BlockEntity entity, double x, double y, double z, float tickDelta);

    protected void bindTexture(Identifier var1) {
        TextureManager var2 = this.dispatcher.textureManager;
        if (var2 != null) {
            var2.bindTexture(var1);
        }
    }

    public void setDispatcher(BlockEntityRenderDispatcher var1) {
        this.dispatcher = var1;
    }

    public void setWorld(World var1) {
    }

    public TextRenderer getTextRenderer() {
        return this.dispatcher.getTextRenderer();
    }
}

