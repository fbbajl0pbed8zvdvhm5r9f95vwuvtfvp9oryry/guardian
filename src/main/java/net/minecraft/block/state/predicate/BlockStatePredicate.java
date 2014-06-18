package net.minecraft.block.state.predicate;

import com.google.common.base.Predicate;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.Property;

public class BlockStatePredicate implements Predicate {
    private final StateDefinition stateDefinition;
    private final Map properties = Maps.newHashMap();

    private BlockStatePredicate(StateDefinition var1) {
        this.stateDefinition = var1;
    }

    public static BlockStatePredicate of(Block var0) {
        return new BlockStatePredicate(var0.stateDefinition());
    }

    public boolean apply(BlockState var1) {
        if (var1 != null && var1.getBlock().equals(this.stateDefinition.getBlock())) {
            for (Entry var3 : this.properties.entrySet()) {
                Comparable var4 = var1.get((Property)var3.getKey());
                if (!((Predicate)var3.getValue()).apply(var4)) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    public BlockStatePredicate with(Property var1, Predicate var2) {
        if (!this.stateDefinition.properties().contains(var1)) {
            throw new IllegalArgumentException(this.stateDefinition + " cannot support property " + var1);
        }

        this.properties.put(var1, var2);
        return this;
    }
}

