package net.minecraft.client.gl;

import com.mojang.blaze3d.opengl.GlConst;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.shaders.ShaderType;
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
    private final ShaderType shaderType;

    public CompiledShader(int i, Identifier identifier, ShaderType shaderType) {
        this.id = identifier;
        this.handle = i;
        this.shaderType = shaderType;
    }

    public static CompiledShader method_62882(Identifier identifier, ShaderType shaderType, String string) throws ShaderLoader.LoadException {
        RenderSystem.assertOnRenderThread();
        int i = GlStateManager.glCreateShader(GlConst.toGl(shaderType));
        GlStateManager.glShaderSource(i, string);
        GlStateManager.glCompileShader(i);
        if (GlStateManager.glGetShaderi(i, 35713) == 0) {
            String string2 = StringUtils.trim(GlStateManager.glGetShaderInfoLog(i, 32768));
            throw new ShaderLoader.LoadException("Couldn't compile " + shaderType.getName() + " shader (" + identifier + ") : " + string2);
        } else {
            return new CompiledShader(i, identifier, shaderType);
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
        return this.shaderType.idConverter().toResourcePath(this.id).toString();
    }
}

