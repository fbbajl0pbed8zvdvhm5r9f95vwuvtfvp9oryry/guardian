package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

public interface C_6383824 {
    <A> Optional<C_6024409<A, ?>> m_7927086(C_9475358<A> c_9475358);

    static C_6383824 m_3935686() {
        return C_6383824.C_0312904.f_3952889;
    }

    static C_6383824 m_0181236(List<C_6383824> list) {
        return new C_6383824.C_5039258(list);
    }

    static C_6383824 m_1918997(C_6383824 c_6383824, C_6383824 c_63838242) {
        if (Objects.equals(c_6383824, m_3935686())) {
            return c_63838242;
        } else {
            return Objects.equals(c_63838242, m_3935686()) ? c_6383824 : m_0181236(ImmutableList.of(c_6383824, c_63838242));
        }
    }

    static C_6383824 m_6865470(C_6383824 c_6383824, Supplier<C_6383824> supplier) {
        return new C_6383824.C_0033111(c_6383824, supplier);
    }

    static C_6383824 m_7449658(C_6383824 c_6383824, boolean bl) {
        return new C_6383824.C_8900926(c_6383824, bl);
    }

    static C_6383824 m_4353302(C_6383824 c_6383824, Consumer<C_9475358<?>> consumer) {
        return c_6383824;
    }

    static C_6383824 m_9922839(C_6383824 c_6383824, C_1141128 c_1141128, boolean bl) {
        return new C_6383824.C_8613818(c_6383824, c_1141128, bl);
    }

    static <B> C_6383824 m_2608146(C_9475358<B> c_9475358, C_6024409<B, ?> c_6024409) {
        return new C_6383824.C_0819705<>(c_9475358, c_6024409);
    }

    final class C_0033111 implements C_6383824 {
        protected final C_6383824 f_7882105;
        protected final Supplier<C_6383824> f_2229669;
        private final int f_7012102;

        public C_0033111(C_6383824 c_6383824, Supplier<C_6383824> supplier) {
            this.f_7882105 = c_6383824;
            this.f_2229669 = supplier;
            this.f_7012102 = Objects.hash(c_6383824, supplier);
        }

        @Override
        public <A> Optional<C_6024409<A, ?>> m_7927086(C_9475358<A> c_9475358) {
            Optional<C_6024409<A, ?>> optional = this.f_7882105.m_7927086(c_9475358);
            return optional.isPresent() ? optional : this.f_2229669.get().m_7927086(c_9475358);
        }

        @Override
        public boolean equals(Object object) {
            if (object == this) {
                return true;
            }

            if (!(object instanceof C_6383824.C_0033111)) {
                return false;
            }

            C_6383824.C_0033111 c_0033111 = (C_6383824.C_0033111)object;
            return Objects.equals(this.f_7882105, c_0033111.f_7882105) && Objects.equals(this.f_2229669, c_0033111.f_2229669);
        }

        @Override
        public int hashCode() {
            return this.f_7012102;
        }
    }

    enum C_0312904 implements Supplier<C_6383824>, C_6383824 {
        f_3952889;

        @Override
        public <A> Optional<C_6024409<A, ?>> m_7927086(C_9475358<A> c_9475358) {
            return Optional.of(C_6024409.m_9107684(c_9475358));
        }

        public C_6383824 get() {
            return this;
        }
    }

    class C_0819705<B> implements C_6383824 {
        private final C_9475358<B> f_3933795;
        private final C_6024409<B, ?> f_3333780;
        private final int f_6319075;

        public C_0819705(C_9475358<B> c_9475358, C_6024409<B, ?> c_6024409) {
            this.f_3933795 = c_9475358;
            this.f_3333780 = c_6024409;
            this.f_6319075 = Objects.hash(c_9475358, c_6024409);
        }

        @Override
        public <A> Optional<C_6024409<A, ?>> m_7927086(C_9475358<A> c_9475358) {
            return c_9475358.m_0063014(this.f_3933795, this.f_3333780);
        }

        @Override
        public boolean equals(Object object) {
            if (object == this) {
                return true;
            }

            if (!(object instanceof C_6383824.C_0819705)) {
                return false;
            }

            C_6383824.C_0819705<?> c_0819705 = (C_6383824.C_0819705<?>)object;
            return Objects.equals(this.f_3933795, c_0819705.f_3933795) && Objects.equals(this.f_3333780, c_0819705.f_3333780);
        }

        @Override
        public int hashCode() {
            return this.f_6319075;
        }
    }

    final class C_5039258 implements C_6383824 {
        protected final List<C_6383824> f_6230824;
        private final int f_7804013;

        public C_5039258(List<C_6383824> list) {
            this.f_6230824 = ImmutableList.copyOf(list);
            this.f_7804013 = this.f_6230824.hashCode();
        }

        @Override
        public <A> Optional<C_6024409<A, ?>> m_7927086(C_9475358<A> c_9475358) {
            C_6024409<A, ?> c_6024409 = C_6024409.m_9107684(c_9475358);

            for (C_6383824 c_6383824 : this.f_6230824) {
                Optional<C_6024409<A, ?>> optional = this.m_5297703(c_6383824, c_6024409);
                if (!optional.isPresent()) {
                    return Optional.empty();
                }

                c_6024409 = optional.get();
            }

            return Optional.of(c_6024409);
        }

        protected <A, B> Optional<C_6024409<A, ?>> m_5297703(C_6383824 c_6383824, C_6024409<A, B> c_6024409) {
            return c_6383824.m_7927086(c_6024409.f_5147441.f_9173713).map(c_60244092 -> c_60244092.m_2705785(c_6024409));
        }

        @Override
        public boolean equals(Object object) {
            if (object == this) {
                return true;
            }

            if (!(object instanceof C_6383824.C_5039258)) {
                return false;
            }

            C_6383824.C_5039258 c_5039258 = (C_6383824.C_5039258)object;
            return Objects.equals(this.f_6230824, c_5039258.f_6230824);
        }

        @Override
        public int hashCode() {
            return this.f_7804013;
        }
    }

    class C_8613818 implements C_6383824 {
        protected final C_6383824 f_8768719;
        protected final C_1141128 f_8385444;
        protected final boolean f_3823829;
        private final int f_4205311;

        public C_8613818(C_6383824 c_6383824, C_1141128 c_1141128, boolean bl) {
            this.f_8768719 = c_6383824;
            this.f_8385444 = c_1141128;
            this.f_3823829 = bl;
            this.f_4205311 = Objects.hash(c_6383824, c_1141128, bl);
        }

        @Override
        public <A> Optional<C_6024409<A, ?>> m_7927086(C_9475358<A> c_9475358) {
            return c_9475358.m_6795985(this.f_8768719, this.f_8385444, this.f_3823829);
        }

        @Override
        public boolean equals(Object object) {
            if (object == this) {
                return true;
            }

            if (!(object instanceof C_6383824.C_8613818)) {
                return false;
            }

            C_6383824.C_8613818 c_8613818 = (C_6383824.C_8613818)object;
            return Objects.equals(this.f_8768719, c_8613818.f_8768719)
                && Objects.equals(this.f_8385444, c_8613818.f_8385444)
                && this.f_3823829 == c_8613818.f_3823829;
        }

        @Override
        public int hashCode() {
            return this.f_4205311;
        }
    }

    class C_8900926 implements C_6383824 {
        private final C_6383824 f_3387968;
        private final boolean f_8906393;
        private final int f_1320426;

        public C_8900926(C_6383824 c_6383824, boolean bl) {
            this.f_3387968 = c_6383824;
            this.f_8906393 = bl;
            this.f_1320426 = Objects.hash(c_6383824, bl);
        }

        @Override
        public <A> Optional<C_6024409<A, ?>> m_7927086(C_9475358<A> c_9475358) {
            return Optional.of(c_9475358.m_7956469(this.f_3387968, this.f_8906393));
        }

        @Override
        public boolean equals(Object object) {
            if (object == this) {
                return true;
            }

            if (!(object instanceof C_6383824.C_8900926)) {
                return false;
            }

            C_6383824.C_8900926 c_8900926 = (C_6383824.C_8900926)object;
            return Objects.equals(this.f_3387968, c_8900926.f_3387968) && this.f_8906393 == c_8900926.f_8906393;
        }

        @Override
        public int hashCode() {
            return this.f_1320426;
        }
    }
}

