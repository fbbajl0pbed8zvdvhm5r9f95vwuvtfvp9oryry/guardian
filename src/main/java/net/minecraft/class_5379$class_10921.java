package net.minecraft;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.RecordBuilder;
import java.util.function.UnaryOperator;
import net.minecraft.util.dynamic.ForwardingDynamicOps;

public class class_5379$class_10921 implements RecordBuilder<T> {
    private final RecordBuilder<T> field_58074;

    protected class_5379$class_10921(final ForwardingDynamicOps forwardingDynamicOps, final RecordBuilder recordBuilder) {
        this.field_58073 = forwardingDynamicOps;
        this.field_58074 = recordBuilder;
    }

    @Override
    public DynamicOps<T> ops() {
        return this.field_58073;
    }

    @Override
    public RecordBuilder<T> add(Object object, Object object2) {
        this.field_58074.add(object, object2);
        return this;
    }

    @Override
    public RecordBuilder<T> add(Object object, DataResult<T> dataResult) {
        this.field_58074.add(object, dataResult);
        return this;
    }

    @Override
    public RecordBuilder<T> add(DataResult<T> dataResult, DataResult<T> dataResult2) {
        this.field_58074.add(dataResult, dataResult2);
        return this;
    }

    @Override
    public RecordBuilder<T> add(String string, Object object) {
        this.field_58074.add(string, object);
        return this;
    }

    @Override
    public RecordBuilder<T> add(String string, DataResult<T> dataResult) {
        this.field_58074.add(string, dataResult);
        return this;
    }

    @Override
    public <E> RecordBuilder<T> add(String string, E object, Encoder<E> encoder) {
        return this.field_58074.add(string, encoder.encodeStart(this.ops(), object));
    }

    @Override
    public RecordBuilder<T> withErrorsFrom(DataResult<?> dataResult) {
        this.field_58074.withErrorsFrom(dataResult);
        return this;
    }

    @Override
    public RecordBuilder<T> setLifecycle(Lifecycle lifecycle) {
        this.field_58074.setLifecycle(lifecycle);
        return this;
    }

    @Override
    public RecordBuilder<T> mapError(UnaryOperator<String> unaryOperator) {
        this.field_58074.mapError(unaryOperator);
        return this;
    }

    @Override
    public DataResult<T> build(Object object) {
        return this.field_58074.build(object);
    }

    @Override
    public DataResult<T> build(DataResult<T> dataResult) {
        return this.field_58074.build(dataResult);
    }
}

