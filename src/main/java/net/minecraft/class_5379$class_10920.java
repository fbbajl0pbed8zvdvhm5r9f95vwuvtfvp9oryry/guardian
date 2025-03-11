package net.minecraft;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.ListBuilder;
import java.util.function.UnaryOperator;
import net.minecraft.util.dynamic.ForwardingDynamicOps;

public class class_5379$class_10920 implements ListBuilder<T> {
    private final ListBuilder<T> field_58072;

    protected class_5379$class_10920(final ForwardingDynamicOps forwardingDynamicOps, final ListBuilder listBuilder) {
        this.field_58071 = forwardingDynamicOps;
        this.field_58072 = listBuilder;
    }

    @Override
    public DynamicOps<T> ops() {
        return this.field_58071;
    }

    @Override
    public DataResult<T> build(Object object) {
        return this.field_58072.build(object);
    }

    @Override
    public ListBuilder<T> add(Object object) {
        this.field_58072.add(object);
        return this;
    }

    @Override
    public ListBuilder<T> add(DataResult<T> dataResult) {
        this.field_58072.add(dataResult);
        return this;
    }

    @Override
    public <E> ListBuilder<T> add(E object, Encoder<E> encoder) {
        this.field_58072.add(encoder.encodeStart(this.ops(), object));
        return this;
    }

    @Override
    public <E> ListBuilder<T> addAll(Iterable<E> iterable, Encoder<E> encoder) {
        iterable.forEach(object -> this.field_58072.add(encoder.encode((E)object, this.ops(), this.ops().empty())));
        return this;
    }

    @Override
    public ListBuilder<T> withErrorsFrom(DataResult<?> dataResult) {
        this.field_58072.withErrorsFrom(dataResult);
        return this;
    }

    @Override
    public ListBuilder<T> mapError(UnaryOperator<String> unaryOperator) {
        this.field_58072.mapError(unaryOperator);
        return this;
    }

    @Override
    public DataResult<T> build(DataResult<T> dataResult) {
        return this.field_58072.build(dataResult);
    }
}

