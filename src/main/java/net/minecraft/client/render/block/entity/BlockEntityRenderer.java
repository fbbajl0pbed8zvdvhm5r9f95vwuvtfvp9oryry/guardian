package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.TextureManager;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class BlockEntityRenderer {
    protected BlockEntityRenderDispatcher dispatcher;

    public abstract void render(BlockEntity entity, double x, double y, double z, float tickDelta);

    protected void bindTexture(String var1) {
        TextureManager var2 = this.dispatcher.textureManager;
        if (var2 != null) {
            var2.method_5146(var1);
        }
    }

    protected void method_4365(String var1, String var2) {
        TextureManager var3 = this.dispatcher.textureManager;
        if (var3 != null) {
            GL11.glBindTexture(3553, var3.method_1423(var1, var2));
        }

        var3.method_5142();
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

