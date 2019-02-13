package net.minecraft.client.world.color;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.unmapped.C_1222501;
import net.minecraft.unmapped.C_5142493;

@Environment(EnvType.CLIENT)
public class FoliageColorReloader implements ResourceReloadListener {
    private static final Identifier FOLIAGE_LOCATION = new Identifier("textures/colormap/foliage.png");

    @Override
    public CompletableFuture<Void> m_4229852(
        ResourceReloadListener.C_4125937 c_4125937,
        ResourceManager resourceManager,
        C_5142493 c_5142493,
        C_5142493 c_51424932,
        Executor executor,
        Executor executor2
    ) {
        return CompletableFuture.<int[]>supplyAsync(() -> {
            try {
                return C_1222501.m_2934975(resourceManager, FOLIAGE_LOCATION);
            } catch (IOException iOException) {
                return null;
            }
        }, executor).thenCompose(c_4125937::m_1060725).thenAcceptAsync(FoliageColors::set, executor2);
    }
}

