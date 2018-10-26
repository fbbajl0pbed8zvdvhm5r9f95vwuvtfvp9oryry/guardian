package net.minecraft.client.render.vertex;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.system.GLX;
import net.minecraft.client.renderer.system.GlStateManager;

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
                        GlStateManager.vertexPointer(vertexFormatElement.getCount(), k, i, byteBuffer);
                        GlStateManager.enableClientState(32884);
                        break;
                    case UV:
                        GLX.glClientActiveTexture(GLX.GL_TEXTURE0 + l);
                        GlStateManager.texCoordPointer(vertexFormatElement.getCount(), k, i, byteBuffer);
                        GlStateManager.enableClientState(32888);
                        GLX.glClientActiveTexture(GLX.GL_TEXTURE0);
                        break;
                    case COLOR:
                        GlStateManager.colorPointer(vertexFormatElement.getCount(), k, i, byteBuffer);
                        GlStateManager.enableClientState(32886);
                        break;
                    case NORMAL:
                        GlStateManager.normalPointer(k, i, byteBuffer);
                        GlStateManager.enableClientState(32885);
                }
            }

            GlStateManager.drawArrays(bufferBuilder.getDrawMode(), 0, bufferBuilder.getVertexCount());
            int m = 0;

            for (int n = list.size(); m < n; m++) {
                VertexFormatElement vertexFormatElement2 = list.get(m);
                VertexFormatElement.Usage usage2 = vertexFormatElement2.getUsage();
                int o = vertexFormatElement2.getIndex();
                switch (usage2) {
                    case POSITION:
                        GlStateManager.disableClientState(32884);
                        break;
                    case UV:
                        GLX.glClientActiveTexture(GLX.GL_TEXTURE0 + o);
                        GlStateManager.disableClientState(32888);
                        GLX.glClientActiveTexture(GLX.GL_TEXTURE0);
                        break;
                    case COLOR:
                        GlStateManager.disableClientState(32886);
                        GlStateManager.clearCurrentColor();
                        break;
                    case NORMAL:
                        GlStateManager.disableClientState(32885);
                }
            }
        }

        bufferBuilder.clear();
    }
}

