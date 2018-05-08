package net.minecraft.util.datafix.optics;

import com.google.common.reflect.TypeToken;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.unmapped.C_0991312;
import net.minecraft.unmapped.C_5938125;
import net.minecraft.unmapped.C_7644056;

public interface Optic<Proof, S, T, A, B> {
    <P> C_7644056<C_0991312<P, A, B>, C_0991312<P, S, T>> eval(C_5938125<? extends Proof, P> c_5938125);

    default <Proof2 extends Proof, A1, B1> Optic<Proof2, S, T, A1, B1> compose(Optic<? super Proof2, A, B, A1, B1> optic) {
        return new Optic.CompositionOptic<>(this, optic);
    }

    default <Proof2, A1, B1> Optic<?, S, T, A1, B1> composeUnchecked(Optic<?, A, B, A1, B1> optic) {
        return new Optic.CompositionOptic<>(this, (Optic<? super Proof, A, B, A1, B1>)optic);
    }

    default <Proof2> Optional<Optic<? super Proof2, S, T, A, B>> upCast(Set<TypeToken<? extends Object>> set, TypeToken<Proof2> typeToken) {
        return set.stream().allMatch(typeToken2 -> typeToken2.isSupertypeOf(typeToken)) ? Optional.of(this) : Optional.empty();
    }

    final class CompositionOptic<Proof, S, T, A, B, A1, B1> implements Optic<Proof, S, T, A1, B1> {
        protected final Optic<? super Proof, S, T, A, B> outer;
        protected final Optic<? super Proof, A, B, A1, B1> inner;

        public CompositionOptic(Optic<? super Proof, S, T, A, B> optic, Optic<? super Proof, A, B, A1, B1> optic2) {
            this.outer = optic;
            this.inner = optic2;
        }

        @Override
        public <P> C_7644056<C_0991312<P, A1, B1>, C_0991312<P, S, T>> eval(C_5938125<? extends Proof, P> c_5938125) {
            return Optics.func(this.outer.eval(c_5938125).compose(this.inner.eval(c_5938125)));
        }

        @Override
        public String toString() {
            return "(" + this.outer + " ◦ " + this.inner + ")";
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                Optic.CompositionOptic<?, ?, ?, ?, ?, ?, ?> compositionOptic = (Optic.CompositionOptic<?, ?, ?, ?, ?, ?, ?>)object;
                return Objects.equals(this.outer, compositionOptic.outer) && Objects.equals(this.inner, compositionOptic.inner);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.outer, this.inner);
        }

        public Optic<? super Proof, S, T, A, B> outer() {
            return this.outer;
        }

        public Optic<? super Proof, A, B, A1, B1> inner() {
            return this.inner;
        }
    }
}

