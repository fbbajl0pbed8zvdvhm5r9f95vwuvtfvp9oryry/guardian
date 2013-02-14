package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public abstract class BlockEntityRenderer<T extends BlockEntity> {
    protected BlockEntityRenderDispatcher dispatcher;

    public abstract void render(T blockEntity, double d, double e, double f, float g);

    protected void bindTexture(String var1) {
        TextureManager var2 = this.dispatcher.textureManager;
        if (var2 != null) {
            var2.bind(var2.load(var1));
        }
    }

    protected void bindHttpTexture(String var1, String var2) {
        TextureManager var3 = this.dispatcher.textureManager;
        if (var3 != null) {
            var3.bind(var3.loadHttpTexture(var1, var2));
        }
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

