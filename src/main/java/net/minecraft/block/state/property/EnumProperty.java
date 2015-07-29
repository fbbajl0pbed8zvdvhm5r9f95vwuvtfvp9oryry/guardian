package net.minecraft.block.state.property;

import com.google.common.base.Optional;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.Collections2;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.StringSerializable;

public class EnumProperty<T extends Enum<T> & StringSerializable> extends AbstractProperty<T> {
    private final ImmutableSet<T> values;
    private final Map<String, T> valuesByName = Maps.newHashMap();

    protected EnumProperty(String string, Class<T> class_, Collection<T> collection) {
        super(string, class_);
        this.values = ImmutableSet.copyOf(collection);

        for (T enum_ : collection) {
            String string2 = enum_.serializeToString();
            if (this.valuesByName.containsKey(string2)) {
                throw new IllegalArgumentException("Multiple values have the same name '" + string2 + "'");
            }

            this.valuesByName.put(string2, enum_);
        }
    }

    @Override
    public Collection<T> values() {
        return this.values;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Optional<T> getValue(String string) {
        return Optional.fromNullable(this.valuesByName.get(string));
    }

    public String getName(T enum_) {
        return enum_.serializeToString();
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object instanceof EnumProperty && super.equals(object)) {
            EnumProperty<?> enumProperty = (EnumProperty<?>)object;
            return this.values.equals(enumProperty.values) && this.valuesByName.equals(enumProperty.valuesByName);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        int i = super.hashCode();
        i = 31 * i + this.values.hashCode();
        return 31 * i + this.valuesByName.hashCode();
    }

    public static <T extends Enum<T> & StringSerializable> EnumProperty<T> of(String string, Class<T> class_) {
        return of(string, class_, Predicates.alwaysTrue());
    }

    public static <T extends Enum<T> & StringSerializable> EnumProperty<T> of(String string, Class<T> class_, Predicate<T> predicate) {
        return of(string, class_, Collections2.filter(Lists.newArrayList(class_.getEnumConstants()), predicate));
    }

    public static <T extends Enum<T> & StringSerializable> EnumProperty<T> of(String string, Class<T> class_, T... enums) {
        return of(string, class_, Lists.newArrayList(enums));
    }

    public static <T extends Enum<T> & StringSerializable> EnumProperty<T> of(String string, Class<T> class_, Collection<T> collection) {
        return new EnumProperty<>(string, class_, collection);
    }
}

