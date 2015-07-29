package net.minecraft.block.state.property;

import com.google.common.base.Optional;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class IntegerProperty extends AbstractProperty<Integer> {
    private final ImmutableSet<Integer> values;

    protected IntegerProperty(String string, int i, int j) {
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
    public Collection<Integer> values() {
        return this.values;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object instanceof IntegerProperty && super.equals(object)) {
            IntegerProperty integerProperty = (IntegerProperty)object;
            return this.values.equals(integerProperty.values);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return 31 * super.hashCode() + this.values.hashCode();
    }

    public static IntegerProperty of(String string, int i, int j) {
        return new IntegerProperty(string, i, j);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Optional<Integer> getValue(String string) {
        try {
            Integer integer = Integer.valueOf(string);
            return this.values.contains(integer) ? Optional.of(integer) : Optional.absent();
        } catch (NumberFormatException numberFormatException) {
            return Optional.absent();
        }
    }

    public String getName(Integer integer) {
        return integer.toString();
    }
}

