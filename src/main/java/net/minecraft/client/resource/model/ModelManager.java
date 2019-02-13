package net.minecraft.client.resource.model;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockModelShaper;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.unmapped.C_74621486;

@Environment(EnvType.CLIENT)
public class ModelManager implements ResourceReloadListener {
    private Map<Identifier, BakedModel> registry;
    private final TextureAtlas blocksAtlas;
    private final BlockModelShaper modelShaper;
    private BakedModel missing;

    public ModelManager(TextureAtlas textureAtlas) {
        this.blocksAtlas = textureAtlas;
        this.modelShaper = new BlockModelShaper(this);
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
        return CompletableFuture.<ModelBakery>supplyAsync(() -> {
            c_74621486.start();
            ModelBakery modelBakery = new ModelBakery(resourceManager, this.blocksAtlas, c_74621486);
            c_74621486.stop();
            return modelBakery;
        }, executor).thenCompose(c_61012229::m_66684198).thenAcceptAsync(modelBakery -> {
            c_746214862.start();
            c_746214862.push("upload");
            modelBakery.m_61511164(c_746214862);
            this.registry = modelBakery.getBakedModels();
            this.missing = this.registry.get(ModelBakery.MISSING);
            c_746214862.swap("cache");
            this.modelShaper.rebuildCache();
            c_746214862.pop();
            c_746214862.stop();
        }, executor2);
    }

    public BakedModel getModel(ModelIdentifier modelIdentifier) {
        return this.registry.getOrDefault(modelIdentifier, this.missing);
    }

    public BakedModel getMissingModel() {
        return this.missing;
    }

    public BlockModelShaper getModelShaper() {
        return this.modelShaper;
    }
}

