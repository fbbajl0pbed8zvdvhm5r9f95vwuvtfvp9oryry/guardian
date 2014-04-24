package net.minecraft.block.state;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.property.Property;

class StateDefinition__BlockStateImpl extends AbstractBlockState {
    private final Block block;
    private final Map values;
    private final Table neighbors = HashBasedTable.create();

    private StateDefinition__BlockStateImpl(Block var1, Map var2) {
        this.block = var1;
        this.values = var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Collection properties() {
        return Collections.unmodifiableCollection(this.values.keySet());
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

    @Override
    public Block getBlock() {
        return this.block;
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
}

