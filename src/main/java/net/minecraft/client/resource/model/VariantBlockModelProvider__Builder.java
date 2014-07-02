package net.minecraft.client.resource.model;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.property.Property;

@Environment(EnvType.CLIENT)
public class VariantBlockModelProvider__Builder {
    private Property property;
    private String variant;
    private final List unusedProperties = Lists.newArrayList();

    public VariantBlockModelProvider__Builder setProperty(Property var1) {
        this.property = var1;
        return this;
    }

    public VariantBlockModelProvider__Builder setVariant(String var1) {
        this.variant = var1;
        return this;
    }

    public VariantBlockModelProvider__Builder setUnusedProperties(Property... var1) {
        Collections.addAll(this.unusedProperties, var1);
        return this;
    }

    public VariantBlockModelProvider build() {
        return new VariantBlockModelProvider(this.property, this.variant, this.unusedProperties, null);
    }
}

