package net.minecraft.client.resource.model;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Property;
import net.minecraft.client.resource.ModelIdentifier;

@Environment(EnvType.CLIENT)
public class VariantBlockModelProvider extends AbstractBlockModelProvider {
    private final Property<?> property;
    private final String variant;
    private final List<Property<?>> unusedProperties;

    private VariantBlockModelProvider(@Nullable Property<?> property, @Nullable String string, List<Property<?>> list) {
        this.property = property;
        this.variant = string;
        this.unusedProperties = list;
    }

    @Override
    protected ModelIdentifier provide(BlockState blockState) {
        Map<Property<?>, Comparable<?>> map = Maps.newLinkedHashMap(blockState.values());
        String string;
        if (this.property == null) {
            string = Block.REGISTRY.getKey(blockState.getBlock()).toString();
        } else {
            string = this.m_42361850(this.property, map);
        }

        if (this.variant != null) {
            string = string + this.variant;
        }

        for (Property<?> property : this.unusedProperties) {
            map.remove(property);
        }

        return new ModelIdentifier(string, this.propertiesAsString(map));
    }

    private <T extends Comparable<T>> String m_42361850(Property<T> property, Map<Property<?>, Comparable<?>> map) {
        return property.getName((T)map.remove(this.property));
    }

    @Environment(EnvType.CLIENT)
    public static class Builder {
        private Property<?> property;
        private String variant;
        private final List<Property<?>> unusedProperties = Lists.newArrayList();

        public VariantBlockModelProvider.Builder setProperty(Property<?> property) {
            this.property = property;
            return this;
        }

        public VariantBlockModelProvider.Builder setVariant(String string) {
            this.variant = string;
            return this;
        }

        public VariantBlockModelProvider.Builder setUnusedProperties(Property<?>... propertys) {
            Collections.addAll(this.unusedProperties, propertys);
            return this;
        }

        public VariantBlockModelProvider build() {
            return new VariantBlockModelProvider(this.property, this.variant, this.unusedProperties);
        }
    }
}

