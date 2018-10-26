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
                        GlStateManager.m_81950321(vertexFormatElement.getCount(), k, i, byteBuffer);
                        GlStateManager.m_04088043(32884);
                        break;
                    case UV:
                        GLX.clientActiveTexture(GLX.GL_TEXTURE0 + l);
                        GlStateManager.m_86968774(vertexFormatElement.getCount(), k, i, byteBuffer);
                        GlStateManager.m_04088043(32888);
                        GLX.clientActiveTexture(GLX.GL_TEXTURE0);
                        break;
                    case COLOR:
                        GlStateManager.m_05535638(vertexFormatElement.getCount(), k, i, byteBuffer);
                        GlStateManager.m_04088043(32886);
                        break;
                    case NORMAL:
                        GlStateManager.m_82580333(k, i, byteBuffer);
                        GlStateManager.m_04088043(32885);
                }
            }

            GlStateManager.m_24285567(bufferBuilder.getDrawMode(), 0, bufferBuilder.getVertexCount());
            int m = 0;

            for (int n = list.size(); m < n; m++) {
                VertexFormatElement vertexFormatElement2 = list.get(m);
                VertexFormatElement.Usage usage2 = vertexFormatElement2.getUsage();
                int o = vertexFormatElement2.getIndex();
                switch (usage2) {
                    case POSITION:
                        GlStateManager.m_13375089(32884);
                        break;
                    case UV:
                        GLX.clientActiveTexture(GLX.GL_TEXTURE0 + o);
                        GlStateManager.m_13375089(32888);
                        GLX.clientActiveTexture(GLX.GL_TEXTURE0);
                        break;
                    case COLOR:
                        GlStateManager.m_13375089(32886);
                        GlStateManager.m_46595713();
                        break;
                    case NORMAL:
                        GlStateManager.m_13375089(32885);
                }
            }
        }

        bufferBuilder.clear();
    }
}

