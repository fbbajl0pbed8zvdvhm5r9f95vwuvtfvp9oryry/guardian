package net.minecraft.client.render.shaders;

import com.google.common.collect.Maps;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Effect;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.server.ChainedJsonException;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class Program {
    private final Program.Type type;
    private final String name;
    private final int id;
    private int references;

    private Program(Program.Type type, int i, String string) {
        this.type = type;
        this.id = i;
        this.name = string;
    }

    public void attachToEffect(Effect effect) {
        this.references++;
        GLX.attachShader(effect.getId(), this.id);
    }

    public void close() {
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
            Resource resource = resourceManager.getResource(identifier);
            ByteBuffer byteBuffer = null;

            try {
                byteBuffer = TextureUtil.readResource(resource.asStream());
                int i = byteBuffer.position();
                ((Buffer)byteBuffer).rewind();
                int j = GLX.createShader(type.getGlType());
                String string2 = MemoryUtil.memASCII(byteBuffer, i);
                GLX.shaderSource(j, string2);
                GLX.compileShader(j);
                if (GLX.getShader(j, GLX.GL_COMPILE_STATUS) == 0) {
                    String string3 = StringUtils.trim(GLX.getShaderInfoLog(j, 32768));
                    ChainedJsonException chainedJsonException = new ChainedJsonException("Couldn't compile " + type.getName() + " program: " + string3);
                    chainedJsonException.setFileNameAndFlush(identifier.getPath());
                    throw chainedJsonException;
                }

                program = new Program(type, j, string);
                type.getPrograms().put(string, program);
            } finally {
                IOUtils.closeQuietly(resource);
                if (byteBuffer != null) {
                    MemoryUtil.memFree(byteBuffer);
                }
            }
        }

        return program;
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

        private String getExtension() {
            return this.extension;
        }

        private int getGlType() {
            return this.glType;
        }

        private Map<String, Program> getPrograms() {
            return this.programs;
        }
    }
}

