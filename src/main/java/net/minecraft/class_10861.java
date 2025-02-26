package net.minecraft;

import com.mojang.logging.LogUtils;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.CompiledShader;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.util.StringHelper;
import org.lwjgl.opengl.EXTDebugLabel;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLCapabilities;
import org.lwjgl.opengl.KHRDebug;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public abstract class class_10861 {
    private static final Logger field_57851 = LogUtils.getLogger();

    public void method_68371(class_10859 gpuBuffer) {
    }

    public void method_68374(class_10868 drawableTexture) {
    }

    public void method_68373(CompiledShader compiledShader) {
    }

    public void method_68372(ShaderProgram shaderProgram) {
    }

    public void method_68375(class_10869.class_10872 lvt1) {
    }

    public static class_10861 method_68376(GLCapabilities gLCapabilities, boolean bl) {
        if (bl) {
            if (gLCapabilities.GL_KHR_debug) {
                return new class_10861.class_10862();
            }

            if (gLCapabilities.GL_EXT_debug_label) {
                return new class_10861.class_10864();
            }

            field_57851.warn("Debug labels unavailable: neither KHR_debug nor EXT_debug_label are supported");
        }

        return new class_10861.class_10863();
    }

    public boolean method_68370() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    static class class_10862 extends class_10861 {
        private final int field_57852 = GL11.glGetInteger(33512);

        @Override
        public void method_68371(class_10859 gpuBuffer) {
            gpuBuffer.method_68345();
            Supplier<String> supplier = gpuBuffer.field_57841;
            if (supplier != null) {
                KHRDebug.glObjectLabel(33504, gpuBuffer.field_57842, StringHelper.truncate(supplier.get(), this.field_57852, true));
            }
        }

        @Override
        public void method_68374(class_10868 drawableTexture) {
            KHRDebug.glObjectLabel(5890, drawableTexture.field_57882, StringHelper.truncate(drawableTexture.getName(), this.field_57852, true));
        }

        @Override
        public void method_68373(CompiledShader compiledShader) {
            KHRDebug.glObjectLabel(33505, compiledShader.getHandle(), StringHelper.truncate(compiledShader.method_68423(), this.field_57852, true));
        }

        @Override
        public void method_68372(ShaderProgram shaderProgram) {
            KHRDebug.glObjectLabel(33506, shaderProgram.getGlRef(), StringHelper.truncate(shaderProgram.method_68404(), this.field_57852, true));
        }

        @Override
        public void method_68375(class_10869.class_10872 lvt1) {
            KHRDebug.glObjectLabel(32884, lvt1.field_57893, StringHelper.truncate(lvt1.field_57894.toString(), this.field_57852, true));
        }

        @Override
        public boolean method_68370() {
            return true;
        }
    }

    @Environment(EnvType.CLIENT)
    static class class_10863 extends class_10861 {
    }

    @Environment(EnvType.CLIENT)
    static class class_10864 extends class_10861 {
        @Override
        public void method_68371(class_10859 gpuBuffer) {
            gpuBuffer.method_68345();
            Supplier<String> supplier = gpuBuffer.field_57841;
            if (supplier != null) {
                EXTDebugLabel.glLabelObjectEXT(37201, gpuBuffer.field_57842, StringHelper.truncate(supplier.get(), 256, true));
            }
        }

        @Override
        public void method_68374(class_10868 drawableTexture) {
            EXTDebugLabel.glLabelObjectEXT(5890, drawableTexture.field_57882, StringHelper.truncate(drawableTexture.getName(), 256, true));
        }

        @Override
        public void method_68373(CompiledShader compiledShader) {
            EXTDebugLabel.glLabelObjectEXT(35656, compiledShader.getHandle(), StringHelper.truncate(compiledShader.method_68423(), 256, true));
        }

        @Override
        public void method_68372(ShaderProgram shaderProgram) {
            EXTDebugLabel.glLabelObjectEXT(35648, shaderProgram.getGlRef(), StringHelper.truncate(shaderProgram.method_68404(), 256, true));
        }

        @Override
        public void method_68375(class_10869.class_10872 lvt1) {
            EXTDebugLabel.glLabelObjectEXT(32884, lvt1.field_57893, StringHelper.truncate(lvt1.field_57894.toString(), 256, true));
        }

        @Override
        public boolean method_68370() {
            return true;
        }
    }
}

