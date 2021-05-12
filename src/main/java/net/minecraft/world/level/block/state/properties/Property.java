package net.minecraft.world.level.block.state.properties;

import com.google.common.base.MoreObjects;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import java.util.Collection;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.world.level.block.state.StateHolder;

public abstract class Property<T extends Comparable<T>> {
    private final Class<T> clazz;
    private final String name;
    private Integer hashCode;
    private final Codec<T> codec;
    private final Codec<Value<T>> valueCodec;

    protected Property(String string, Class<T> class_) {
        this.codec = Codec.STRING.comapFlatMap((stringx) -> {
            return (DataResult)this.getValue(stringx).map(DataResult::success).orElseGet(() -> {
                return DataResult.error("Unable to read property: " + this + " with value: " + stringx);
            });
        }, this::getName);
        this.valueCodec = this.codec.xmap(this::value, Value::value);
        this.clazz = class_;
        this.name = string;
    }

    public Value<T> value(T comparable) {
        return new Value(this, comparable);
    }

    public Value<T> value(StateHolder<?, ?> stateHolder) {
        return new Value(this, stateHolder.getValue(this));
    }

    public Stream<Value<T>> getAllValues() {
        return this.getPossibleValues().stream().map(this::value);
    }

    public Codec<T> codec() {
        return this.codec;
    }

    public Codec<Value<T>> valueCodec() {
        return this.valueCodec;
    }

    public String getName() {
        return this.name;
    }

    public Class<T> getValueClass() {
        return this.clazz;
    }

    public abstract Collection<T> getPossibleValues();

    public abstract String getName(T var1);

    public abstract Optional<T> getValue(String var1);

    public String toString() {
        return MoreObjects.toStringHelper((Object)this).add("name", this.name).add("clazz", this.clazz).add("values", this.getPossibleValues()).toString();
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (!(object instanceof Property)) {
            return false;
        } else {
            Property<?> property = (Property)object;
            return this.clazz.equals(property.clazz) && this.name.equals(property.name);
        }
    }

    public final int hashCode() {
        if (this.hashCode == null) {
            this.hashCode = this.generateHashCode();
        }

        return this.hashCode;
    }

    public int generateHashCode() {
        return 31 * this.clazz.hashCode() + this.name.hashCode();
    }

    public <U, S extends StateHolder<?, S>> DataResult<S> parseValue(DynamicOps<U> dynamicOps, S stateHolder, U object) {
        DataResult<T> dataResult = this.codec.parse(dynamicOps, object);
        return dataResult.map((comparable) -> {
            return (StateHolder)stateHolder.setValue(this, comparable);
        }).setPartial((Object)stateHolder);
    }

    public static final class Value<T extends Comparable<T>> {
        private final Property<T> property;
        private final T value;

        Value(Property<T> property, T comparable) {
            if (!property.getPossibleValues().contains(comparable)) {
                throw new IllegalArgumentException("Value " + comparable + " does not belong to property " + property);
            } else {
                this.property = property;
                this.value = comparable;
            }
        }

        public Property<T> getProperty() {
            return this.property;
        }

        public T value() {
            return this.value;
        }

        public String toString() {
            String var10000 = this.property.getName();
            return var10000 + "=" + this.property.getName(this.value);
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (!(object instanceof Value)) {
                return false;
            } else {
                Value<?> value = (Value)object;
                return this.property == value.property && this.value.equals(value.value);
            }
        }

        public int hashCode() {
            int i = this.property.hashCode();
            i = 31 * i + this.value.hashCode();
            return i;
        }
    }
}

