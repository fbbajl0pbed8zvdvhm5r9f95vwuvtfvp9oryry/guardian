package net.minecraft.client.resource.model;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockModelShaper;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.unmapped.C_0318732;
import net.minecraft.unmapped.C_5142493;

@Environment(EnvType.CLIENT)
public class ModelManager extends C_0318732<ModelBakery> {
    private Map<Identifier, BakedModel> registry;
    private final TextureAtlas blocksAtlas;
    private final BlockModelShaper modelShaper;
    private BakedModel missing;

    public ModelManager(TextureAtlas textureAtlas) {
        this.blocksAtlas = textureAtlas;
        this.modelShaper = new BlockModelShaper(this);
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

    protected ModelBakery m_5568442(ResourceManager resourceManager, C_5142493 c_5142493) {
        c_5142493.start();
        ModelBakery modelBakery = new ModelBakery(resourceManager, this.blocksAtlas, c_5142493);
        c_5142493.stop();
        return modelBakery;
    }

    protected void m_0692734(ModelBakery modelBakery, ResourceManager resourceManager, C_5142493 c_5142493) {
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
}

