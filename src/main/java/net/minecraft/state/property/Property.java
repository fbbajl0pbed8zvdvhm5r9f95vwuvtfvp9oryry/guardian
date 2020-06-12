package net.minecraft.state.property;

import com.google.common.base.MoreObjects;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Collection;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.class_2769$class_4933;
import net.minecraft.state.State;

public abstract class Property<T extends Comparable<T>> {
    private final Class<T> field_24742;
    private final String field_24743;
    private Integer field_24744;
    private final Codec<T> field_24745 = Codec.STRING
        .comapFlatMap(
            stringx -> this.parse(stringx)
                .map(DataResult::success)
                .orElseGet(() -> DataResult.error("Unable to read property: " + this + " with value: " + stringx)),
            this::name
        );
    private final Codec<class_2769$class_4933<T>> field_25670 = this.field_24745.xmap(this::method_30042, class_2769$class_4933::method_30045);

    protected Property(String string, Class<T> class_) {
        this.field_24742 = class_;
        this.field_24743 = string;
    }

    public class_2769$class_4933<T> method_30042(T comparable) {
        return new class_2769$class_4933<>(this, comparable);
    }

    public class_2769$class_4933<T> method_30041(State<?, ?> state) {
        return new class_2769$class_4933<>(this, state.get(this));
    }

    public Stream<class_2769$class_4933<T>> method_30043() {
        return this.getValues().stream().map(this::method_30042);
    }

    public Codec<class_2769$class_4933<T>> method_30044() {
        return this.field_25670;
    }

    public String getName() {
        return this.field_24743;
    }

    public Class<T> getType() {
        return this.field_24742;
    }

    public abstract Collection<T> getValues();

    public abstract String name(T value);

    public abstract Optional<T> parse(String name);

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("name", this.field_24743).add("clazz", this.field_24742).add("values", this.getValues()).toString();
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof Property)) {
            return false;
        }

        Property<?> property = (Property<?>)object;
        return this.field_24742.equals(property.field_24742) && this.field_24743.equals(property.field_24743);
    }

    @Override
    public final int hashCode() {
        if (this.field_24744 == null) {
            this.field_24744 = this.computeHashCode();
        }

        return this.field_24744;
    }

    public int computeHashCode() {
        return 31 * this.field_24742.hashCode() + this.field_24743.hashCode();
    }
}

