package net.minecraft.client.render.model.block;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum BlockModelElementType {
    CUBE(6, "cube"),
    PLANE(1, "plane");

    private final int faceCount;
    private final String key;
    private static final Map BY_KEY = Maps.newHashMap();

    BlockModelElementType(int var3, String var4) {
        this.faceCount = var3;
        this.key = var4;
    }

    public int getFaceCount() {
        return this.faceCount;
    }

    public String getKey() {
        return this.key;
    }

    public static BlockModelElementType byKey(String var0) {
        return (BlockModelElementType)BY_KEY.get(var0.toLowerCase());
    }

    static {
        for (BlockModelElementType var3 : values()) {
            BY_KEY.put(var3.getKey(), var3);
        }
    }
}

