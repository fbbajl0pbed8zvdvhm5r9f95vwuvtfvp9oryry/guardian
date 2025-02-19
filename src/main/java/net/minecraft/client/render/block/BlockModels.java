package net.minecraft.client.render.block;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedModelManager;
import net.minecraft.client.texture.Sprite;

@Environment(EnvType.CLIENT)
public class BlockModels {
    private Map<BlockState, BakedModel> models = Map.of();
    private final BakedModelManager modelManager;

    public BlockModels(BakedModelManager modelManager) {
        this.modelManager = modelManager;
    }

    public Sprite getModelParticleSprite(BlockState state) {
        return this.getModel(state).particleSprite();
    }

    public BakedModel getModel(BlockState state) {
        BakedModel bakedModel = this.models.get(state);
        if (bakedModel == null) {
            bakedModel = this.modelManager.getMissingModel();
        }

        return bakedModel;
    }

    public BakedModelManager getModelManager() {
        return this.modelManager;
    }

    public void setModels(Map<BlockState, BakedModel> models) {
        this.models = models;
    }
}

