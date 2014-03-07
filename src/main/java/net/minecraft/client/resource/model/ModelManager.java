package net.minecraft.client.resource.model;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.model.block.BlockModelDefinition;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.manager.ResourceReloadListener;
import net.minecraft.util.registry.MappedRegistry;

@Environment(EnvType.CLIENT)
public class ModelManager implements ResourceReloadListener {
    private MappedRegistry registry = new MappedRegistry();
    private final ModelBakery bakery;

    public ModelManager(ResourceManager var1) {
        this.bakery = new ModelBakery(var1);
    }

    @Override
    public void reload(ResourceManager var1) {
        this.registry = new MappedRegistry();

        for (String var3 : Block.REGISTRY.keySet()) {
            Block var4 = (Block)Block.REGISTRY.get(var3);
            if (var4 == null) {
                throw new IllegalStateException("Missing block: " + var3 + " in registry");
            }

            if (var4.getRenderType() == 43) {
                List var5 = var4.getModelVariants();
                BlockModelDefinition var6 = this.bakery.loadDefinition(var3);

                for (String var8 : var5) {
                    ModelIdentifier var9 = new ModelIdentifier(var3, var8);
                    BakedModel var10 = this.bakery.bakeModel(var6.getVariant(var8));
                    if (var10 != null) {
                        this.registry.put(var9, var10);
                    }
                }
            }
        }

        BlockModelDefinition var11 = this.bakery.loadDefinition("missingno");
        this.registry.put(new ModelIdentifier("missingno"), this.bakery.bakeModel(var11.getVariant("missingno")));
    }

    public BakedModel getModel(ModelIdentifier var1) {
        return (BakedModel)this.registry.get(var1);
    }
}

