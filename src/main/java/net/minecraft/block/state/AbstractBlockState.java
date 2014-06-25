package net.minecraft.block.state;

import java.util.Collection;
import java.util.Iterator;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.block.state.property.Property;

public abstract class AbstractBlockState implements BlockState {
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
            boolean var2 = true;

            for (Entry var4 : this.values().entrySet()) {
                if (!var2) {
                    var1.append(",");
                }

                var2 = false;
                Property var5 = (Property)var4.getKey();
                Comparable var6 = (Comparable)var4.getValue();
                var1.append(var5.getName());
                var1.append("=");
                var1.append(var5.getName(var6));
            }

            var1.append("]");
        }

        return var1.toString();
    }
}

