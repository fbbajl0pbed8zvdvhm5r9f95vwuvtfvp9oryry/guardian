package net.minecraft.block;

import com.google.common.base.Function;
import com.google.common.base.Joiner;
import com.google.common.collect.Iterables;
import java.util.Collection;
import java.util.Iterator;
import net.minecraft.class_4678;
import net.minecraft.state.property.Property;

public abstract class AbstractBlockState implements BlockState {
    private static final Joiner JOINER = Joiner.on(',');
    private static final Function BLOCKSTATE_PROPERTY_ENTRY_FUNCTION = new class_4678();

    @Override
    public BlockState withDefaultValue(Property var1) {
        return this.with(var1, (Comparable)getNextPropertyValue(var1.getValues(), this.get(var1)));
    }

    protected static Object getNextPropertyValue(Collection var0, Object var1) {
        Iterator var2 = var0.iterator();

        while (var2.hasNext()) {
            if (var2.next().equals(var1)) {
                if (var2.hasNext()) {
                    return var2.next();
                }

                return var0.iterator().next();
            }
        }

        return var2.next();
    }

    @Override
    public String toString() {
        StringBuilder var1 = new StringBuilder();
        var1.append(Block.REGISTRY.getIdentifier(this.getBlock()));
        if (!this.getPropertyMap().isEmpty()) {
            var1.append("[");
            JOINER.appendTo(var1, Iterables.transform(this.getPropertyMap().entrySet(), BLOCKSTATE_PROPERTY_ENTRY_FUNCTION));
            var1.append("]");
        }

        return var1.toString();
    }
}

