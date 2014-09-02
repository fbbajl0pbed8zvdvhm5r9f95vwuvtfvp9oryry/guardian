package net.minecraft.client.gl;

import com.mojang.blaze3d.platform.GLX;
import java.io.BufferedInputStream;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1875;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.BufferUtils;

@Environment(EnvType.CLIENT)
public class GlShader {
    private final class_1875 field_8057;
    private final String name;
    private int shaderRef;
    private int refCount = 0;

    private GlShader(class_1875 var1, int var2, String var3) {
        this.field_8057 = var1;
        this.shaderRef = var2;
        this.name = var3;
    }

    public void attachShader(JsonGlProgram var1) {
        this.refCount++;
        GLX.gl20GetAttachShader(var1.getProgramRef(), this.shaderRef);
    }

    public void deleteShader(JsonGlProgram var1) {
        this.refCount--;
        if (this.refCount <= 0) {
            GLX.gl20DeleteShader(this.shaderRef);
            this.field_8057.method_6969().remove(this.name);
        }
    }

    public String getName() {
        return this.name;
    }

    public static GlShader method_6964(ResourceManager var0, class_1875 var1, String var2) {
        GlShader var3 = (GlShader)var1.method_6969().get(var2);
        if (var3 == null) {
            Identifier var4 = new Identifier("shaders/program/" + var2 + var1.method_6967());
            BufferedInputStream var5 = new BufferedInputStream(var0.getResource(var4).getInputStream());
            byte[] var6 = readInputStream(var5);
            ByteBuffer var7 = BufferUtils.createByteBuffer(var6.length);
            var7.put(var6);
            ((Buffer)var7).position(0);
            int var8 = GLX.gl20CreateShader(var1.method_6968());
            GLX.gl20ShaderSource(var8, var7);
            GLX.gl20CompileShader(var8);
            if (GLX.gl20GetShaderi(var8, GLX.compileStatus) == 0) {
                String var9 = StringUtils.trim(GLX.gl20GetShaderInfoLog(var8, 32768));
                ShaderParseException var10 = new ShaderParseException("Couldn't compile " + var1.method_6966() + " program: " + var9);
                var10.addFaultyFile(var4.getPath());
                throw var10;
            }

            var3 = new GlShader(var1, var8, var2);
            var1.method_6969().put(var2, var3);
        }

        return var3;
    }

    protected static byte[] readInputStream(BufferedInputStream var0) {
        try {
            return IOUtils.toByteArray(var0);
        } finally {
            var0.close();
        }
    }
}

