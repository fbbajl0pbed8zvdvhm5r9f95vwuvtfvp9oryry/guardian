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
public class C_52526630 implements ResourceReloadListener {
    private static final Identifier f_45146120 = new Identifier("back");
    private final TextureAtlas f_14516523 = new TextureAtlas("textures/painting");

    public C_52526630(TextureManager textureManager) {
        textureManager.register(TextureAtlas.f_54509511, this.f_14516523);
    }

    @Override
    public CompletableFuture<Void> m_24588393(
        ResourceReloadListener.C_61012229 c_61012229,
        ResourceManager resourceManager,
        C_74621486 c_74621486,
        C_74621486 c_746214862,
        Executor executor,
        Executor executor2
    ) {
        return CompletableFuture.<TextureAtlas.C_59162852>supplyAsync(
                () -> {
                    c_74621486.start();
                    c_74621486.push("paintings_stitching");
                    TextureAtlas.C_59162852 c_59162852 = this.f_14516523
                        .m_29655603(resourceManager, Iterables.concat(Registry.MOTIVE.keySet(), Collections.singleton(f_45146120)), c_74621486);
                    c_74621486.pop();
                    c_74621486.stop();
                    return c_59162852;
                },
                executor
            )
            .thenCompose(c_61012229::m_66684198)
            .thenAcceptAsync(c_59162852 -> {
                c_746214862.start();
                c_746214862.push("paintings_upload");
                this.f_14516523.m_70235832(c_59162852);
                c_746214862.pop();
                c_746214862.stop();
            }, executor2);
    }

    public TextureAtlasSprite m_61574738(Motive motive) {
        return this.f_14516523.getSprite(Registry.MOTIVE.getKey(motive));
    }

    public TextureAtlasSprite m_63092098() {
        return this.f_14516523.getSprite(f_45146120);
    }
}

