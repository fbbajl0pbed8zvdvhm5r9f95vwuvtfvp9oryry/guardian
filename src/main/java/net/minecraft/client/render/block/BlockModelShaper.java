package net.minecraft.client.render.block;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.ModelManager;
import net.minecraft.resource.Identifier;
import net.minecraft.state.property.Property;
import net.minecraft.util.registry.Registry;

@Environment(EnvType.CLIENT)
public class BlockModelShaper {
    private final Map<BlockState, BakedModel> modelCache = Maps.newIdentityHashMap();
    private final ModelManager manager;

    public BlockModelShaper(ModelManager modelManager) {
        this.manager = modelManager;
    }

    public TextureAtlasSprite getParticleIcon(BlockState blockState) {
        return this.getModel(blockState).getParticleIcon();
    }

    public BakedModel getModel(BlockState blockState) {
        BakedModel bakedModel = this.modelCache.get(blockState);
        if (bakedModel == null) {
            bakedModel = this.manager.getMissingModel();
        }

        return bakedModel;
    }

    public ModelManager getManager() {
        return this.manager;
    }

    public void rebuildCache() {
        this.modelCache.clear();

        for (Block block : Registry.BLOCK) {
            block.stateDefinition().all().forEach(blockState -> {
                BakedModel var10000 = this.modelCache.put(blockState, this.manager.getModel(getModelLocation(blockState)));
            });
        }
    }

    public static ModelIdentifier getModelLocation(BlockState blockState) {
        return getModelLocation(Registry.BLOCK.getKey(blockState.getBlock()), blockState);
    }

    public static ModelIdentifier getModelLocation(Identifier identifier, BlockState blockState) {
        return new ModelIdentifier(identifier, propertiesToString(blockState.values()));
    }

    public static String propertiesToString(Map<Property<?>, Comparable<?>> map) {
        StringBuilder stringBuilder = new StringBuilder();

        for (Entry<Property<?>, Comparable<?>> entry : map.entrySet()) {
            if (stringBuilder.length() != 0) {
                stringBuilder.append(',');
            }

            Property<?> property = entry.getKey();
            stringBuilder.append(property.getName());
            stringBuilder.append('=');
            stringBuilder.append(valueToString(property, entry.getValue()));
        }

        return stringBuilder.toString();
    }

    private static <T extends Comparable<T>> String valueToString(Property<T> property, Comparable<?> comparable) {
        return property.getName((T)comparable);
    }
}

