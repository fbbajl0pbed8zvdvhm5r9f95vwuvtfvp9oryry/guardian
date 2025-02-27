package net.minecraft.client.gl;

import com.mojang.logging.LogUtils;
import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.util.StringHelper;
import org.lwjgl.opengl.EXTDebugLabel;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLCapabilities;
import org.lwjgl.opengl.KHRDebug;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public abstract class DebugLabelManager {
    private static final Logger LOGGER = LogUtils.getLogger();

    public void labelGlGpuBuffer(GlGpuBuffer buf) {
    }

    public void labelGlTexture(GlTexture tex) {
    }

    public void labelCompiledShader(CompiledShader shader) {
    }

    public void labelShaderProgram(ShaderProgram program) {
    }

    public void labelAllocatedBuffer(BufferManager.AllocatedBuffer buffer) {
    }

    public static DebugLabelManager getLabelManager(GLCapabilities caps, boolean debugEnabled, Set<String> usedCaps) {
        if (debugEnabled) {
            if (caps.GL_KHR_debug && GlBackend.permitGlKhrDebug) {
                usedCaps.add("GL_KHR_debug");
                return new DebugLabelManager.KHRDebugLabelManager();
            }

            if (caps.GL_EXT_debug_label && GlBackend.permitExtDebugLabel) {
                usedCaps.add("GL_EXT_debug_label");
                return new DebugLabelManager.EXTDebugLabelManager();
            }

            LOGGER.warn("Debug labels unavailable: neither KHR_debug nor EXT_debug_label are supported");
        }

        return new DebugLabelManager.NoOpDebugLabelManager();
    }

    public boolean debugLabelsAvailable() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    static class EXTDebugLabelManager extends DebugLabelManager {
        @Override
        public void labelGlGpuBuffer(GlGpuBuffer buf) {
            buf.ensureAllocated();
            Supplier<String> supplier = buf.debugLabelSupplier;
            if (supplier != null) {
                EXTDebugLabel.glLabelObjectEXT(37201, buf.id, StringHelper.truncate(supplier.get(), 256, true));
            }
        }

        @Override
        public void labelGlTexture(GlTexture tex) {
            EXTDebugLabel.glLabelObjectEXT(5890, tex.glId, StringHelper.truncate(tex.getName(), 256, true));
        }

        @Override
        public void labelCompiledShader(CompiledShader shader) {
            EXTDebugLabel.glLabelObjectEXT(35656, shader.getHandle(), StringHelper.truncate(shader.getDebugLabel(), 256, true));
        }

        @Override
        public void labelShaderProgram(ShaderProgram program) {
            EXTDebugLabel.glLabelObjectEXT(35648, program.getGlRef(), StringHelper.truncate(program.debugLabel(), 256, true));
        }

        @Override
        public void labelAllocatedBuffer(BufferManager.AllocatedBuffer buffer) {
            EXTDebugLabel.glLabelObjectEXT(32884, buffer.glId, StringHelper.truncate(buffer.format.toString(), 256, true));
        }

        @Override
        public boolean debugLabelsAvailable() {
            return true;
        }
    }

    @Environment(EnvType.CLIENT)
    static class KHRDebugLabelManager extends DebugLabelManager {
        private final int maxLabelLength = GL11.glGetInteger(33512);

        @Override
        public void labelGlGpuBuffer(GlGpuBuffer buf) {
            buf.ensureAllocated();
            Supplier<String> supplier = buf.debugLabelSupplier;
            if (supplier != null) {
                KHRDebug.glObjectLabel(33504, buf.id, StringHelper.truncate(supplier.get(), this.maxLabelLength, true));
            }
        }

        @Override
        public void labelGlTexture(GlTexture tex) {
            KHRDebug.glObjectLabel(5890, tex.glId, StringHelper.truncate(tex.getName(), this.maxLabelLength, true));
        }

        @Override
        public void labelCompiledShader(CompiledShader shader) {
            KHRDebug.glObjectLabel(33505, shader.getHandle(), StringHelper.truncate(shader.getDebugLabel(), this.maxLabelLength, true));
        }

        @Override
        public void labelShaderProgram(ShaderProgram program) {
            KHRDebug.glObjectLabel(33506, program.getGlRef(), StringHelper.truncate(program.debugLabel(), this.maxLabelLength, true));
        }

        @Override
        public void labelAllocatedBuffer(BufferManager.AllocatedBuffer buffer) {
            KHRDebug.glObjectLabel(32884, buffer.glId, StringHelper.truncate(buffer.format.toString(), this.maxLabelLength, true));
        }

        @Override
        public boolean debugLabelsAvailable() {
            return true;
        }
    }

    @Environment(EnvType.CLIENT)
    static class NoOpDebugLabelManager extends DebugLabelManager {
    }
}

