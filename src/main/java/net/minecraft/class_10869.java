package net.minecraft;

import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormatElement;
import org.lwjgl.opengl.ARBVertexAttribBinding;
import org.lwjgl.opengl.GLCapabilities;

@Environment(EnvType.CLIENT)
public abstract class class_10869 {
    public static class_10869 method_68429(GLCapabilities gLCapabilities, class_10861 lvt1) {
        return gLCapabilities.GL_ARB_vertex_attrib_binding ? new class_10869.class_10871(lvt1) : new class_10869.class_10870(lvt1);
    }

    public abstract void method_68428(VertexFormat vertexFormat, class_10859 gpuBuffer);

    @Environment(EnvType.CLIENT)
    static class class_10870 extends class_10869 {
        private final Map<VertexFormat, class_10869.class_10872> field_57889 = new HashMap<>();
        private final class_10861 field_57890;

        public class_10870(class_10861 lvt1) {
            this.field_57890 = lvt1;
        }

        @Override
        public void method_68428(VertexFormat vertexFormat, class_10859 gpuBuffer) {
            class_10869.class_10872 lvt3 = this.field_57889.get(vertexFormat);
            if (lvt3 == null) {
                int i = GlStateManager._glGenVertexArrays();
                GlStateManager._glBindVertexArray(i);
                GlStateManager._glBindBuffer(GlConst.GL_ARRAY_BUFFER, gpuBuffer.field_57842);
                method_68430(vertexFormat, true);
                class_10869.class_10872 lvt5 = new class_10869.class_10872(i, vertexFormat, gpuBuffer);
                this.field_57890.method_68375(lvt5);
                this.field_57889.put(vertexFormat, lvt5);
            } else {
                GlStateManager._glBindVertexArray(lvt3.field_57893);
                if (lvt3.field_57895 != gpuBuffer) {
                    GlStateManager._glBindBuffer(GlConst.GL_ARRAY_BUFFER, gpuBuffer.field_57842);
                    lvt3.field_57895 = gpuBuffer;
                    method_68430(vertexFormat, false);
                }
            }
        }

        private static void method_68430(VertexFormat vertexFormat, boolean bl) {
            int i = vertexFormat.getVertexSizeByte();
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
                        if (vertexFormatElement.type() == VertexFormatElement.ComponentType.FLOAT) {
                            GlStateManager._vertexAttribPointer(
                                j, vertexFormatElement.count(), GlConst.toGl(vertexFormatElement.type()), true, i, vertexFormat.getOffset(vertexFormatElement)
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

    @Environment(EnvType.CLIENT)
    static class class_10871 extends class_10869 {
        private final Map<VertexFormat, class_10869.class_10872> field_57891 = new HashMap<>();
        private final class_10861 field_57892;

        public class_10871(class_10861 lvt1) {
            this.field_57892 = lvt1;
        }

        @Override
        public void method_68428(VertexFormat vertexFormat, class_10859 gpuBuffer) {
            class_10869.class_10872 lvt3 = this.field_57891.get(vertexFormat);
            if (lvt3 == null) {
                int i = GlStateManager._glGenVertexArrays();
                GlStateManager._glBindVertexArray(i);
                ARBVertexAttribBinding.glBindVertexBuffer(0, gpuBuffer.field_57842, 0L, vertexFormat.getVertexSizeByte());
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
                            if (vertexFormatElement.type() == VertexFormatElement.ComponentType.FLOAT) {
                                ARBVertexAttribBinding.glVertexAttribFormat(
                                    j, vertexFormatElement.count(), GlConst.toGl(vertexFormatElement.type()), true, vertexFormat.getOffset(vertexFormatElement)
                                );
                            } else {
                                ARBVertexAttribBinding.glVertexAttribIFormat(
                                    j, vertexFormatElement.count(), GlConst.toGl(vertexFormatElement.type()), vertexFormat.getOffset(vertexFormatElement)
                                );
                            }
                    }

                    ARBVertexAttribBinding.glVertexAttribBinding(j, 0);
                }

                class_10869.class_10872 lvt6 = new class_10869.class_10872(i, vertexFormat, gpuBuffer);
                this.field_57892.method_68375(lvt6);
                this.field_57891.put(vertexFormat, lvt6);
            } else {
                GlStateManager._glBindVertexArray(lvt3.field_57893);
                if (lvt3.field_57895 != gpuBuffer) {
                    ARBVertexAttribBinding.glBindVertexBuffer(0, gpuBuffer.field_57842, 0L, vertexFormat.getVertexSizeByte());
                    lvt3.field_57895 = gpuBuffer;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class class_10872 {
        final int field_57893;
        final VertexFormat field_57894;
        @Nullable
        class_10859 field_57895;

        class_10872(int i, VertexFormat vertexFormat, @Nullable class_10859 gpuBuffer) {
            this.field_57893 = i;
            this.field_57894 = vertexFormat;
            this.field_57895 = gpuBuffer;
        }
    }
}

