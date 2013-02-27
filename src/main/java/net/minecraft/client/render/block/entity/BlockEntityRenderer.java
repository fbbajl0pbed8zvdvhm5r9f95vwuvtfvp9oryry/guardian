package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class BlockEntityRenderer {
    protected BlockEntityRenderDispatcher dispatcher;

    public abstract void render(BlockEntity blockEntity, double d, double e, double f, float g);

    protected void bindTexture(String var1) {
        TextureManager var2 = this.dispatcher.textureManager;
        if (var2 != null) {
            var2.bind(var1);
        }
    }

    protected void bindHttpTexture(String var1, String var2) {
        TextureManager var3 = this.dispatcher.textureManager;
        if (var3 != null) {
            GL11.glBindTexture(3553, var3.loadHttpTexture(var1, var2));
        }

        var3.clear();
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

