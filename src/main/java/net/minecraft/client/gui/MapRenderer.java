package net.minecraft.client.gui;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1800;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.item.map.MapState;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class MapRenderer {
    private static final Identifier MAP_ICONS_TEXTURE = new Identifier("textures/map/map_icons.png");
    private final TextureManager textureManager;
    private final Map mapTextures = Maps.newHashMap();

    public MapRenderer(TextureManager var1) {
        this.textureManager = var1;
    }

    public void updateTexture(MapState var1) {
        class_1800.method_6683(this.method_6681(var1));
    }

    public void draw(MapState var1, boolean var2) {
        class_1800.method_6684(this.method_6681(var1), var2);
    }

    private class_1800 method_6681(MapState var1) {
        class_1800 var2 = (class_1800)this.mapTextures.get(var1.id);
        if (var2 == null) {
            var2 = new class_1800(this, var1, null);
            this.mapTextures.put(var1.id, var2);
        }

        return var2;
    }

    public void clearStateTextures() {
        for (class_1800 var2 : this.mapTextures.values()) {
            this.textureManager.close(class_1800.method_6686(var2));
        }

        this.mapTextures.clear();
    }
}

