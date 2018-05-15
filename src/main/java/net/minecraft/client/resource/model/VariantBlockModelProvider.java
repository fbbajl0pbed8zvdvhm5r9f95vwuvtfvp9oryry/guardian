package net.minecraft.client.resource.model;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.state.property.Property;

@Environment(EnvType.CLIENT)
public class VariantBlockModelProvider extends AbstractBlockModelProvider {
    private final List<Property<?>> unusedProperties;

    private VariantBlockModelProvider(List<Property<?>> list) {
        this.unusedProperties = list;
    }

    @Override
    protected ModelIdentifier provide(BlockState blockState) {
        Map<Property<?>, Comparable<?>> map = Maps.newLinkedHashMap(blockState.values());
        String string = Block.REGISTRY.getKey(blockState.getBlock()).toString();

        for (Property<?> property : this.unusedProperties) {
            map.remove(property);
        }

        return new ModelIdentifier(string, this.propertiesAsString(map));
    }

    @Environment(EnvType.CLIENT)
    public static class Builder {
        private final List<Property<?>> unusedProperties = Lists.newArrayList();

        public VariantBlockModelProvider.Builder setUnusedProperties(Property<?>... propertys) {
            Collections.addAll(this.unusedProperties, propertys);
            return this;
        }

        public VariantBlockModelProvider build() {
            return new VariantBlockModelProvider(this.unusedProperties);
        }
    }
}

