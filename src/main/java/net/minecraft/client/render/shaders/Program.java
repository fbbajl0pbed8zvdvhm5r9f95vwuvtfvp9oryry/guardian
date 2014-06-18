package net.minecraft.client.render.shaders;

import java.io.BufferedInputStream;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Effect;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.server.ChainedJsonException;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.BufferUtils;

@Environment(EnvType.CLIENT)
public class Program {
    private final Program__Type type;
    private final String name;
    private int id;
    private int references = 0;

    private Program(Program__Type var1, int var2, String var3) {
        this.type = var1;
        this.id = var2;
        this.name = var3;
    }

    public void attachToEffect(Effect var1) {
        this.references++;
        GLX.attachShader(var1.getId(), this.id);
    }

    public void close(Effect var1) {
        this.references--;
        if (this.references <= 0) {
            GLX.deleteShader(this.id);
            this.type.getPrograms().remove(this.name);
        }
    }

    public String getName() {
        return this.name;
    }

    public static Program compileShader(ResourceManager var0, Program__Type var1, String var2) {
        Program var3 = (Program)var1.getPrograms().get(var2);
        if (var3 == null) {
            Identifier var4 = new Identifier("shaders/program/" + var2 + var1.getExtension());
            BufferedInputStream var5 = new BufferedInputStream(var0.getResource(var4).asStream());
            byte[] var6 = toByteArray(var5);
            ByteBuffer var7 = BufferUtils.createByteBuffer(var6.length);
            var7.put(var6);
            ((Buffer)var7).position(0);
            int var8 = GLX.createShader(var1.getGlType());
            GLX.shaderSource(var8, var7);
            GLX.compileShader(var8);
            if (GLX.getShader(var8, GLX.GL_COMPILE_STATUS) == 0) {
                String var9 = StringUtils.trim(GLX.getShaderInfoLog(var8, 32768));
                ChainedJsonException var10 = new ChainedJsonException("Couldn't compile " + var1.getName() + " program: " + var9);
                var10.setFileNameAndFlush(var4.getPath());
                throw var10;
            }

            var3 = new Program(var1, var8, var2);
            var1.getPrograms().put(var2, var3);
        }

        return var3;
    }

    protected static byte[] toByteArray(BufferedInputStream var0) {
        try {
            return IOUtils.toByteArray(var0);
        } finally {
            var0.close();
        }
    }
}

