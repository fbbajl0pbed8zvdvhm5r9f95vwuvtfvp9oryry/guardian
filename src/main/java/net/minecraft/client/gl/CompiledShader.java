package net.minecraft.client.gl;

import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import org.apache.commons.lang3.StringUtils;

@Environment(EnvType.CLIENT)
public class CompiledShader implements AutoCloseable {
    private static final int CLOSED = -1;
    public static final CompiledShader INVALID_SHADER = new CompiledShader(-1, Identifier.ofVanilla("invalid"), ShaderType.VERTEX);
    private final Identifier id;
    private int handle;
    private final ShaderType type;

    public CompiledShader(int handle, Identifier path, ShaderType type) {
        this.id = path;
        this.handle = handle;
        this.type = type;
    }

    public static CompiledShader compile(Identifier id, ShaderType type, String source) throws ShaderLoader.LoadException {
        RenderSystem.assertOnRenderThread();
        int i = GlStateManager.glCreateShader(GlConst.toGl(type));
        GlStateManager.glShaderSource(i, source);
        GlStateManager.glCompileShader(i);
        if (GlStateManager.glGetShaderi(i, GlConst.GL_COMPILE_STATUS) == 0) {
            String string = StringUtils.trim(GlStateManager.glGetShaderInfoLog(i, 32768));
            throw new ShaderLoader.LoadException("Couldn't compile " + type.getName() + " shader (" + id + ") : " + string);
        } else {
            return new CompiledShader(i, id, type);
        }
    }

    @Override
    public void close() {
        if (this.handle == -1) {
            throw new IllegalStateException("Already closed");
        }

        RenderSystem.assertOnRenderThread();
        GlStateManager.glDeleteShader(this.handle);
        this.handle = -1;
    }

    public Identifier getId() {
        return this.id;
    }

    public int getHandle() {
        return this.handle;
    }

    public String getDebugLabel() {
        return this.type.createFinder().toResourcePath(this.id).toString();
    }
}

