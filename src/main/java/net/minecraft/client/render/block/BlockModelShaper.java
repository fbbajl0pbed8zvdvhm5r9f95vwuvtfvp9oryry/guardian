package net.minecraft.client.render.block;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.BlockModelProvider;
import net.minecraft.client.resource.model.ModelManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
public class BlockModelShaper {
    private final Map models = Maps.newHashMap();
    private final Map modelCache = Maps.newHashMap();
    private final Map providers = Maps.newHashMap();
    private final ModelManager manager;

    public BlockModelShaper(ModelManager var1) {
        this.manager = var1;
    }

    public BakedModel getModel(Block var1, int var2) {
        BakedModel var3 = (BakedModel)this.modelCache.get(this.getReference(var1, var2));
        if (var3 == null) {
            var3 = (BakedModel)this.models.get(this.getReference(var1, var2));
            if (var3 == null) {
                var3 = this.manager.getModel(new ModelIdentifier(Block.REGISTRY.getKey(var1), "inventory"));
            }
        }

        return var3;
    }

    public BakedModel getModel(Block var1, int var2, WorldView var3, BlockPos var4) {
        BakedModel var5 = (BakedModel)this.models.get(this.getReference(var1, var2));
        if (var5 == null && var3 != null && var4 != null) {
            BlockModelProvider var6 = (BlockModelProvider)this.providers.get(var1);
            if (var6 != null) {
                var5 = this.manager.getModel(var6.provide(var3, var4));
            }
        }

        return var5;
    }

    private int getReference(Block var1, int var2) {
        return Block.getId(var1) << 4 | var2;
    }

    public void register(Block var1, int var2, ModelIdentifier var3) {
        this.models.put(this.getReference(var1, var2), this.manager.getModel(var3));
    }

    public void register(Block var1, ModelIdentifier var2) {
        this.modelCache.put(this.getReference(var1, 0), this.manager.getModel(var2));
    }

    public void register(Block var1, BlockModelProvider var2) {
        this.providers.put(var1, var2);
    }

    public ModelManager getManager() {
        return this.manager;
    }
}

