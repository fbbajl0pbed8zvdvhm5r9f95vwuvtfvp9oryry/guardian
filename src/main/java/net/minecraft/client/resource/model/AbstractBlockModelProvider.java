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

    public String propertiesAsString(Map<Property, Comparable> map) {
        StringBuilder stringBuilder = new StringBuilder();

        for (Entry<Property, Comparable> entry : map.entrySet()) {
            if (stringBuilder.length() != 0) {
                stringBuilder.append(",");
            }

            Property property = entry.getKey();
            Comparable comparable = entry.getValue();
            stringBuilder.append(property.getName());
            stringBuilder.append("=");
            stringBuilder.append(property.getName(comparable));
        }

        if (stringBuilder.length() == 0) {
            stringBuilder.append("normal");
        }

        return stringBuilder.toString();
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

