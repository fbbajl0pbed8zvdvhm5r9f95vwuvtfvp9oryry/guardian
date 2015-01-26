package net.minecraft.client.resource.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockModelShaper;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.manager.ResourceReloadListener;
import net.minecraft.util.registry.Registry;

@Environment(EnvType.CLIENT)
public class ModelManager implements ResourceReloadListener {
    private Registry<ModelIdentifier, BakedModel> registry;
    private final TextureAtlas blocksAtlas;
    private final BlockModelShaper modelShaper;
    private BakedModel missing;

    public ModelManager(TextureAtlas textureAtlas) {
        this.blocksAtlas = textureAtlas;
        this.modelShaper = new BlockModelShaper(this);
    }

    @Override
    public void reload(ResourceManager resourceManager) {
        ModelBakery modelBakery = new ModelBakery(resourceManager, this.blocksAtlas, this.modelShaper);
        this.registry = modelBakery.getBakedModels();
        this.missing = this.registry.get(ModelBakery.MISSING);
        this.modelShaper.rebuildCache();
    }

    public BakedModel getModel(ModelIdentifier modelIdentifier) {
        if (modelIdentifier == null) {
            return this.missing;
        }

        BakedModel bakedModel = this.registry.get(modelIdentifier);
        return bakedModel == null ? this.missing : bakedModel;
    }

    public BakedModel getMissingModel() {
        return this.missing;
    }

    public TextureAtlas getBlocksAtlas() {
        return this.blocksAtlas;
    }

    public BlockModelShaper getModelShaper() {
        return this.modelShaper;
    }
}

