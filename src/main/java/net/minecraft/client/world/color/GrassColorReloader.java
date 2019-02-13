package net.minecraft.client.world.color;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.unmapped.C_73237870;
import net.minecraft.unmapped.C_74621486;

@Environment(EnvType.CLIENT)
public class GrassColorReloader implements ResourceReloadListener {
    private static final Identifier GRASS_LOCATION = new Identifier("textures/colormap/grass.png");

    @Override
    public CompletableFuture<Void> m_24588393(
        ResourceReloadListener.C_61012229 c_61012229,
        ResourceManager resourceManager,
        C_74621486 c_74621486,
        C_74621486 c_746214862,
        Executor executor,
        Executor executor2
    ) {
        return CompletableFuture.<int[]>supplyAsync(() -> {
            try {
                return C_73237870.m_91547354(resourceManager, GRASS_LOCATION);
            } catch (IOException iOException) {
                return null;
            }
        }, executor).thenCompose(c_61012229::m_66684198).thenAcceptAsync(GrassColors::set, executor2);
    }
}

