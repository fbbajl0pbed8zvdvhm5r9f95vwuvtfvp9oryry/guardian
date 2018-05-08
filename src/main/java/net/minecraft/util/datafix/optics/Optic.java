package net.minecraft.util.datafix.optics;

import com.google.common.reflect.TypeToken;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.unmapped.C_33132821;
import net.minecraft.unmapped.C_79245188;
import net.minecraft.unmapped.C_84040674;

public interface Optic<Proof, S, T, A, B> {
    <P> C_84040674<C_33132821<P, A, B>, C_33132821<P, S, T>> m_00377701(C_79245188<? extends Proof, P> c_79245188);

    default <Proof2 extends Proof, A1, B1> Optic<Proof2, S, T, A1, B1> m_58568926(Optic<? super Proof2, A, B, A1, B1> optic) {
        return new Optic.CompositionOptic<>(this, optic);
    }

    default <Proof2, A1, B1> Optic<?, S, T, A1, B1> m_22645825(Optic<?, A, B, A1, B1> optic) {
        return new Optic.CompositionOptic<>(this, (Optic<? super Proof, A, B, A1, B1>)optic);
    }

    default <Proof2> Optional<Optic<? super Proof2, S, T, A, B>> m_37933735(Set<TypeToken<? extends Object>> set, TypeToken<Proof2> typeToken) {
        return set.stream().allMatch(typeToken2 -> typeToken2.isSupertypeOf(typeToken)) ? Optional.of(this) : Optional.empty();
    }

    final class CompositionOptic<Proof, S, T, A, B, A1, B1> implements Optic<Proof, S, T, A1, B1> {
        protected final Optic<? super Proof, S, T, A, B> f_35551290;
        protected final Optic<? super Proof, A, B, A1, B1> f_35080482;

        public CompositionOptic(Optic<? super Proof, S, T, A, B> optic, Optic<? super Proof, A, B, A1, B1> optic2) {
            this.f_35551290 = optic;
            this.f_35080482 = optic2;
        }

        @Override
        public <P> C_84040674<C_33132821<P, A1, B1>, C_33132821<P, S, T>> m_00377701(C_79245188<? extends Proof, P> c_79245188) {
            return Optics.m_57778263(this.f_35551290.m_00377701(c_79245188).compose(this.f_35080482.m_00377701(c_79245188)));
        }

        @Override
        public String toString() {
            return "(" + this.f_35551290 + " ◦ " + this.f_35080482 + ")";
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                Optic.CompositionOptic<?, ?, ?, ?, ?, ?, ?> compositionOptic = (Optic.CompositionOptic<?, ?, ?, ?, ?, ?, ?>)object;
                return Objects.equals(this.f_35551290, compositionOptic.f_35551290) && Objects.equals(this.f_35080482, compositionOptic.f_35080482);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_35551290, this.f_35080482);
        }

        public Optic<? super Proof, S, T, A, B> m_59016441() {
            return this.f_35551290;
        }

        public Optic<? super Proof, A, B, A1, B1> m_28799652() {
            return this.f_35080482;
        }
    }
}

