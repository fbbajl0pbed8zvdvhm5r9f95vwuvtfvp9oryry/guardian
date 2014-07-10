package net.minecraft.block.state;

import com.google.common.base.Function;
import com.google.common.base.Joiner;
import com.google.common.collect.Iterables;
import java.util.Collection;
import java.util.Iterator;
import net.minecraft.block.Block;
import net.minecraft.block.state.property.Property;

public abstract class AbstractBlockState implements BlockState {
    private static final Joiner ENTRY_JOINER = Joiner.on(',');
    private static final Function ENTRY_TO_STRING = new AbstractBlockState__34106752();

    @Override
    public BlockState next(Property var1) {
        return this.set(var1, (Comparable)findNext(var1.values(), this.get(var1)));
    }

    protected static Object findNext(Collection var0, Object var1) {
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
        var1.append(Block.REGISTRY.getKey(this.getBlock()));
        if (!this.values().isEmpty()) {
            var1.append("[");
            ENTRY_JOINER.appendTo(var1, Iterables.transform(this.values().entrySet(), ENTRY_TO_STRING));
            var1.append("]");
        }

        return var1.toString();
    }
}

