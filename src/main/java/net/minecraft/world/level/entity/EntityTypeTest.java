package net.minecraft.world.level.entity;

import javax.annotation.Nullable;

public interface EntityTypeTest<B, T extends B> {
    static <B, T extends B> EntityTypeTest<B, T> forClass(final Class<T> class_) {
        return new EntityTypeTest<B, T>() {
            @Nullable
            @Override
            public T tryCast(B entity) {
                return (T)(class_.isInstance(entity) ? entity : null);
            }

            @Override
            public Class<? extends B> getBaseClass() {
                return class_;
            }
        };
    }

    @Nullable
    T tryCast(B entity);

    Class<? extends B> getBaseClass();
}

