package net.minecraft.client.render.shaders;

import com.google.common.collect.Maps;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Effect;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.resource.Identifier;
import net.minecraft.server.ChainedJsonException;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.BufferUtils;

@Environment(EnvType.CLIENT)
public class Program {
    private final Program.Type type;
    private final String name;
    private int id;
    private int references = 0;

    private Program(Program.Type type, int i, String string) {
        this.type = type;
        this.id = i;
        this.name = string;
    }

    public void attachToEffect(Effect effect) {
        this.references++;
        GLX.attachShader(effect.getId(), this.id);
    }

    public void close(Effect effect) {
        this.references--;
        if (this.references <= 0) {
            GLX.deleteShader(this.id);
            this.type.getPrograms().remove(this.name);
        }
    }

    public String getName() {
        return this.name;
    }

    public static Program compileShader(ResourceManager resourceManager, Program.Type type, String string) throws IOException {
        Program program = type.getPrograms().get(string);
        if (program == null) {
            Identifier identifier = new Identifier("shaders/program/" + string + type.getExtension());
            BufferedInputStream bufferedInputStream = new BufferedInputStream(resourceManager.getResource(identifier).asStream());
            byte[] bs = toByteArray(bufferedInputStream);
            ByteBuffer byteBuffer = BufferUtils.createByteBuffer(bs.length);
            byteBuffer.put(bs);
            ((Buffer)byteBuffer).position(0);
            int i = GLX.createShader(type.getGlType());
            GLX.shaderSource(i, byteBuffer);
            GLX.compileShader(i);
            if (GLX.getShader(i, GLX.GL_COMPILE_STATUS) == 0) {
                String string2 = StringUtils.trim(GLX.getShaderInfoLog(i, 32768));
                ChainedJsonException chainedJsonException = new ChainedJsonException("Couldn't compile " + type.getName() + " program: " + string2);
                chainedJsonException.setFileNameAndFlush(identifier.getPath());
                throw chainedJsonException;
            }

            program = new Program(type, i, string);
            type.getPrograms().put(string, program);
        }

        return program;
    }

    protected static byte[] toByteArray(BufferedInputStream bufferedInputStream) throws IOException {
        try {
            return IOUtils.toByteArray(bufferedInputStream);
        } finally {
            bufferedInputStream.close();
        }
    }

    @Environment(EnvType.CLIENT)
    public enum Type {
        VERTEX("vertex", ".vsh", GLX.GL_VERTEX_SHADER),
        FRAGMENT("fragment", ".fsh", GLX.GL_FRAGMENT_SHADER);

        private final String name;
        private final String extension;
        private final int glType;
        private final Map<String, Program> programs = Maps.newHashMap();

        Type(String string, String string2, int i) {
            this.name = string;
            this.extension = string2;
            this.glType = i;
        }

        public String getName() {
            return this.name;
        }

        protected String getExtension() {
            return this.extension;
        }

        protected int getGlType() {
            return this.glType;
        }

        protected Map<String, Program> getPrograms() {
            return this.programs;
        }
    }
}

