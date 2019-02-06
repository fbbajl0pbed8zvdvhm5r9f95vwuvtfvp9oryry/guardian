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
public class FoliageColorReloader implements ResourceReloadListener<int[]> {
    private static final Identifier FOLIAGE_LOCATION = new Identifier("textures/colormap/foliage.png");

    @Override
    public CompletableFuture<int[]> m_24588393(ResourceManager resourceManager, C_74621486 c_74621486) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return C_73237870.m_91547354(resourceManager, FOLIAGE_LOCATION);
            } catch (IOException iOException) {
                return null;
            }
        });
    }

    public void m_71810628(ResourceManager resourceManager, int[] is, C_74621486 c_74621486) {
        FoliageColors.set(is);
    }
}

