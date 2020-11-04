package net.minecraft.world.level.entity;

import javax.annotation.Nullable;

public interface EntityTypeTest<B, T extends B> {
    static <B, T extends B> EntityTypeTest<B, T> forClass(final Class<T> class_) {
        return new EntityTypeTest<B, T>() {
            @Nullable
            public T tryCast(B object) {
                return class_.isInstance(object) ? object : null;
            }

            public Class<? extends B> getBaseClass() {
                return class_;
            }
        };
    }

    @Nullable
    T tryCast(B var1);

    Class<? extends B> getBaseClass();
}

