package net.minecraft.client.resource.model;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockModelShaper;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.unmapped.C_74621486;
import net.minecraft.unmapped.C_90464606;

@Environment(EnvType.CLIENT)
public class ModelManager extends C_90464606<ModelBakery> {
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

    protected ModelBakery m_47667734(ResourceManager resourceManager, C_74621486 c_74621486) {
        c_74621486.start();
        ModelBakery modelBakery = new ModelBakery(resourceManager, this.blocksAtlas, c_74621486);
        c_74621486.stop();
        return modelBakery;
    }

    protected void m_70524844(ModelBakery modelBakery, ResourceManager resourceManager, C_74621486 c_74621486) {
        c_74621486.start();
        c_74621486.push("upload");
        modelBakery.m_61511164(c_74621486);
        this.registry = modelBakery.getBakedModels();
        this.missing = this.registry.get(ModelBakery.MISSING);
        c_74621486.swap("cache");
        this.modelShaper.rebuildCache();
        c_74621486.pop();
        c_74621486.stop();
    }
}

