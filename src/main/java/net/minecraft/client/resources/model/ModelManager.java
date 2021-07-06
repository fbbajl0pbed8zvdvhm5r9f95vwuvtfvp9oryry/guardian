package net.minecraft.client.resources.model;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.texture.AtlasSet;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

@Environment(EnvType.CLIENT)
public class ModelManager extends SimplePreparableReloadListener<ModelBakery> implements AutoCloseable {
    private Map<ResourceLocation, BakedModel> bakedRegistry;
    @Nullable
    private AtlasSet atlases;
    private final BlockModelShaper blockModelShaper;
    private final TextureManager textureManager;
    private final BlockColors blockColors;
    private int maxMipmapLevels;
    private BakedModel missingModel;
    private Object2IntMap<BlockState> modelGroups;

    public ModelManager(TextureManager textureManager, BlockColors blockColors, int maxMipmapLevels) {
        this.textureManager = textureManager;
        this.blockColors = blockColors;
        this.maxMipmapLevels = maxMipmapLevels;
        this.blockModelShaper = new BlockModelShaper(this);
    }

    public BakedModel getModel(ModelResourceLocation modelLocation) {
        return this.bakedRegistry.getOrDefault(modelLocation, this.missingModel);
    }

    public BakedModel getMissingModel() {
        return this.missingModel;
    }

    public BlockModelShaper getBlockModelShaper() {
        return this.blockModelShaper;
    }

    /**
     * Performs any reloading that can be done off-thread, such as file IO
     */
    protected ModelBakery prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        profiler.startTick();
        ModelBakery modelBakery = new ModelBakery(resourceManager, this.blockColors, profiler, this.maxMipmapLevels);
        profiler.endTick();
        return modelBakery;
    }

    protected void apply(ModelBakery object, ResourceManager resourceManager, ProfilerFiller profiler) {
        profiler.startTick();
        profiler.push("upload");
        if (this.atlases != null) {
            this.atlases.close();
        }

        this.atlases = object.uploadTextures(this.textureManager, profiler);
        this.bakedRegistry = object.getBakedTopLevelModels();
        this.modelGroups = object.getModelGroups();
        this.missingModel = this.bakedRegistry.get(ModelBakery.MISSING_MODEL_LOCATION);
        profiler.popPush("cache");
        this.blockModelShaper.rebuildCache();
        profiler.pop();
        profiler.endTick();
    }

    public boolean requiresRender(BlockState oldState, BlockState newState) {
        if (oldState == newState) {
            return false;
        }

        int i = this.modelGroups.getInt(oldState);
        if (i != -1) {
            int j = this.modelGroups.getInt(newState);
            if (i == j) {
                FluidState fluidState = oldState.getFluidState();
                FluidState fluidState2 = newState.getFluidState();
                return fluidState != fluidState2;
            }
        }

        return true;
    }

    public TextureAtlas getAtlas(ResourceLocation location) {
        return this.atlases.getAtlas(location);
    }

    @Override
    public void close() {
        if (this.atlases != null) {
            this.atlases.close();
        }
    }

    public void updateMaxMipLevel(int level) {
        this.maxMipmapLevels = level;
    }
}

