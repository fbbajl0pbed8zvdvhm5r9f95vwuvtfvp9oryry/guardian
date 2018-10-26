package net.minecraft.client.render.shaders;

import com.google.common.collect.Maps;
import java.io.IOException;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Effect;
import net.minecraft.client.renderer.system.GLX;
import net.minecraft.client.renderer.system.TextureUtil;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.server.ChainedJsonException;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;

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
        GLX.glAttachShader(effect.getId(), this.id);
    }

    public void close() {
        this.references--;
        if (this.references <= 0) {
            GLX.glDeleteShader(this.id);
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

            try {
                String string2 = TextureUtil.readResourceAsString(resource.asStream());
                if (string2 == null) {
                    throw new IOException("Could not load program " + type.getName());
                }

                int i = GLX.glCreateShader(type.getGlType());
                GLX.glShaderSource(i, string2);
                GLX.glCompileShader(i);
                if (GLX.glGetShaderi(i, GLX.GL_COMPILE_STATUS) == 0) {
                    String string3 = StringUtils.trim(GLX.glGetShaderInfoLog(i, 32768));
                    ChainedJsonException chainedJsonException = new ChainedJsonException("Couldn't compile " + type.getName() + " program: " + string3);
                    chainedJsonException.setFileNameAndFlush(identifier.getPath());
                    throw chainedJsonException;
                }

                program = new Program(type, i, string);
                type.getPrograms().put(string, program);
            } finally {
                IOUtils.closeQuietly(resource);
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

