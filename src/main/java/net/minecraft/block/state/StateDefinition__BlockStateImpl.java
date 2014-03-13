package net.minecraft.block.state;

import com.google.common.base.Objects;
import com.google.common.base.Objects.ToStringHelper;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.state.property.Property;

class StateDefinition__BlockStateImpl implements BlockState {
    private final Map values;
    private final Table neighbors = HashBasedTable.create();

    private StateDefinition__BlockStateImpl(Map var1) {
        this.values = var1;
    }

    @Override
    public Object get(Property var1) {
        if (!this.values.containsKey(var1)) {
            throw new IllegalArgumentException("Cannot get property " + var1 + " as it does not exist!");
        } else {
            return var1.getType().cast(this.values.get(var1));
        }
    }

    @Override
    public Map values() {
        return this.values;
    }

    private void addNeighbor(Property var1, Object var2, BlockState var3) {
        this.neighbors.put(var1, var2, var3);
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else if (var1 != null && this.getClass() == var1.getClass()) {
            BlockState var2 = (BlockState)var1;
            return this.values().equals(var2.values());
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.values.hashCode();
    }

    @Override
    public String toString() {
        ToStringHelper var1 = Objects.toStringHelper(this);

        for (Entry var3 : this.values.entrySet()) {
            var1.add(((Property)var3.getKey()).getName(), var3.getValue());
        }

        return var1.toString();
    }
}

