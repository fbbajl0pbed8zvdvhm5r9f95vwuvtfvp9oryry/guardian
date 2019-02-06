package net.minecraft.client.resource.model;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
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
public class ModelManager implements ResourceReloadListener<ModelBakery> {
    private Map<Identifier, BakedModel> registry;
    private final TextureAtlas blocksAtlas;
    private final BlockModelShaper modelShaper;
    private BakedModel missing;

    public ModelManager(TextureAtlas textureAtlas) {
        this.blocksAtlas = textureAtlas;
        this.modelShaper = new BlockModelShaper(this);
    }

    @Override
    public CompletableFuture<ModelBakery> m_4229852(ResourceManager resourceManager, C_5142493 c_5142493) {
        return CompletableFuture.supplyAsync(() -> {
            c_5142493.start();
            ModelBakery modelBakery = new ModelBakery(resourceManager, this.blocksAtlas, c_5142493);
            c_5142493.stop();
            return modelBakery;
        });
    }

    public void m_1532676(ResourceManager resourceManager, ModelBakery modelBakery, C_5142493 c_5142493) {
        c_5142493.start();
        c_5142493.push("upload");
        modelBakery.m_3441203(c_5142493);
        this.registry = modelBakery.getBakedModels();
        this.missing = this.registry.get(ModelBakery.MISSING);
        c_5142493.swap("cache");
        this.modelShaper.rebuildCache();
        c_5142493.pop();
        c_5142493.stop();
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

