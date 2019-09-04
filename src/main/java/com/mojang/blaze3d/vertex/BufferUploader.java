package com.mojang.blaze3d.vertex;

import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BufferUploader {
    public void end(BufferBuilder bufferBuilder) {
        if (bufferBuilder.getVertexCount() > 0) {
            VertexFormat vertexFormat = bufferBuilder.getVertexFormat();
            int i = vertexFormat.getVertexSize();
            ByteBuffer byteBuffer = bufferBuilder.getBuffer();
            List<VertexFormatElement> list = vertexFormat.getElements();

            for (int j = 0; j < list.size(); j++) {
                VertexFormatElement vertexFormatElement = list.get(j);
                VertexFormatElement.Usage usage = vertexFormatElement.getUsage();
                int k = vertexFormatElement.getType().getGlType();
                int l = vertexFormatElement.getIndex();
                ((Buffer)byteBuffer).position(vertexFormat.getOffset(j));
                switch (usage) {
                    case POSITION:
                        RenderSystem.vertexPointer(vertexFormatElement.getCount(), k, i, byteBuffer);
                        RenderSystem.enableClientState(32884);
                        break;
                    case UV:
                        RenderSystem.glClientActiveTexture(33984 + l);
                        RenderSystem.texCoordPointer(vertexFormatElement.getCount(), k, i, byteBuffer);
                        RenderSystem.enableClientState(32888);
                        RenderSystem.glClientActiveTexture(33984);
                        break;
                    case COLOR:
                        RenderSystem.colorPointer(vertexFormatElement.getCount(), k, i, byteBuffer);
                        RenderSystem.enableClientState(32886);
                        break;
                    case NORMAL:
                        RenderSystem.normalPointer(k, i, byteBuffer);
                        RenderSystem.enableClientState(32885);
                }
            }

            RenderSystem.drawArrays(bufferBuilder.getDrawMode(), 0, bufferBuilder.getVertexCount());
            int m = 0;

            for (int n = list.size(); m < n; m++) {
                VertexFormatElement vertexFormatElement2 = list.get(m);
                VertexFormatElement.Usage usage2 = vertexFormatElement2.getUsage();
                int o = vertexFormatElement2.getIndex();
                switch (usage2) {
                    case POSITION:
                        RenderSystem.disableClientState(32884);
                        break;
                    case UV:
                        RenderSystem.glClientActiveTexture(33984 + o);
                        RenderSystem.disableClientState(32888);
                        RenderSystem.glClientActiveTexture(33984);
                        break;
                    case COLOR:
                        RenderSystem.disableClientState(32886);
                        RenderSystem.clearCurrentColor();
                        break;
                    case NORMAL:
                        RenderSystem.disableClientState(32885);
                }
            }
        }

        bufferBuilder.clear();
    }
}

