package net.minecraft.client.resource.model;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockModelShaper;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.world.color.BlockColors;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.unmapped.C_0318732;
import net.minecraft.unmapped.C_5142493;

@Environment(EnvType.CLIENT)
public class ModelManager extends C_0318732<ModelBakery> {
    private Map<Identifier, BakedModel> registry;
    private final TextureAtlas blocksAtlas;
    private final BlockModelShaper modelShaper;
    private final BlockColors f_5978252;
    private BakedModel missing;
    private Object2IntMap<BlockState> f_5434565;

    public ModelManager(TextureAtlas textureAtlas, BlockColors blockColors) {
        this.blocksAtlas = textureAtlas;
        this.f_5978252 = blockColors;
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
        ModelBakery modelBakery = new ModelBakery(resourceManager, this.blocksAtlas, this.f_5978252, c_5142493);
        c_5142493.stop();
        return modelBakery;
    }

    protected void m_0692734(ModelBakery modelBakery, ResourceManager resourceManager, C_5142493 c_5142493) {
        c_5142493.start();
        c_5142493.push("upload");
        modelBakery.m_3441203(c_5142493);
        this.registry = modelBakery.getBakedModels();
        this.f_5434565 = modelBakery.m_7416683();
        this.missing = this.registry.get(ModelBakery.MISSING);
        c_5142493.swap("cache");
        this.modelShaper.rebuildCache();
        c_5142493.pop();
        c_5142493.stop();
    }

    public boolean m_1370903(BlockState blockState, BlockState blockState2) {
        if (blockState == blockState2) {
            return false;
        }

        int i = this.f_5434565.getInt(blockState);
        if (i != -1) {
            int j = this.f_5434565.getInt(blockState2);
            if (i == j) {
                FluidState fluidState = blockState.getFluidState();
                FluidState fluidState2 = blockState2.getFluidState();
                return fluidState != fluidState2;
            }
        }

        return true;
    }
}

