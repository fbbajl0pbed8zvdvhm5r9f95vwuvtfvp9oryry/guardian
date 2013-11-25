package net.minecraft.client.render.shaders;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GLX;

@Environment(EnvType.CLIENT)
public enum Program__Type {
    VERTEX("vertex", ".vsh", GLX.GL_VERTEX_SHADER),
    FRAGMENT("fragment", ".fsh", GLX.GL_FRAGMENT_SHADER);

    private final String name;
    private final String extension;
    private final int glType;
    private final Map programs = Maps.newHashMap();

    Program__Type(String var3, String var4, int var5) {
        this.name = var3;
        this.extension = var4;
        this.glType = var5;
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

    protected Map getPrograms() {
        return this.programs;
    }
}

