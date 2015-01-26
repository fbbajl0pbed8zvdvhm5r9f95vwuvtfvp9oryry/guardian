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
    public void end(BufferBuilder bufferBuilder) {
        if (bufferBuilder.getVertexCount() > 0) {
            VertexFormat vertexFormat = bufferBuilder.getFormat();
            int i = vertexFormat.getVertexSize();
            ByteBuffer byteBuffer = bufferBuilder.getBuffer();
            List<VertexFormatElement> list = vertexFormat.getElements();

            for (int j = 0; j < list.size(); j++) {
                VertexFormatElement vertexFormatElement = list.get(j);
                VertexFormatElement.Usage usage = vertexFormatElement.getUsage();
                int k = vertexFormatElement.getType().getGlCode();
                int l = vertexFormatElement.getIndex();
                ((Buffer)byteBuffer).position(vertexFormat.getOffset(j));
                switch (usage) {
                    case POSITION:
                        GL11.glVertexPointer(vertexFormatElement.getCount(), k, i, byteBuffer);
                        GL11.glEnableClientState(32884);
                        break;
                    case UV:
                        GLX.clientActiveTexture(GLX.GL_TEXTURE0 + l);
                        GL11.glTexCoordPointer(vertexFormatElement.getCount(), k, i, byteBuffer);
                        GL11.glEnableClientState(32888);
                        GLX.clientActiveTexture(GLX.GL_TEXTURE0);
                        break;
                    case COLOR:
                        GL11.glColorPointer(vertexFormatElement.getCount(), k, i, byteBuffer);
                        GL11.glEnableClientState(32886);
                        break;
                    case NORMAL:
                        GL11.glNormalPointer(k, i, byteBuffer);
                        GL11.glEnableClientState(32885);
                }
            }

            GL11.glDrawArrays(bufferBuilder.getDrawMode(), 0, bufferBuilder.getVertexCount());
            int m = 0;

            for (int n = list.size(); m < n; m++) {
                VertexFormatElement vertexFormatElement2 = list.get(m);
                VertexFormatElement.Usage usage2 = vertexFormatElement2.getUsage();
                int o = vertexFormatElement2.getIndex();
                switch (usage2) {
                    case POSITION:
                        GL11.glDisableClientState(32884);
                        break;
                    case UV:
                        GLX.clientActiveTexture(GLX.GL_TEXTURE0 + o);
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

        bufferBuilder.clear();
    }
}

