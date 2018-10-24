package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;

@FunctionalInterface
public interface C_6218047<T> {
    void m_1746870(T object, C_4702610<T> c_4702610, long l);

    abstract class C_8537922<T, C extends C_6218047<T>> {
        private final Identifier f_2745642;
        private final Class<?> f_5875863;

        public C_8537922(Identifier identifier, Class<?> class_) {
            this.f_2745642 = identifier;
            this.f_5875863 = class_;
        }

        public Identifier m_2830930() {
            return this.f_2745642;
        }

        public Class<?> m_7381582() {
            return this.f_5875863;
        }

        public abstract void m_6059591(NbtCompound nbtCompound, C c_6218047);

        public abstract C m_0999998(NbtCompound nbtCompound);
    }
}

