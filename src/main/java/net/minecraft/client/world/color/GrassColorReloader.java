package net.minecraft.client.world.color;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.unmapped.C_73237870;
import net.minecraft.unmapped.C_74621486;

@Environment(EnvType.CLIENT)
public class GrassColorReloader implements ResourceReloadListener<int[]> {
    private static final Identifier GRASS_LOCATION = new Identifier("textures/colormap/grass.png");

    @Override
    public CompletableFuture<int[]> m_24588393(ResourceManager resourceManager, C_74621486 c_74621486) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return C_73237870.m_91547354(resourceManager, GRASS_LOCATION);
            } catch (IOException iOException) {
                return null;
            }
        });
    }

    public void m_47332174(ResourceManager resourceManager, int[] is, C_74621486 c_74621486) {
        GrassColors.set(is);
    }
}

