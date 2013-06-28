package net.minecraft.resource;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.color.world.FoliageColors;
import net.minecraft.client.texture.TextureUtil;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class FoliageColorResourceReloadListener implements ResourceReloadListener {
    private static final Identifier FOLIAGE_TEXTURE = new Identifier("textures/colormap/foliage.png");

    @Override
    public void reload(ResourceManager var1) {
        try {
            FoliageColors.setColorMap(TextureUtil.toPixels(var1, FOLIAGE_TEXTURE));
        } catch (IOException var3) {
        }
    }
}

