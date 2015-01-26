package net.minecraft.client.render;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BufferRenderer {
    public void draw(BufferBuilder builder) {
        if (builder.getVertexCount() > 0) {
            VertexFormat vertexFormat = builder.getFormat();
            int i = vertexFormat.getVertexSize();
            ByteBuffer byteBuffer = builder.getByteBuffer();
            List<VertexFormatElement> list = vertexFormat.getElements();

            for (int j = 0; j < list.size(); j++) {
                VertexFormatElement vertexFormatElement = list.get(j);
                VertexFormatElement.Type type = vertexFormatElement.getType();
                int k = vertexFormatElement.getFormat().getGlId();
                int l = vertexFormatElement.getIndex();
                ((Buffer)byteBuffer).position(vertexFormat.getIndex(j));
                switch (type) {
                    case POSITION:
                        GL11.glVertexPointer(vertexFormatElement.getCount(), k, i, byteBuffer);
                        GL11.glEnableClientState(GL11.GL_VERTEX_ARRAY);
                        break;
                    case UV:
                        GLX.gl13ClientActiveTexture(GLX.textureUnit + l);
                        GL11.glTexCoordPointer(vertexFormatElement.getCount(), k, i, byteBuffer);
                        GL11.glEnableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
                        GLX.gl13ClientActiveTexture(GLX.textureUnit);
                        break;
                    case COLOR:
                        GL11.glColorPointer(vertexFormatElement.getCount(), k, i, byteBuffer);
                        GL11.glEnableClientState(GL11.GL_COLOR_ARRAY);
                        break;
                    case NORMAL:
                        GL11.glNormalPointer(k, i, byteBuffer);
                        GL11.glEnableClientState(GL11.GL_NORMAL_ARRAY);
                }
            }

            GL11.glDrawArrays(builder.getDrawMode(), 0, builder.getVertexCount());
            int m = 0;

            for (int n = list.size(); m < n; m++) {
                VertexFormatElement vertexFormatElement2 = list.get(m);
                VertexFormatElement.Type type2 = vertexFormatElement2.getType();
                int o = vertexFormatElement2.getIndex();
                switch (type2) {
                    case POSITION:
                        GL11.glDisableClientState(GL11.GL_VERTEX_ARRAY);
                        break;
                    case UV:
                        GLX.gl13ClientActiveTexture(GLX.textureUnit + o);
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

        builder.reset();
    }
}

