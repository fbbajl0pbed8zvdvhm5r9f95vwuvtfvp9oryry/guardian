package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.resource.Identifier;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public abstract class BlockEntityRenderer {
    protected BlockEntityRenderDispatcher dispatcher;

    public abstract void render(BlockEntity blockEntity, double d, double e, double f, float g);

    protected void bindTexture(Identifier var1) {
        TextureManager var2 = this.dispatcher.textureManager;
        if (var2 != null) {
            var2.bind(var1);
        }
    }

    protected World getWorld() {
        return this.dispatcher.world;
    }

    public void init(BlockEntityRenderDispatcher var1) {
        this.dispatcher = var1;
    }

    public void setWorld(World var1) {
    }

    public TextRenderer getTextRenderer() {
        return this.dispatcher.getTextRenderer();
    }
}

