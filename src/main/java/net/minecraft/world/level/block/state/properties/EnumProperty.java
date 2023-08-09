package net.minecraft.world.level.block.state.properties;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.util.StringRepresentable;

public class EnumProperty<T extends Enum<T> & StringRepresentable> extends Property<T> {
    private final ImmutableSet<T> values;
    private final Map<String, T> names = Maps.newHashMap();

    protected EnumProperty(String string, Class<T> class_, Collection<T> collection) {
        super(string, class_);
        this.values = ImmutableSet.copyOf(collection);
        Iterator var4 = collection.iterator();

        while(var4.hasNext()) {
            T enum_ = (Enum)var4.next();
            String string2 = ((StringRepresentable)enum_).getSerializedName();
            if (this.names.containsKey(string2)) {
                throw new IllegalArgumentException("Multiple values have the same name '" + string2 + "'");
            }

            this.names.put(string2, enum_);
        }

    }

    public Collection<T> getPossibleValues() {
        return this.values;
    }

    public Optional<T> getValue(String string) {
        return Optional.ofNullable((Enum)this.names.get(string));
    }

    public String getName(T enum_) {
        return ((StringRepresentable)enum_).getSerializedName();
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else {
            if (object instanceof EnumProperty) {
                EnumProperty<?> enumProperty = (EnumProperty)object;
                if (super.equals(object)) {
                    return this.values.equals(enumProperty.values) && this.names.equals(enumProperty.names);
                }
            }

            return false;
        }
    }

    public int generateHashCode() {
        int i = super.generateHashCode();
        i = 31 * i + this.values.hashCode();
        i = 31 * i + this.names.hashCode();
        return i;
    }

    public static <T extends Enum<T> & StringRepresentable> EnumProperty<T> create(String string, Class<T> class_) {
        return create(string, class_, (enum_) -> {
            return true;
        });
    }

    public static <T extends Enum<T> & StringRepresentable> EnumProperty<T> create(String string, Class<T> class_, Predicate<T> predicate) {
        return create(string, class_, (Collection)Arrays.stream((Enum[])class_.getEnumConstants()).filter(predicate).collect(Collectors.toList()));
    }

    public static <T extends Enum<T> & StringRepresentable> EnumProperty<T> create(String string, Class<T> class_, T... enums) {
        return create(string, class_, (Collection)Lists.newArrayList((Object[])enums));
    }

    public static <T extends Enum<T> & StringRepresentable> EnumProperty<T> create(String string, Class<T> class_, Collection<T> collection) {
        return new EnumProperty(string, class_, collection);
    }
}

