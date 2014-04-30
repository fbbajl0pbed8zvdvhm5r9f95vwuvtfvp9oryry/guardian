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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ModelManager implements ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private MappedRegistry registry;

    @Override
    public void reload(ResourceManager var1) {
        this.registry = new MappedRegistry();
        ModelBakery var2 = new ModelBakery(var1);

        for (String var4 : Block.REGISTRY.keySet()) {
            Block var5 = (Block)Block.REGISTRY.get(var4);
            if (var5 == null) {
                throw new IllegalStateException("Missing block: " + var4 + " in registry");
            }

            if (var5.getRenderType() == 3) {
                List var6 = var5.getModelVariants();
                BlockModelDefinition var7 = var2.loadDefinition(var4);

                for (String var9 : var6) {
                    ModelIdentifier var10 = new ModelIdentifier(var4, var9);

                    try {
                        BakedModel var11 = var2.bakeModel(var7.getVariant(var9));
                        if (var11 != null) {
                            this.registry.put(var10, var11);
                        }
                    } catch (RuntimeException var12) {
                        LOGGER.info("Unable to model variant load: " + var10.toString(), var12);
                    }
                }
            }
        }

        BlockModelDefinition var13 = var2.parseDefinition("missingno", "{ \"variants\": { \"missingno\": { \"model\": \"missingno\" }}}");
        this.registry
            .put(
                new ModelIdentifier("missingno"),
                var2.bakeModel(
                    var13.getVariant("missingno"),
                    "{ \"elements\": [ { \"type\": \"cube\", \"from\": [ 0, 0, 0 ], \"to\": [ 16, 16, 16 ], \"faceData\": { \"down\": { \"uv\": [ 0, 0, 16, 16 ], \"textureFacing\": \"down\" }, \"up\": { \"uv\": [ 0, 0, 16, 16 ], \"textureFacing\": \"up\" }, \"north\": { \"uv\": [ 0, 0, 16, 16 ], \"textureFacing\": \"north\" }, \"south\": { \"uv\": [ 0, 0, 16, 16 ], \"textureFacing\": \"south\" }, \"west\": { \"uv\": [ 0, 0, 16, 16 ], \"textureFacing\": \"west\" }, \"east\": { \"uv\": [ 0, 0, 16, 16 ], \"textureFacing\": \"east\" }}}]}"
                )
            );
    }

    public BakedModel getModel(ModelIdentifier var1) {
        return (BakedModel)this.registry.get(var1);
    }
}

