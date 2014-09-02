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
    public int method_9763(BufferBuilder var1, int var2) {
        if (var2 > 0) {
            VertexFormat var3 = var1.getFormat();
            int var4 = var3.getVertexSize();
            ByteBuffer var5 = var1.getByteBuffer();
            List var6 = var3.getElements();

            for (VertexFormatElement var8 : var6) {
                class_2525 var9 = var8.method_10349();
                int var10 = var8.method_10347().method_10356();
                int var11 = var8.getIndex();
                switch (var9) {
                    case POSITION:
                        ((Buffer)var5).position(var8.method_21828());
                        GL11.glVertexPointer(var8.getCount(), var10, var4, var5);
                        GL11.glEnableClientState(GL11.GL_VERTEX_ARRAY);
                        break;
                    case UV:
                        ((Buffer)var5).position(var8.method_21828());
                        GLX.gl13ClientActiveTexture(GLX.textureUnit + var11);
                        GL11.glTexCoordPointer(var8.getCount(), var10, var4, var5);
                        GL11.glEnableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
                        GLX.gl13ClientActiveTexture(GLX.textureUnit);
                        break;
                    case COLOR:
                        ((Buffer)var5).position(var8.method_21828());
                        GL11.glColorPointer(var8.getCount(), var10, var4, var5);
                        GL11.glEnableClientState(GL11.GL_COLOR_ARRAY);
                        break;
                    case NORMAL:
                        ((Buffer)var5).position(var8.method_21828());
                        GL11.glNormalPointer(var10, var4, var5);
                        GL11.glEnableClientState(GL11.GL_NORMAL_ARRAY);
                }
            }

            GL11.glDrawArrays(var1.getDrawMode(), 0, var1.getVertexCount());

            for (VertexFormatElement var13 : var6) {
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
        return var2;
    }
}

