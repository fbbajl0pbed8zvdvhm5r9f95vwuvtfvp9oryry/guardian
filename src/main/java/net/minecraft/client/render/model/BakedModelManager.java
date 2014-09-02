package net.minecraft.client.render.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockModelShapes;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceReloadListener;
import net.minecraft.util.registry.Registry;

@Environment(EnvType.CLIENT)
public class BakedModelManager implements ResourceReloadListener {
    private Registry bakedModels;
    private final SpriteAtlasTexture atlas;
    private final BlockModelShapes shapes;
    private BakedModel bakedModel;

    public BakedModelManager(SpriteAtlasTexture var1) {
        this.atlas = var1;
        this.shapes = new BlockModelShapes(this);
    }

    @Override
    public void reload(ResourceManager var1) {
        ModelLoader var2 = new ModelLoader(var1, this.atlas, this.shapes);
        this.bakedModels = var2.method_10383();
        this.bakedModel = (BakedModel)this.bakedModels.get(ModelLoader.MISSING_ID);
        this.shapes.reload();
    }

    public BakedModel getByIdentifier(ModelIdentifier var1) {
        if (var1 == null) {
            return this.bakedModel;
        }

        BakedModel var2 = (BakedModel)this.bakedModels.get(var1);
        return var2 == null ? this.bakedModel : var2;
    }

    public BakedModel getBakedModel() {
        return this.bakedModel;
    }

    public SpriteAtlasTexture getAtlas() {
        return this.atlas;
    }

    public BlockModelShapes getModelShapes() {
        return this.shapes;
    }
}

