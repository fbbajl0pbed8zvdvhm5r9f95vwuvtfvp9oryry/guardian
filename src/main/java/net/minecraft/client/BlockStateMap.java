package net.minecraft.client;

import com.google.common.collect.Maps;
import java.util.LinkedHashMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.BlockStateIdentifierMap;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class BlockStateMap extends BlockStateIdentifierMap {
    private final Property defaultProperty;
    private final String suffix;
    private final List ignoredProperties;

    private BlockStateMap(Property var1, String var2, List var3) {
        this.defaultProperty = var1;
        this.suffix = var2;
        this.ignoredProperties = var3;
    }

    @Override
    protected ModelIdentifier getBlockStateIdentifier(BlockState var1) {
        LinkedHashMap var2 = Maps.newLinkedHashMap(var1.getPropertyMap());
        String var3;
        if (this.defaultProperty == null) {
            var3 = ((Identifier)Block.REGISTRY.getIdentifier(var1.getBlock())).toString();
        } else {
            var3 = this.defaultProperty.name((Comparable)var2.remove(this.defaultProperty));
        }

        if (this.suffix != null) {
            var3 = var3 + this.suffix;
        }

        for (Property var5 : this.ignoredProperties) {
            var2.remove(var5);
        }

        return new ModelIdentifier(var3, this.getPropertyStateString(var2));
    }
}

