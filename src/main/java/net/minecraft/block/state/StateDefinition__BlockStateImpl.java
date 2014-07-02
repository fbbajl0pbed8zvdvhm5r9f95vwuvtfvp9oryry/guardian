package net.minecraft.block.state;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Table;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.state.property.Property;

class StateDefinition__BlockStateImpl extends AbstractBlockState {
    private final Block block;
    private final ImmutableMap values;
    private Table neighbors = HashBasedTable.create();

    private StateDefinition__BlockStateImpl(Block var1, Map var2) {
        this.block = var1;
        this.values = ImmutableMap.copyOf(var2);
    }

    @Override
    public Collection properties() {
        return Collections.unmodifiableCollection(this.values.keySet());
    }

    @Override
    public Comparable get(Property var1) {
        if (!this.values.containsKey(var1)) {
            throw new IllegalArgumentException("Cannot get property " + var1 + " as it does not exist!");
        } else {
            return (Comparable)var1.getType().cast(this.values.get(var1));
        }
    }

    @Override
    public BlockState set(Property var1, Comparable var2) {
        if (!this.values.containsKey(var1)) {
            throw new IllegalArgumentException("Cannot set property " + var1 + " on block " + Block.REGISTRY.getKey(this.block) + " as it does not exist!");
        } else if (!var1.values().contains(var2)) {
            throw new IllegalArgumentException(
                "Cannot set property " + var1 + " to " + var2 + " on block " + Block.REGISTRY.getKey(this.block) + ", it is not an allowed value"
            );
        } else {
            return this.values.get(var1) == var2 ? this : (BlockState)this.neighbors.get(var1, var2);
        }
    }

    @Override
    public ImmutableMap values() {
        return this.values;
    }

    @Override
    public Block getBlock() {
        return this.block;
    }

    private void addNeighbor(Property var1, Comparable var2, BlockState var3) {
        this.neighbors.put(var1, var2, var3);
    }

    private void lockNeighbors() {
        this.neighbors = ImmutableTable.copyOf(this.neighbors);
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else if (var1 != null && this.getClass() == var1.getClass()) {
            BlockState var2 = (BlockState)var1;
            return this.getBlock().equals(var2.getBlock()) && this.values().equals(var2.values());
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.values.hashCode();
    }
}

