package net.minecraft.client.gl;

import com.mojang.blaze3d.opengl.GlConst;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.ARBVertexAttribBinding;
import org.lwjgl.opengl.GLCapabilities;

@Environment(EnvType.CLIENT)
public abstract class BufferManager {
    public static BufferManager create(GLCapabilities capabilities, DebugLabelManager labeler, Set<String> usedCapabilities) {
        if (capabilities.GL_ARB_vertex_attrib_binding && GlBackend.allowGlArbVABinding) {
            usedCapabilities.add("GL_ARB_vertex_attrib_binding");
            return new BufferManager.ARBBufferManager(labeler);
        } else {
            return new BufferManager.DefaultBufferManager(labeler);
        }
    }

    public abstract void setupBuffer(VertexFormat vertexFormat, GlGpuBuffer glGpuBuffer);

    @Environment(EnvType.CLIENT)
    static class ARBBufferManager extends BufferManager {
        private final Map<VertexFormat, BufferManager.AllocatedBuffer> cache = new HashMap<>();
        private final DebugLabelManager labeler;

        public ARBBufferManager(DebugLabelManager labeler) {
            this.labeler = labeler;
        }

        @Override
        public void setupBuffer(VertexFormat vertexFormat, GlGpuBuffer glGpuBuffer) {
            BufferManager.AllocatedBuffer allocatedBuffer = this.cache.get(vertexFormat);
            if (allocatedBuffer == null) {
                int i = GlStateManager._glGenVertexArrays();
                GlStateManager._glBindVertexArray(i);
                ARBVertexAttribBinding.glBindVertexBuffer(0, glGpuBuffer.id, 0L, vertexFormat.getVertexSize());
                List<VertexFormatElement> list = vertexFormat.getElements();

                for (int j = 0; j < list.size(); j++) {
                    VertexFormatElement vertexFormatElement = list.get(j);
                    GlStateManager._enableVertexAttribArray(j);
                    switch (vertexFormatElement.usage()) {
                        case POSITION:
                        case GENERIC:
                            ARBVertexAttribBinding.glVertexAttribFormat(
                                j, vertexFormatElement.count(), GlConst.toGl(vertexFormatElement.type()), false, vertexFormat.getOffset(vertexFormatElement)
                            );
                            break;
                        case NORMAL:
                        case COLOR:
                            ARBVertexAttribBinding.glVertexAttribFormat(
                                j, vertexFormatElement.count(), GlConst.toGl(vertexFormatElement.type()), true, vertexFormat.getOffset(vertexFormatElement)
                            );
                            break;
                        case UV:
                            if (vertexFormatElement.type() == VertexFormatElement.Type.FLOAT) {
                                ARBVertexAttribBinding.glVertexAttribFormat(
                                    j,
                                    vertexFormatElement.count(),
                                    GlConst.toGl(vertexFormatElement.type()),
                                    false,
                                    vertexFormat.getOffset(vertexFormatElement)
                                );
                            } else {
                                ARBVertexAttribBinding.glVertexAttribIFormat(
                                    j, vertexFormatElement.count(), GlConst.toGl(vertexFormatElement.type()), vertexFormat.getOffset(vertexFormatElement)
                                );
                            }
                    }

                    ARBVertexAttribBinding.glVertexAttribBinding(j, 0);
                }

                BufferManager.AllocatedBuffer allocatedBuffer2 = new BufferManager.AllocatedBuffer(i, vertexFormat, glGpuBuffer);
                this.labeler.labelAllocatedBuffer(allocatedBuffer2);
                this.cache.put(vertexFormat, allocatedBuffer2);
            } else {
                GlStateManager._glBindVertexArray(allocatedBuffer.glId);
                if (allocatedBuffer.buffer != glGpuBuffer) {
                    ARBVertexAttribBinding.glBindVertexBuffer(0, glGpuBuffer.id, 0L, vertexFormat.getVertexSize());
                    allocatedBuffer.buffer = glGpuBuffer;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class AllocatedBuffer {
        final int glId;
        final VertexFormat vertexFormat;
        @Nullable
        GlGpuBuffer buffer;

        AllocatedBuffer(int i, VertexFormat vertexFormat, @Nullable GlGpuBuffer buffer) {
            this.glId = i;
            this.vertexFormat = vertexFormat;
            this.buffer = buffer;
        }
    }

    @Environment(EnvType.CLIENT)
    static class DefaultBufferManager extends BufferManager {
        private final Map<VertexFormat, BufferManager.AllocatedBuffer> cache = new HashMap<>();
        private final DebugLabelManager labeler;

        public DefaultBufferManager(DebugLabelManager labeler) {
            this.labeler = labeler;
        }

        @Override
        public void setupBuffer(VertexFormat vertexFormat, GlGpuBuffer glGpuBuffer) {
            BufferManager.AllocatedBuffer allocatedBuffer = this.cache.get(vertexFormat);
            if (allocatedBuffer == null) {
                int i = GlStateManager._glGenVertexArrays();
                GlStateManager._glBindVertexArray(i);
                GlStateManager._glBindBuffer(34962, glGpuBuffer.id);
                setupBuffer(vertexFormat, true);
                BufferManager.AllocatedBuffer allocatedBuffer2 = new BufferManager.AllocatedBuffer(i, vertexFormat, glGpuBuffer);
                this.labeler.labelAllocatedBuffer(allocatedBuffer2);
                this.cache.put(vertexFormat, allocatedBuffer2);
            } else {
                GlStateManager._glBindVertexArray(allocatedBuffer.glId);
                if (allocatedBuffer.buffer != glGpuBuffer) {
                    GlStateManager._glBindBuffer(34962, glGpuBuffer.id);
                    allocatedBuffer.buffer = glGpuBuffer;
                    setupBuffer(vertexFormat, false);
                }
            }
        }

        private static void setupBuffer(VertexFormat vertexFormat, boolean bl) {
            int i = vertexFormat.getVertexSize();
            List<VertexFormatElement> list = vertexFormat.getElements();

            for (int j = 0; j < list.size(); j++) {
                VertexFormatElement vertexFormatElement = list.get(j);
                if (bl) {
                    GlStateManager._enableVertexAttribArray(j);
                }

                switch (vertexFormatElement.usage()) {
                    case POSITION:
                    case GENERIC:
                        GlStateManager._vertexAttribPointer(
                            j, vertexFormatElement.count(), GlConst.toGl(vertexFormatElement.type()), false, i, vertexFormat.getOffset(vertexFormatElement)
                        );
                        break;
                    case NORMAL:
                    case COLOR:
                        GlStateManager._vertexAttribPointer(
                            j, vertexFormatElement.count(), GlConst.toGl(vertexFormatElement.type()), true, i, vertexFormat.getOffset(vertexFormatElement)
                        );
                        break;
                    case UV:
                        if (vertexFormatElement.type() == VertexFormatElement.Type.FLOAT) {
                            GlStateManager._vertexAttribPointer(
                                j, vertexFormatElement.count(), GlConst.toGl(vertexFormatElement.type()), false, i, vertexFormat.getOffset(vertexFormatElement)
                            );
                        } else {
                            GlStateManager._vertexAttribIPointer(
                                j, vertexFormatElement.count(), GlConst.toGl(vertexFormatElement.type()), i, vertexFormat.getOffset(vertexFormatElement)
                            );
                        }
                }
            }
        }
    }
}

