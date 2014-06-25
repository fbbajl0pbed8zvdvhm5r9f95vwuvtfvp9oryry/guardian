package net.minecraft.client.render.block;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.texture.TextureAtlasSprite;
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

    public TextureAtlasSprite getParticleIcon(Block var1, int var2) {
        BakedModel var3 = this.getModel(var1, var2, null, null);
        if (var3 == null || var3 == this.manager.getMissingModel()) {
            BlockModelProvider var4 = (BlockModelProvider)this.providers.get(var1);
            if (var4 == null) {
                if (var1 == Blocks.WALL_SIGN || var1 == Blocks.STANDING_SIGN || var1 == Blocks.CHEST || var1 == Blocks.TRAPPED_CHEST) {
                    return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/planks_oak");
                }

                if (var1 == Blocks.ENDER_CHEST) {
                    return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/obsidian");
                }

                if (var1 == Blocks.FLOWING_LAVA || var1 == Blocks.LAVA) {
                    return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/lava_still");
                }

                if (var1 == Blocks.FLOWING_WATER || var1 == Blocks.WATER) {
                    return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/water_still");
                }

                if (var1 == Blocks.SKULL) {
                    return this.manager.getBlocksAtlas().getSprite("minecraft:blocks/soul_sand");
                }

                if (var1 == Blocks.BARRIER) {
                    return this.manager.getBlocksAtlas().getSprite("minecraft:items/barrier");
                }

                var3 = this.manager.getMissingModel();
            } else {
                var3 = this.manager.getModel(var4.provide(var2));
            }
        }

        return var3.getParticleIcon();
    }

    public BakedModel getModel(Block var1, int var2, WorldView var3, BlockPos var4) {
        BakedModel var5 = (BakedModel)this.modelCache.get(this.getReference(var1, var2));
        if (var5 == null && var3 != null && var4 != null) {
            BlockModelProvider var7 = (BlockModelProvider)this.providers.get(var1);
            if (var7 != null) {
                var5 = this.manager.getModel(var7.provide(var3, var4));
            }
        } else if (var3 == null || var4 == null) {
            BlockModelProvider var6 = (BlockModelProvider)this.providers.get(var1);
            if (var6 != null) {
                var5 = this.manager.getModel(var6.provide(var2));
            }
        }

        if (var5 == null) {
            var5 = this.manager.getMissingModel();
        }

        return var5;
    }

    private int getReference(Block var1, int var2) {
        return Block.getId(var1) << 4 | var2;
    }

    public void register(Block var1, int var2, ModelIdentifier var3) {
        this.models.put(this.getReference(var1, var2), var3);
        this.modelCache.put(this.getReference(var1, var2), this.manager.getModel(var3));
    }

    public void register(Block var1, BlockModelProvider var2) {
        this.providers.put(var1, var2);
    }

    public ModelManager getManager() {
        return this.manager;
    }

    public void rebuildCache() {
        this.modelCache.clear();

        for (Entry var2 : this.models.entrySet()) {
            this.modelCache.put(var2.getKey(), this.manager.getModel((ModelIdentifier)var2.getValue()));
        }
    }
}

