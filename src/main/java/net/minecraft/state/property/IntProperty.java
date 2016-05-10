package net.minecraft.state.property;

import com.google.common.base.Optional;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class IntProperty extends AbstractProperty<Integer> {
    private final ImmutableSet<Integer> values;

    protected IntProperty(String string, int i, int j) {
        super(string, Integer.class);
        if (i < 0) {
            throw new IllegalArgumentException("Min value of " + string + " must be 0 or greater");
        }

        if (j <= i) {
            throw new IllegalArgumentException("Max value of " + string + " must be greater than min (" + i + ")");
        }

        Set<Integer> set = Sets.newHashSet();

        for (int k = i; k <= j; k++) {
            set.add(k);
        }

        this.values = ImmutableSet.copyOf(set);
    }

    @Override
    public Collection<Integer> getValues() {
        return this.values;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        } else if (obj instanceof IntProperty && super.equals(obj)) {
            IntProperty intProperty = (IntProperty)obj;
            return this.values.equals(intProperty.values);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return 31 * super.hashCode() + this.values.hashCode();
    }

    public static IntProperty of(String name, int min, int max) {
        return new IntProperty(name, min, max);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Optional<Integer> method_11749(String string) {
        try {
            Integer integer = Integer.valueOf(string);
            return this.values.contains(integer) ? Optional.of(integer) : Optional.absent();
        } catch (NumberFormatException numberFormatException) {
            return Optional.absent();
        }
    }

    public String name(Integer integer) {
        return integer.toString();
    }
}

