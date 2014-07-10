package net.minecraft.block.state;

import com.google.common.base.Function;
import java.util.Map.Entry;
import net.minecraft.block.state.property.Property;

final class AbstractBlockState__3429977 implements Function {
    public String apply(Entry var1) {
        if (var1 == null) {
            return "<NULL>";
        }

        Property var2 = (Property)var1.getKey();
        return var2.getName() + "=" + var2.getName((Comparable)var1.getValue());
    }
}

