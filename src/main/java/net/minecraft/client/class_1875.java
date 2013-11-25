package net.minecraft.client;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.GLX;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum class_1875 {
    VERTEX("vertex", ".vsh", GLX.vertexShader),
    FRAGMENT("fragment", ".fsh", GLX.fragmentShader);

    private final String field_8063;
    private final String field_8064;
    private final int field_8065;
    private final Map field_8066 = Maps.newHashMap();

    class_1875(String var3, String var4, int var5) {
        this.field_8063 = var3;
        this.field_8064 = var4;
        this.field_8065 = var5;
    }

    public String method_6966() {
        return this.field_8063;
    }

    protected String method_6967() {
        return this.field_8064;
    }

    protected int method_6968() {
        return this.field_8065;
    }

    protected Map method_6969() {
        return this.field_8066;
    }
}

