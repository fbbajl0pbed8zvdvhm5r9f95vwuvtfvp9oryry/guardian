package net.minecraft.world.level.block.state.properties;

import com.google.common.collect.ImmutableSet;
import java.util.Collection;
import java.util.Optional;

public class BooleanProperty extends Property<Boolean> {
    private final ImmutableSet<Boolean> values = ImmutableSet.of(true, false);

    protected BooleanProperty(String string) {
        super(string, Boolean.class);
    }

    public Collection<Boolean> getPossibleValues() {
        return this.values;
    }

    public static BooleanProperty create(String string) {
        return new BooleanProperty(string);
    }

    public Optional<Boolean> getValue(String string) {
        return !"true".equals(string) && !"false".equals(string) ? Optional.empty() : Optional.of(Boolean.valueOf(string));
    }

    public String getName(Boolean boolean_) {
        return boolean_.toString();
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else {
            if (object instanceof BooleanProperty) {
                BooleanProperty booleanProperty = (BooleanProperty)object;
                if (super.equals(object)) {
                    return this.values.equals(booleanProperty.values);
                }
            }

            return false;
        }
    }

    public int generateHashCode() {
        return 31 * super.generateHashCode() + this.values.hashCode();
    }
}

