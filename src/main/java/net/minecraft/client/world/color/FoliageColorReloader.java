package net.minecraft.client.world.color;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.unmapped.C_1222501;
import net.minecraft.unmapped.C_5142493;

@Environment(EnvType.CLIENT)
public class FoliageColorReloader implements ResourceReloadListener<int[]> {
    private static final Identifier FOLIAGE_LOCATION = new Identifier("textures/colormap/foliage.png");

    @Override
    public CompletableFuture<int[]> m_4229852(ResourceManager resourceManager, C_5142493 c_5142493) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return C_1222501.m_2934975(resourceManager, FOLIAGE_LOCATION);
            } catch (IOException iOException) {
                return null;
            }
        });
    }

    public void m_1532676(ResourceManager resourceManager, int[] is, C_5142493 c_5142493) {
        FoliageColors.set(is);
    }
}

