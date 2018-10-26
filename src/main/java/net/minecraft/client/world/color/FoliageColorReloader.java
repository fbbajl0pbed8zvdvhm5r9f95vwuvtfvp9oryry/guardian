package net.minecraft.client.world.color;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.system.TextureUtil;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;

@Environment(EnvType.CLIENT)
public class FoliageColorReloader implements ResourceReloadListener {
    private static final Identifier FOLIAGE_LOCATION = new Identifier("textures/colormap/foliage.png");

    @Override
    public void reload(ResourceManager resourceManager) {
        try {
            FoliageColors.set(TextureUtil.m_20280302(resourceManager, FOLIAGE_LOCATION));
        } catch (IOException var3) {
        }
    }
}

