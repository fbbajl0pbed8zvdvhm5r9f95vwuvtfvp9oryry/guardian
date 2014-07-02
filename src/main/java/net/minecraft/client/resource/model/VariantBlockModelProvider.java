package net.minecraft.client.resource.model;

import com.google.common.collect.Maps;
import java.util.LinkedHashMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Property;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class VariantBlockModelProvider extends AbstractBlockModelProvider {
    private final Property property;
    private final String variant;
    private final List unusedProperties;

    private VariantBlockModelProvider(Property var1, String var2, List var3) {
        this.property = var1;
        this.variant = var2;
        this.unusedProperties = var3;
    }

    @Override
    protected ModelIdentifier provide(BlockState var1) {
        LinkedHashMap var2 = Maps.newLinkedHashMap(var1.values());
        String var3;
        if (this.property == null) {
            var3 = ((Identifier)Block.REGISTRY.getKey(var1.getBlock())).toString();
        } else {
            var3 = this.property.getName((Comparable)var2.remove(this.property));
        }

        if (this.variant != null) {
            var3 = var3 + this.variant;
        }

        for (Property var5 : this.unusedProperties) {
            var2.remove(var5);
        }

        return new ModelIdentifier(var3, this.propertiesAsString(var2));
    }
}

