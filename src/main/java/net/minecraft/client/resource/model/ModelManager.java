package net.minecraft.client.resource.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.manager.ResourceReloadListener;
import net.minecraft.util.registry.Registry;

@Environment(EnvType.CLIENT)
public class ModelManager implements ResourceReloadListener {
    private Registry registry;
    private final TextureAtlas blocksAtlas;
    private BakedModel missing;

    public ModelManager(TextureAtlas var1) {
        this.blocksAtlas = var1;
    }

    @Override
    public void reload(ResourceManager var1) {
        ModelBakery var2 = new ModelBakery(var1, this.blocksAtlas);
        this.registry = var2.getBakedModels();
        this.missing = (BakedModel)this.registry.get(ModelBakery.MISSING);
    }

    public BakedModel getModel(ModelIdentifier var1) {
        if (var1 == null) {
            return this.missing;
        }

        BakedModel var2 = (BakedModel)this.registry.get(var1);
        return var2 == null ? this.missing : var2;
    }

    public BakedModel getMissingModel() {
        return this.missing;
    }

    public TextureAtlas getBlocksAtlas() {
        return this.blocksAtlas;
    }
}

