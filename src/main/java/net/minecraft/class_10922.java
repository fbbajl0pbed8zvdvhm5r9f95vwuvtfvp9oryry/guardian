package net.minecraft;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.ListBuilder;
import java.util.function.UnaryOperator;

abstract class class_10922<T, B> implements ListBuilder<T> {
    private final DynamicOps<T> field_58081;
    protected DataResult<B> field_58080 = DataResult.success(this.method_68739(), Lifecycle.stable());

    protected class_10922(DynamicOps<T> dynamicOps) {
        this.field_58081 = dynamicOps;
    }

    @Override
    public DynamicOps<T> ops() {
        return this.field_58081;
    }

    protected abstract B method_68739();

    protected abstract B method_68741(B object, T object2);

    protected abstract DataResult<T> method_68742(B object, T object2);

    @Override
    public ListBuilder<T> add(T object) {
        this.field_58080 = this.field_58080.map(object2 -> (T)this.method_68741((B)object2, object));
        return this;
    }

    @Override
    public ListBuilder<T> add(DataResult<T> dataResult) {
        this.field_58080 = this.field_58080.apply2stable(this::method_68741, dataResult);
        return this;
    }

    @Override
    public ListBuilder<T> withErrorsFrom(DataResult<?> dataResult) {
        this.field_58080 = this.field_58080.flatMap(object -> dataResult.map(object2 -> object));
        return this;
    }

    @Override
    public ListBuilder<T> mapError(UnaryOperator<String> unaryOperator) {
        this.field_58080 = this.field_58080.mapError(unaryOperator);
        return this;
    }

    @Override
    public DataResult<T> build(T object) {
        DataResult<T> dataResult = this.field_58080.flatMap(object2 -> this.method_68742((B)object2, object));
        this.field_58080 = DataResult.success(this.method_68739(), Lifecycle.stable());
        return dataResult;
    }
}

