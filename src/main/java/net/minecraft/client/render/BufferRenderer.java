package net.minecraft.client.render;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2525;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BufferRenderer {
    public void draw(BufferBuilder var1) {
        if (var1.getVertexCount() > 0) {
            VertexFormat var2 = var1.getFormat();
            int var3 = var2.getVertexSize();
            ByteBuffer var4 = var1.getByteBuffer();
            List var5 = var2.getElements();

            for (int var6 = 0; var6 < var5.size(); var6++) {
                VertexFormatElement var7 = (VertexFormatElement)var5.get(var6);
                class_2525 var8 = var7.method_10349();
                int var9 = var7.method_10347().method_10356();
                int var10 = var7.getIndex();
                ((Buffer)var4).position(var2.getIndex(var6));
                switch (var8) {
                    case POSITION:
                        GL11.glVertexPointer(var7.getCount(), var9, var3, var4);
                        GL11.glEnableClientState(GL11.GL_VERTEX_ARRAY);
                        break;
                    case UV:
                        GLX.gl13ClientActiveTexture(GLX.textureUnit + var10);
                        GL11.glTexCoordPointer(var7.getCount(), var9, var3, var4);
                        GL11.glEnableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
                        GLX.gl13ClientActiveTexture(GLX.textureUnit);
                        break;
                    case COLOR:
                        GL11.glColorPointer(var7.getCount(), var9, var3, var4);
                        GL11.glEnableClientState(GL11.GL_COLOR_ARRAY);
                        break;
                    case NORMAL:
                        GL11.glNormalPointer(var9, var3, var4);
                        GL11.glEnableClientState(GL11.GL_NORMAL_ARRAY);
                }
            }

            GL11.glDrawArrays(var1.getDrawMode(), 0, var1.getVertexCount());
            int var11 = 0;

            for (int var12 = var5.size(); var11 < var12; var11++) {
                VertexFormatElement var13 = (VertexFormatElement)var5.get(var11);
                class_2525 var14 = var13.method_10349();
                int var15 = var13.getIndex();
                switch (var14) {
                    case POSITION:
                        GL11.glDisableClientState(GL11.GL_VERTEX_ARRAY);
                        break;
                    case UV:
                        GLX.gl13ClientActiveTexture(GLX.textureUnit + var15);
                        GL11.glDisableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
                        GLX.gl13ClientActiveTexture(GLX.textureUnit);
                        break;
                    case COLOR:
                        GL11.glDisableClientState(GL11.GL_COLOR_ARRAY);
                        GlStateManager.clearColor();
                        break;
                    case NORMAL:
                        GL11.glDisableClientState(GL11.GL_NORMAL_ARRAY);
                }
            }
        }

        var1.reset();
    }
}

