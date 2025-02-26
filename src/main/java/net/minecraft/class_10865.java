package net.minecraft;

import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.logging.LogUtils;
import java.nio.ByteBuffer;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.CompiledShader;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.GlBufferTarget;
import net.minecraft.client.gl.GlDebug;
import net.minecraft.client.gl.GlImportProcessor;
import net.minecraft.client.gl.GlUsage;
import net.minecraft.client.gl.GpuBuffer;
import net.minecraft.client.gl.ShaderLoader;
import net.minecraft.client.gl.ShaderPipeline;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.Type;
import net.minecraft.client.texture.DrawableTexture;
import net.minecraft.client.texture.TextureType;
import net.minecraft.client.util.TextureAllocationException;
import net.minecraft.util.Identifier;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GLCapabilities;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class class_10865 implements class_10882 {
    private static final Logger field_57853 = LogUtils.getLogger();
    private final class_10881 field_57854;
    @Nullable
    private final GlDebug field_57855;
    private final class_10861 field_57856;
    private final int field_57857;
    private final class_10874 field_57858;
    private final BiFunction<Identifier, Type, String> field_57859;
    private final Map<ShaderPipeline, class_10867> field_57860 = new IdentityHashMap<>();
    private final Map<class_10865.ShaderKey, CompiledShader> field_57861 = new HashMap<>();
    private final class_10869 field_57862;

    public class_10865(long l, int i, boolean bl, BiFunction<Identifier, Type, String> biFunction, boolean bl2) {
        GLFW.glfwMakeContextCurrent(l);
        GLCapabilities gLCapabilities = GL.createCapabilities();
        int j = method_68403();
        GLFW.glfwSetWindowSizeLimits(l, -1, -1, j, j);
        this.field_57855 = GlDebug.enableDebug(i, bl);
        this.field_57856 = class_10861.method_68376(gLCapabilities, bl2);
        this.field_57862 = class_10869.method_68429(gLCapabilities, this.field_57856);
        this.field_57857 = j;
        if (gLCapabilities.GL_ARB_direct_state_access) {
            this.field_57858 = new class_10873();
        } else {
            this.field_57858 = new class_10875();
        }

        this.field_57859 = biFunction;
        this.field_57854 = new class_10860(this);
    }

    public class_10861 method_68377() {
        return this.field_57856;
    }

    @Override
    public class_10881 method_68389() {
        return this.field_57854;
    }

    @Override
    public DrawableTexture method_68388(@Nullable Supplier<String> supplier, TextureType textureType, int i, int j, int k) {
        return this.method_68385(this.field_57856.method_68370() && supplier != null ? supplier.get() : null, textureType, i, j, k);
    }

    @Override
    public DrawableTexture method_68385(@Nullable String string, TextureType textureType, int i, int j, int k) {
        if (k < 1) {
            throw new IllegalArgumentException("mipLevels must be at least 1");
        }

        GlStateManager.clearGlErrors();
        int l = GlStateManager._genTexture();
        if (string == null) {
            string = String.valueOf(l);
        }

        GlStateManager._bindTexture(l);
        GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, k - 1);
        GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GL12.GL_TEXTURE_MIN_LOD, 0);
        GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LOD, k - 1);
        if (textureType == TextureType.DEPTH32) {
            GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_COMPARE_MODE, 0);
        }

        for (int m = 0; m < k; m++) {
            GlStateManager._texImage2D(
                GlConst.GL_TEXTURE_2D,
                m,
                GlConst.toGlInternalId(textureType),
                i >> m,
                j >> m,
                0,
                GlConst.toGlExternalId(textureType),
                GlConst.toGlType(textureType),
                null
            );
        }

        int n = GlStateManager._getError();
        if (n == GlConst.GL_OUT_OF_MEMORY) {
            throw new TextureAllocationException("Could not allocate texture of " + i + "x" + j + " for " + string);
        }

        if (n != 0) {
            throw new IllegalStateException("OpenGL error " + n);
        }

        class_10868 drawableTexture = new class_10868(string, textureType, i, j, k, l);
        this.field_57856.method_68374(drawableTexture);
        return drawableTexture;
    }

    @Override
    public GpuBuffer method_68386(@Nullable Supplier<String> supplier, GlBufferTarget glBufferTarget, GlUsage glUsage, int i) {
        return new class_10859(this.field_57856, supplier, glBufferTarget, glUsage, i, GlStateManager._glGenBuffers());
    }

    @Override
    public GpuBuffer method_68387(@Nullable Supplier<String> supplier, GlBufferTarget glBufferTarget, GlUsage glUsage, ByteBuffer byteBuffer) {
        class_10859 gpuBuffer = new class_10859(this.field_57856, supplier, glBufferTarget, glUsage, byteBuffer.remaining(), GlStateManager._glGenBuffers());
        this.field_57854.method_68350(gpuBuffer, byteBuffer, 0);
        return gpuBuffer;
    }

    @Override
    public String method_68391() {
        return GLFW.glfwGetCurrentContext() == 0L
            ? "NO CONTEXT"
            : GlStateManager._getString(GL11.GL_RENDERER)
                + " GL version "
                + GlStateManager._getString(GL11.GL_VERSION)
                + ", "
                + GlStateManager._getString(GL11.GL_VENDOR);
    }

    @Override
    public List<String> method_68393() {
        return this.field_57855 == null ? Collections.emptyList() : this.field_57855.collectDebugMessages();
    }

    @Override
    public boolean method_68394() {
        return this.field_57855 != null;
    }

    @Override
    public String method_68395() {
        return GlStateManager._getString(GL11.GL_RENDERER);
    }

    @Override
    public String method_68396() {
        return GlStateManager._getString(GL11.GL_VENDOR);
    }

    @Override
    public String method_68397() {
        return "OpenGL";
    }

    @Override
    public String method_68398() {
        return GlStateManager._getString(GL11.GL_VERSION);
    }

    private static int method_68403() {
        int i = GlStateManager._getInteger(GL11.GL_MAX_TEXTURE_SIZE);

        for (int j = Math.max(32768, i); j >= 1024; j >>= 1) {
            GlStateManager._texImage2D(GlConst.GL_PROXY_TEXTURE_2D, 0, GlConst.GL_RGBA, j, j, 0, GlConst.GL_RGBA, GlConst.GL_UNSIGNED_BYTE, null);
            int k = GlStateManager._getTexLevelParameter(32868, 0, 4096);
            if (k != 0) {
                return j;
            }
        }

        int l = Math.max(i, 1024);
        field_57853.info("Failed to determine maximum texture size by probing, trying GL_MAX_TEXTURE_SIZE = {}", l);
        return l;
    }

    @Override
    public int method_68399() {
        return this.field_57857;
    }

    @Override
    public void method_68400() {
        for (class_10867 record : this.field_57860.values()) {
            if (record.program() != ShaderProgram.INVALID) {
                record.program().close();
            }
        }

        this.field_57860.clear();

        for (CompiledShader compiledShader : this.field_57861.values()) {
            if (compiledShader != CompiledShader.field_57880) {
                compiledShader.close();
            }
        }

        this.field_57861.clear();
    }

    public class_10874 method_68401() {
        return this.field_57858;
    }

    protected class_10867 method_68381(ShaderPipeline shaderPipeline) {
        return this.field_57860.computeIfAbsent(shaderPipeline, shaderPipeline2 -> this.method_68392(shaderPipeline, this.field_57859));
    }

    protected CompiledShader method_68378(Identifier identifier, Type type, Defines defines, BiFunction<Identifier, Type, String> biFunction) {
        class_10865.ShaderKey shaderKey = new class_10865.ShaderKey(identifier, type, defines);
        return this.field_57861.computeIfAbsent(shaderKey, shaderKey2 -> this.method_68379(shaderKey, biFunction));
    }

    public class_10867 method_68390(ShaderPipeline shaderPipeline, @Nullable BiFunction<Identifier, Type, String> biFunction) {
        BiFunction<Identifier, Type, String> biFunction2 = biFunction == null ? this.field_57859 : biFunction;
        return this.field_57860.computeIfAbsent(shaderPipeline, shaderPipeline2 -> this.method_68392(shaderPipeline, biFunction2));
    }

    private CompiledShader method_68379(class_10865.ShaderKey shaderKey, BiFunction<Identifier, Type, String> biFunction) {
        String string = biFunction.apply(shaderKey.id, shaderKey.type);
        if (string == null) {
            field_57853.error("Couldn't find source for {} shader ({})", shaderKey.type, shaderKey.id);
            return CompiledShader.field_57880;
        } else {
            String string2 = GlImportProcessor.addDefines(string, shaderKey.defines);
            int i = GlStateManager.glCreateShader(GlConst.toGl(shaderKey.type));
            GlStateManager.glShaderSource(i, string2);
            GlStateManager.glCompileShader(i);
            if (GlStateManager.glGetShaderi(i, GlConst.GL_COMPILE_STATUS) == 0) {
                String string3 = StringUtils.trim(GlStateManager.glGetShaderInfoLog(i, 32768));
                field_57853.error("Couldn't compile {} shader ({}): {}", shaderKey.type.getName(), shaderKey.id, string3);
                return CompiledShader.field_57880;
            } else {
                CompiledShader compiledShader = new CompiledShader(i, shaderKey.id, shaderKey.type);
                this.field_57856.method_68373(compiledShader);
                return compiledShader;
            }
        }
    }

    private class_10867 method_68392(ShaderPipeline shaderPipeline, BiFunction<Identifier, Type, String> biFunction) {
        CompiledShader compiledShader = this.method_68378(shaderPipeline.getVertices(), Type.VERTEX, shaderPipeline.getDefines(), biFunction);
        CompiledShader compiledShader2 = this.method_68378(shaderPipeline.getPass(), Type.FRAGMENT, shaderPipeline.getDefines(), biFunction);
        if (compiledShader == CompiledShader.field_57880) {
            field_57853.error("Couldn't compile pipeline {}: vertex shader {} was invalid", shaderPipeline.getId(), shaderPipeline.getVertices());
            return new class_10867(shaderPipeline, ShaderProgram.INVALID);
        }

        if (compiledShader2 == CompiledShader.field_57880) {
            field_57853.error("Couldn't compile pipeline {}: fragment shader {} was invalid", shaderPipeline.getId(), shaderPipeline.getPass());
            return new class_10867(shaderPipeline, ShaderProgram.INVALID);
        }

        ShaderProgram shaderProgram;
        try {
            shaderProgram = ShaderProgram.create(compiledShader, compiledShader2, shaderPipeline.getFormat(), shaderPipeline.getId().toString());
        } catch (ShaderLoader.LoadException loadException) {
            field_57853.error("Couldn't compile program for pipeline {}: {}", shaderPipeline.getId(), loadException);
            return new class_10867(shaderPipeline, ShaderProgram.INVALID);
        }

        shaderProgram.set(shaderPipeline.getGlUniforms(), shaderPipeline.getSamples());
        this.field_57856.method_68372(shaderProgram);
        return new class_10867(shaderPipeline, shaderProgram);
    }

    public class_10869 method_68402() {
        return this.field_57862;
    }

    @Environment(EnvType.CLIENT)
    record ShaderKey(Identifier id, Type type, Defines defines) {
        @Override
        public String toString() {
            String string = this.id + " (" + this.type + ")";
            return !this.defines.isEmpty() ? string + " with " + this.defines : string;
        }
    }
}

