package net.minecraft.world.entity.ai.attributes;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;

public class AttributeSupplier {
    private final Map<Attribute, AttributeInstance> instances;

    public AttributeSupplier(Map<Attribute, AttributeInstance> instances) {
        this.instances = ImmutableMap.copyOf(instances);
    }

    private AttributeInstance getAttributeInstance(Attribute attribute) {
        AttributeInstance attributeInstance = this.instances.get(attribute);
        if (attributeInstance == null) {
            throw new IllegalArgumentException("Can't find attribute " + BuiltInRegistries.ATTRIBUTE.getKey(attribute));
        } else {
            return attributeInstance;
        }
    }

    public double getValue(Attribute attribute) {
        return this.getAttributeInstance(attribute).getValue();
    }

    public double getBaseValue(Attribute attribute) {
        return this.getAttributeInstance(attribute).getBaseValue();
    }

    public double getModifierValue(Attribute attribute, UUID id) {
        AttributeModifier attributeModifier = this.getAttributeInstance(attribute).getModifier(id);
        if (attributeModifier == null) {
            throw new IllegalArgumentException("Can't find modifier " + id + " on attribute " + BuiltInRegistries.ATTRIBUTE.getKey(attribute));
        } else {
            return attributeModifier.getAmount();
        }
    }

    @Nullable
    public AttributeInstance createInstance(Consumer<AttributeInstance> onChangedCallback, Attribute attribute) {
        AttributeInstance attributeInstance = this.instances.get(attribute);
        if (attributeInstance == null) {
            return null;
        }

        AttributeInstance attributeInstance2 = new AttributeInstance(attribute, onChangedCallback);
        attributeInstance2.replaceFrom(attributeInstance);
        return attributeInstance2;
    }

    public static AttributeSupplier.Builder builder() {
        return new AttributeSupplier.Builder();
    }

    public boolean hasAttribute(Attribute attribute) {
        return this.instances.containsKey(attribute);
    }

    public boolean hasModifier(Attribute attribute, UUID id) {
        AttributeInstance attributeInstance = this.instances.get(attribute);
        return attributeInstance != null && attributeInstance.getModifier(id) != null;
    }

    public static class Builder {
        private final Map<Attribute, AttributeInstance> builder = Maps.newHashMap();
        private boolean instanceFrozen;

        private AttributeInstance create(Attribute attribute) {
            AttributeInstance attributeInstance = new AttributeInstance(
                attribute,
                instance -> {
                    if (this.instanceFrozen) {
                        throw new UnsupportedOperationException(
                            "Tried to change value for default attribute instance: " + BuiltInRegistries.ATTRIBUTE.getKey(attribute)
                        );
                    }
                }
            );
            this.builder.put(attribute, attributeInstance);
            return attributeInstance;
        }

        public AttributeSupplier.Builder add(Attribute attribute) {
            this.create(attribute);
            return this;
        }

        public AttributeSupplier.Builder add(Attribute attribute, double value) {
            AttributeInstance attributeInstance = this.create(attribute);
            attributeInstance.setBaseValue(value);
            return this;
        }

        public AttributeSupplier build() {
            this.instanceFrozen = true;
            return new AttributeSupplier(this.builder);
        }
    }
}

