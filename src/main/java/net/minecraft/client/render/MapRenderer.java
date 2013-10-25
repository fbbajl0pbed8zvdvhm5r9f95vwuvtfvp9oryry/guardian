package net.minecraft.client.render;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.resource.Identifier;
import net.minecraft.world.map.SavedMapData;

@Environment(EnvType.CLIENT)
public class MapRenderer {
    private static final Identifier MAP_ICONS_LOCATION = new Identifier("textures/map/map_icons.png");
    private final TextureManager textureManager;
    private final Map mapTextures = Maps.newHashMap();

    public MapRenderer(TextureManager var1) {
        this.textureManager = var1;
    }

    public void updateTexture(SavedMapData var1) {
        MapRenderer__Texture.updateTexture(this.getMapTexture(var1));
    }

    public void draw(SavedMapData var1, boolean var2) {
        MapRenderer__Texture.draw(this.getMapTexture(var1), var2);
    }

    private MapRenderer__Texture getMapTexture(SavedMapData var1) {
        MapRenderer__Texture var2 = (MapRenderer__Texture)this.mapTextures.get(var1.id);
        if (var2 == null) {
            var2 = new MapRenderer__Texture(this, var1, null);
            this.mapTextures.put(var1.id, var2);
        }

        return var2;
    }

    public void clearStateTextures() {
        for (MapRenderer__Texture var2 : this.mapTextures.values()) {
            this.textureManager.close(MapRenderer__Texture.getTexture(var2));
        }

        this.mapTextures.clear();
    }
}

