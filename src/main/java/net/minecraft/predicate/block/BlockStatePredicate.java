package net.minecraft.predicate.block;

import com.google.common.base.Predicate;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.Property;

public class BlockStatePredicate implements Predicate {
    private final StateManager stateManager;
    private final Map properties = Maps.newHashMap();

    private BlockStatePredicate(StateManager var1) {
        this.stateManager = var1;
    }

    public static BlockStatePredicate create(Block var0) {
        return new BlockStatePredicate(var0.getStateManager());
    }

    public boolean apply(BlockState var1) {
        if (var1 != null && var1.getBlock().equals(this.stateManager.getBlock())) {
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

    public BlockStatePredicate setProperty(Property var1, Predicate var2) {
        if (!this.stateManager.getProperties().contains(var1)) {
            throw new IllegalArgumentException(this.stateManager + " cannot support property " + var1);
        }

        this.properties.put(var1, var2);
        return this;
    }
}

