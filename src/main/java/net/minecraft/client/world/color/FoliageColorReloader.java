package net.minecraft.client.world.color;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.unmapped.C_73237870;

@Environment(EnvType.CLIENT)
public class FoliageColorReloader implements ResourceReloadListener {
    private static final Identifier FOLIAGE_LOCATION = new Identifier("textures/colormap/foliage.png");

    @Override
    public void reload(ResourceManager resourceManager) {
        try {
            FoliageColors.set(C_73237870.m_91547354(resourceManager, FOLIAGE_LOCATION));
        } catch (IOException var3) {
        }
    }
}

