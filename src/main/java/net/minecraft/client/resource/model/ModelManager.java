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
import net.minecraft.unmapped.C_5142493;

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
    public CompletableFuture<Void> m_4229852(
        ResourceReloadListener.C_4125937 c_4125937,
        ResourceManager resourceManager,
        C_5142493 c_5142493,
        C_5142493 c_51424932,
        Executor executor,
        Executor executor2
    ) {
        return CompletableFuture.<ModelBakery>supplyAsync(() -> {
            c_5142493.start();
            ModelBakery modelBakery = new ModelBakery(resourceManager, this.blocksAtlas, c_5142493);
            c_5142493.stop();
            return modelBakery;
        }, executor).thenCompose(c_4125937::m_1060725).thenAcceptAsync(modelBakery -> {
            c_51424932.start();
            c_51424932.push("upload");
            modelBakery.m_3441203(c_51424932);
            this.registry = modelBakery.getBakedModels();
            this.missing = this.registry.get(ModelBakery.MISSING);
            c_51424932.swap("cache");
            this.modelShaper.rebuildCache();
            c_51424932.pop();
            c_51424932.stop();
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

