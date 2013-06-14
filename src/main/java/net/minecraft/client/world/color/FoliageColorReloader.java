package net.minecraft.client.world.color;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.manager.ResourceReloadListener;

@Environment(EnvType.CLIENT)
public class FoliageColorReloader implements ResourceReloadListener {
    private static final Identifier FOLIAGE_LOCATION = new Identifier("textures/colormap/foliage.png");

    @Override
    public void reload(ResourceManager var1) {
        try {
            FoliageColors.set(TextureUtil.getPixels(var1, FOLIAGE_LOCATION));
        } catch (IOException var3) {
        }
    }
}

