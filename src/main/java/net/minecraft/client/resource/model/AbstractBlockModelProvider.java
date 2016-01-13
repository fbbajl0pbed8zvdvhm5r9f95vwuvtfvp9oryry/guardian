package net.minecraft.client.resource.model;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Property;
import net.minecraft.client.resource.ModelIdentifier;

@Environment(EnvType.CLIENT)
public abstract class AbstractBlockModelProvider implements BlockModelProvider {
    protected Map<BlockState, ModelIdentifier> models = Maps.newLinkedHashMap();

    public String propertiesAsString(Map<Property<?>, Comparable<?>> map) {
        StringBuilder stringBuilder = new StringBuilder();

        for (Entry<Property<?>, Comparable<?>> entry : map.entrySet()) {
            if (stringBuilder.length() != 0) {
                stringBuilder.append(",");
            }

            Property<?> property = entry.getKey();
            stringBuilder.append(property.getName());
            stringBuilder.append("=");
            stringBuilder.append(this.getValueName(property, entry.getValue()));
        }

        if (stringBuilder.length() == 0) {
            stringBuilder.append("normal");
        }

        return stringBuilder.toString();
    }

    private <T extends Comparable<T>> String getValueName(Property<T> property, Comparable<?> comparable) {
        return property.getName((T)comparable);
    }

    @Override
    public Map<BlockState, ModelIdentifier> provide(Block block) {
        for (BlockState blockState : block.stateDefinition().all()) {
            this.models.put(blockState, this.provide(blockState));
        }

        return this.models;
    }

    protected abstract ModelIdentifier provide(BlockState blockState);
}

