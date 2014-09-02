package net.minecraft.client.render.world;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.world.BuiltChunk;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ListedChunkRenderManager extends AbstractChunkRenderManager {
    @Override
    public void render(RenderLayer var1) {
        if (this.field_10667) {
            for (BuiltChunk var3 : this.helpers) {
                ChunkRenderHelperImpl var4 = (ChunkRenderHelperImpl)var3;
                GlStateManager.pushMatrix();
                this.method_9770(var3);
                GL11.glCallList(var4.method_10153(var1, var4.method_10170()));
                GlStateManager.popMatrix();
            }

            GlStateManager.clearColor();
            this.helpers.clear();
        }
    }
}

