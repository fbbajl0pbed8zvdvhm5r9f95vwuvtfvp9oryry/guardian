package net.minecraft.unmapped;

import com.google.common.collect.Iterables;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.entity.decoration.Motive;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.util.registry.Registry;

@Environment(EnvType.CLIENT)
public class C_7884982 implements ResourceReloadListener {
    private static final Identifier f_2617881 = new Identifier("back");
    private final TextureAtlas f_4054608 = new TextureAtlas("textures/painting");

    public C_7884982(TextureManager textureManager) {
        textureManager.register(TextureAtlas.f_2300071, this.f_4054608);
    }

    @Override
    public CompletableFuture<Void> m_4229852(
        ResourceReloadListener.C_4125937 c_4125937,
        ResourceManager resourceManager,
        C_5142493 c_5142493,
        C_5142493 c_51424932,
        Executor executor,
        Executor executor2
    ) {
        return CompletableFuture.<TextureAtlas.C_5897828>supplyAsync(
                () -> {
                    c_5142493.start();
                    c_5142493.push("paintings_stitching");
                    TextureAtlas.C_5897828 c_5897828 = this.f_4054608
                        .m_7090936(resourceManager, Iterables.concat(Registry.MOTIVE.keySet(), Collections.singleton(f_2617881)), c_5142493);
                    c_5142493.pop();
                    c_5142493.stop();
                    return c_5897828;
                },
                executor
            )
            .thenCompose(c_4125937::m_1060725)
            .thenAcceptAsync(c_5897828 -> {
                c_51424932.start();
                c_51424932.push("paintings_upload");
                this.f_4054608.m_3299210(c_5897828);
                c_51424932.pop();
                c_51424932.stop();
            }, executor2);
    }

    public TextureAtlasSprite m_7800145(Motive motive) {
        return this.f_4054608.getSprite(Registry.MOTIVE.getKey(motive));
    }

    public TextureAtlasSprite m_5913155() {
        return this.f_4054608.getSprite(f_2617881);
    }
}

