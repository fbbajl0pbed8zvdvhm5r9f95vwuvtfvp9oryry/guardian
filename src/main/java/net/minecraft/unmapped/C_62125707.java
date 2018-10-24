package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;

@FunctionalInterface
public interface C_62125707<T> {
    void m_66676705(T object, C_14861339<T> c_14861339, long l);

    abstract class C_80512730<T, C extends C_62125707<T>> {
        private final Identifier f_18339594;
        private final Class<?> f_22743582;

        public C_80512730(Identifier identifier, Class<?> class_) {
            this.f_18339594 = identifier;
            this.f_22743582 = class_;
        }

        public Identifier m_34706928() {
            return this.f_18339594;
        }

        public Class<?> m_89603481() {
            return this.f_22743582;
        }

        public abstract void m_64019713(NbtCompound nbtCompound, C c_62125707);

        public abstract C m_59889510(NbtCompound nbtCompound);
    }
}

