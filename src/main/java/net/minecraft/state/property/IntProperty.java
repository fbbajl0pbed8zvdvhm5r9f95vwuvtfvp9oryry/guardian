package net.minecraft.state.property;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.HashSet;

public class IntProperty extends AbstractProperty {
    private final ImmutableSet values;

    protected IntProperty(String var1, int var2, int var3) {
        super(var1, Integer.class);
        if (var2 < 0) {
            throw new IllegalArgumentException("Min value of " + var1 + " must be 0 or greater");
        }

        if (var3 <= var2) {
            throw new IllegalArgumentException("Max value of " + var1 + " must be greater than min (" + var2 + ")");
        }

        HashSet var4 = Sets.newHashSet();

        for (int var5 = var2; var5 <= var3; var5++) {
            var4.add(var5);
        }

        this.values = ImmutableSet.copyOf(var4);
    }

    @Override
    public Collection getValues() {
        return this.values;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (var1 == null || this.getClass() != var1.getClass()) {
            return false;
        }

        if (!super.equals(var1)) {
            return false;
        }

        IntProperty var2 = (IntProperty)var1;
        return this.values.equals(var2.values);
    }

    @Override
    public int hashCode() {
        int var1 = super.hashCode();
        return 31 * var1 + this.values.hashCode();
    }

    public static IntProperty of(String var0, int var1, int var2) {
        return new IntProperty(var0, var1, var2);
    }

    public String name(Integer var1) {
        return var1.toString();
    }
}

