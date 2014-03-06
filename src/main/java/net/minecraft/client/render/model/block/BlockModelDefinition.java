package net.minecraft.client.render.model.block;

import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.Validate;

@Environment(EnvType.CLIENT)
public class BlockModelDefinition {
    private final Map variants = Maps.newHashMap();

    public BlockModelDefinition(Collection var1) {
        Validate.notNull(var1);
        Validate.isTrue(!var1.isEmpty());

        for (BlockModelDefinition__Variant var3 : var1) {
            this.variants.put(BlockModelDefinition__Variant.m_12327279(var3), var3);
        }
    }

    public BlockModelDefinition(List var1) {
        Validate.notNull(var1);
        Validate.isTrue(!var1.isEmpty(), "BlockModel stack was empty");

        for (BlockModelDefinition var3 : var1) {
            this.variants.putAll(var3.variants);
        }
    }

    public BlockModelDefinition__Variant getVariant(String var1) {
        return (BlockModelDefinition__Variant)this.variants.get(var1);
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else if (var1 instanceof BlockModelDefinition) {
            BlockModelDefinition var2 = (BlockModelDefinition)var1;
            return this.variants.equals(var2.variants);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.variants.hashCode();
    }
}

