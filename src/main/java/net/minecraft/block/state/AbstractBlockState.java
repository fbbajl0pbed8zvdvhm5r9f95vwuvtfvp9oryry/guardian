package net.minecraft.block.state;

import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.block.state.property.Property;

public abstract class AbstractBlockState implements BlockState {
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
                var1.append(((Property)var4.getKey()).getName());
                var1.append("=");
                var1.append(var4.getValue());
            }

            var1.append("]");
        }

        return var1.toString();
    }
}

