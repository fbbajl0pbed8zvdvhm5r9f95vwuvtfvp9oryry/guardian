package net.minecraft;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.AbstractBlockState;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.state.property.Property;

class class_2234 extends AbstractBlockState {
    private final Block field_9891;
    private final ImmutableMap field_9892;
    private ImmutableTable field_9893;

    private class_2234(Block var1, ImmutableMap var2) {
        this.field_9891 = var1;
        this.field_9892 = var2;
    }

    @Override
    public Collection getProperties() {
        return Collections.unmodifiableCollection(this.field_9892.keySet());
    }

    @Override
    public Comparable get(Property var1) {
        if (!this.field_9892.containsKey(var1)) {
            throw new IllegalArgumentException("Cannot get property " + var1 + " as it does not exist in " + this.field_9891.getStateManager());
        } else {
            return (Comparable)var1.getType().cast(this.field_9892.get(var1));
        }
    }

    @Override
    public BlockState with(Property var1, Comparable var2) {
        if (!this.field_9892.containsKey(var1)) {
            throw new IllegalArgumentException("Cannot set property " + var1 + " as it does not exist in " + this.field_9891.getStateManager());
        } else if (!var1.getValues().contains(var2)) {
            throw new IllegalArgumentException(
                "Cannot set property " + var1 + " to " + var2 + " on block " + Block.REGISTRY.getIdentifier(this.field_9891) + ", it is not an allowed value"
            );
        } else {
            return this.field_9892.get(var1) == var2 ? this : (BlockState)this.field_9893.get(var1, var2);
        }
    }

    @Override
    public ImmutableMap getPropertyMap() {
        return this.field_9892;
    }

    @Override
    public Block getBlock() {
        return this.field_9891;
    }

    @Override
    public boolean equals(Object var1) {
        return this == var1;
    }

    @Override
    public int hashCode() {
        return this.field_9892.hashCode();
    }

    public void method_9036(Map var1) {
        if (this.field_9893 != null) {
            throw new IllegalStateException();
        }

        HashBasedTable var2 = HashBasedTable.create();

        for (Property var4 : this.field_9892.keySet()) {
            for (Comparable var6 : var4.getValues()) {
                if (var6 != this.field_9892.get(var4)) {
                    var2.put(var4, var6, var1.get(this.method_9037(var4, var6)));
                }
            }
        }

        this.field_9893 = ImmutableTable.copyOf(var2);
    }

    private Map method_9037(Property var1, Comparable var2) {
        HashMap var3 = Maps.newHashMap(this.field_9892);
        var3.put(var1, var2);
        return var3;
    }
}

