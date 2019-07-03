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
import net.minecraft.unmapped.C_74621486;
import net.minecraft.unmapped.C_90464606;

@Environment(EnvType.CLIENT)
public class ModelManager extends C_90464606<ModelBakery> {
    private Map<Identifier, BakedModel> registry;
    private final TextureAtlas blocksAtlas;
    private final BlockModelShaper modelShaper;
    private final BlockColors f_38054462;
    private BakedModel missing;
    private Object2IntMap<BlockState> f_85194896;

    public ModelManager(TextureAtlas textureAtlas, BlockColors blockColors) {
        this.blocksAtlas = textureAtlas;
        this.f_38054462 = blockColors;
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
        ModelBakery modelBakery = new ModelBakery(resourceManager, this.blocksAtlas, this.f_38054462, c_74621486);
        c_74621486.stop();
        return modelBakery;
    }

    protected void m_70524844(ModelBakery modelBakery, ResourceManager resourceManager, C_74621486 c_74621486) {
        c_74621486.start();
        c_74621486.push("upload");
        modelBakery.m_61511164(c_74621486);
        this.registry = modelBakery.getBakedModels();
        this.f_85194896 = modelBakery.m_55213009();
        this.missing = this.registry.get(ModelBakery.MISSING);
        c_74621486.swap("cache");
        this.modelShaper.rebuildCache();
        c_74621486.pop();
        c_74621486.stop();
    }

    public boolean m_27309542(BlockState blockState, BlockState blockState2) {
        if (blockState == blockState2) {
            return false;
        }

        int i = this.f_85194896.getInt(blockState);
        if (i != -1) {
            int j = this.f_85194896.getInt(blockState2);
            if (i == j) {
                FluidState fluidState = blockState.getFluidState();
                FluidState fluidState2 = blockState2.getFluidState();
                return fluidState != fluidState2;
            }
        }

        return true;
    }
}

