package net.minecraft.client.render.vertex;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BufferUploader {
    public void end(BufferBuilder var1) {
        if (var1.getVertexCount() > 0) {
            VertexFormat var2 = var1.getFormat();
            int var3 = var2.getVertexSize();
            ByteBuffer var4 = var1.getBuffer();
            List var5 = var2.getElements();

            for (int var6 = 0; var6 < var5.size(); var6++) {
                VertexFormatElement var7 = (VertexFormatElement)var5.get(var6);
                VertexFormatElement__Usage var8 = var7.getUsage();
                int var9 = var7.getType().getGlCode();
                int var10 = var7.getIndex();
                ((Buffer)var4).position(var2.getOffset(var6));
                switch (var8) {
                    case POSITION:
                        GL11.glVertexPointer(var7.getCount(), var9, var3, var4);
                        GL11.glEnableClientState(32884);
                        break;
                    case UV:
                        GLX.clientActiveTexture(GLX.GL_TEXTURE0 + var10);
                        GL11.glTexCoordPointer(var7.getCount(), var9, var3, var4);
                        GL11.glEnableClientState(32888);
                        GLX.clientActiveTexture(GLX.GL_TEXTURE0);
                        break;
                    case COLOR:
                        GL11.glColorPointer(var7.getCount(), var9, var3, var4);
                        GL11.glEnableClientState(32886);
                        break;
                    case NORMAL:
                        GL11.glNormalPointer(var9, var3, var4);
                        GL11.glEnableClientState(32885);
                }
            }

            GL11.glDrawArrays(var1.getDrawMode(), 0, var1.getVertexCount());
            int var11 = 0;

            for (int var12 = var5.size(); var11 < var12; var11++) {
                VertexFormatElement var13 = (VertexFormatElement)var5.get(var11);
                VertexFormatElement__Usage var14 = var13.getUsage();
                int var15 = var13.getIndex();
                switch (var14) {
                    case POSITION:
                        GL11.glDisableClientState(32884);
                        break;
                    case UV:
                        GLX.clientActiveTexture(GLX.GL_TEXTURE0 + var15);
                        GL11.glDisableClientState(32888);
                        GLX.clientActiveTexture(GLX.GL_TEXTURE0);
                        break;
                    case COLOR:
                        GL11.glDisableClientState(32886);
                        GlStateManager.clearColor();
                        break;
                    case NORMAL:
                        GL11.glDisableClientState(32885);
                }
            }
        }

        var1.clear();
    }
}

