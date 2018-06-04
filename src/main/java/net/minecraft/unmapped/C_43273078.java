package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

public interface C_43273078 {
    <A> Optional<C_14068168<A, ?>> m_34392379(C_50967849<A> c_50967849);

    static C_43273078 m_96913416() {
        return C_43273078.C_43892843.INSTANCE;
    }

    static C_43273078 m_75398829(List<C_43273078> list) {
        return new C_43273078.C_40718894(list);
    }

    static C_43273078 m_66561194(C_43273078 c_43273078, C_43273078 c_432730782) {
        if (Objects.equals(c_43273078, m_96913416())) {
            return c_432730782;
        } else {
            return Objects.equals(c_432730782, m_96913416()) ? c_43273078 : m_75398829(ImmutableList.of(c_43273078, c_432730782));
        }
    }

    static C_43273078 m_67707076(C_43273078 c_43273078, Supplier<C_43273078> supplier) {
        return new C_43273078.C_13487028(c_43273078, supplier);
    }

    static C_43273078 m_64424064(C_43273078 c_43273078, boolean bl) {
        return new C_43273078.C_58590567(c_43273078, bl);
    }

    static C_43273078 m_41491619(C_43273078 c_43273078, Consumer<C_50967849<?>> consumer) {
        return c_43273078;
    }

    static C_43273078 m_28657576(C_43273078 c_43273078, C_09727929 c_09727929, boolean bl) {
        return new C_43273078.C_79327153(c_43273078, c_09727929, bl);
    }

    static <B> C_43273078 m_58743235(C_50967849<B> c_50967849, C_14068168<B, ?> c_14068168) {
        return new C_43273078.C_86987524<>(c_50967849, c_14068168);
    }

    final class C_13487028 implements C_43273078 {
        protected final C_43273078 f_67638194;
        protected final Supplier<C_43273078> f_22431580;
        private final int f_68764626;

        public C_13487028(C_43273078 c_43273078, Supplier<C_43273078> supplier) {
            this.f_67638194 = c_43273078;
            this.f_22431580 = supplier;
            this.f_68764626 = Objects.hash(c_43273078, supplier);
        }

        @Override
        public <A> Optional<C_14068168<A, ?>> m_34392379(C_50967849<A> c_50967849) {
            Optional<C_14068168<A, ?>> optional = this.f_67638194.m_34392379(c_50967849);
            return optional.isPresent() ? optional : this.f_22431580.get().m_34392379(c_50967849);
        }

        @Override
        public boolean equals(Object object) {
            if (object == this) {
                return true;
            }

            if (!(object instanceof C_43273078.C_13487028)) {
                return false;
            }

            C_43273078.C_13487028 c_13487028 = (C_43273078.C_13487028)object;
            return Objects.equals(this.f_67638194, c_13487028.f_67638194) && Objects.equals(this.f_22431580, c_13487028.f_22431580);
        }

        @Override
        public int hashCode() {
            return this.f_68764626;
        }
    }

    final class C_40718894 implements C_43273078 {
        protected final List<C_43273078> f_60427135;
        private final int f_09940768;

        public C_40718894(List<C_43273078> list) {
            this.f_60427135 = ImmutableList.copyOf(list);
            this.f_09940768 = this.f_60427135.hashCode();
        }

        @Override
        public <A> Optional<C_14068168<A, ?>> m_34392379(C_50967849<A> c_50967849) {
            C_14068168<A, ?> c_14068168 = C_14068168.m_19849292(c_50967849);

            for (C_43273078 c_43273078 : this.f_60427135) {
                Optional<C_14068168<A, ?>> optional = this.m_86932289(c_43273078, c_14068168);
                if (!optional.isPresent()) {
                    return Optional.empty();
                }

                c_14068168 = optional.get();
            }

            return Optional.of(c_14068168);
        }

        protected <A, B> Optional<C_14068168<A, ?>> m_86932289(C_43273078 c_43273078, C_14068168<A, B> c_14068168) {
            return c_43273078.m_34392379(c_14068168.f_16769381.f_28532244).map(c_140681682 -> c_140681682.m_99819015(c_14068168));
        }

        @Override
        public boolean equals(Object object) {
            if (object == this) {
                return true;
            }

            if (!(object instanceof C_43273078.C_40718894)) {
                return false;
            }

            C_43273078.C_40718894 c_40718894 = (C_43273078.C_40718894)object;
            return Objects.equals(this.f_60427135, c_40718894.f_60427135);
        }

        @Override
        public int hashCode() {
            return this.f_09940768;
        }
    }

    enum C_43892843 implements Supplier<C_43273078>, C_43273078 {
        INSTANCE;

        @Override
        public <A> Optional<C_14068168<A, ?>> m_34392379(C_50967849<A> c_50967849) {
            return Optional.of(C_14068168.m_19849292(c_50967849));
        }

        public C_43273078 get() {
            return this;
        }
    }

    class C_58590567 implements C_43273078 {
        private final C_43273078 f_43644920;
        private final boolean f_35376306;
        private final int f_20953055;

        public C_58590567(C_43273078 c_43273078, boolean bl) {
            this.f_43644920 = c_43273078;
            this.f_35376306 = bl;
            this.f_20953055 = Objects.hash(c_43273078, bl);
        }

        @Override
        public <A> Optional<C_14068168<A, ?>> m_34392379(C_50967849<A> c_50967849) {
            return Optional.of(c_50967849.m_12519100(this.f_43644920, this.f_35376306));
        }

        @Override
        public boolean equals(Object object) {
            if (object == this) {
                return true;
            }

            if (!(object instanceof C_43273078.C_58590567)) {
                return false;
            }

            C_43273078.C_58590567 c_58590567 = (C_43273078.C_58590567)object;
            return Objects.equals(this.f_43644920, c_58590567.f_43644920) && this.f_35376306 == c_58590567.f_35376306;
        }

        @Override
        public int hashCode() {
            return this.f_20953055;
        }
    }

    class C_79327153 implements C_43273078 {
        protected final C_43273078 f_95308112;
        protected final C_09727929 f_89205771;
        protected final boolean f_17896971;
        private final int f_84881112;

        public C_79327153(C_43273078 c_43273078, C_09727929 c_09727929, boolean bl) {
            this.f_95308112 = c_43273078;
            this.f_89205771 = c_09727929;
            this.f_17896971 = bl;
            this.f_84881112 = Objects.hash(c_43273078, c_09727929, bl);
        }

        @Override
        public <A> Optional<C_14068168<A, ?>> m_34392379(C_50967849<A> c_50967849) {
            return c_50967849.m_05985055(this.f_95308112, this.f_89205771, this.f_17896971);
        }

        @Override
        public boolean equals(Object object) {
            if (object == this) {
                return true;
            }

            if (!(object instanceof C_43273078.C_79327153)) {
                return false;
            }

            C_43273078.C_79327153 c_79327153 = (C_43273078.C_79327153)object;
            return Objects.equals(this.f_95308112, c_79327153.f_95308112)
                && Objects.equals(this.f_89205771, c_79327153.f_89205771)
                && this.f_17896971 == c_79327153.f_17896971;
        }

        @Override
        public int hashCode() {
            return this.f_84881112;
        }
    }

    class C_86987524<B> implements C_43273078 {
        private final C_50967849<B> f_87802644;
        private final C_14068168<B, ?> f_17217926;
        private final int f_99181550;

        public C_86987524(C_50967849<B> c_50967849, C_14068168<B, ?> c_14068168) {
            this.f_87802644 = c_50967849;
            this.f_17217926 = c_14068168;
            this.f_99181550 = Objects.hash(c_50967849, c_14068168);
        }

        @Override
        public <A> Optional<C_14068168<A, ?>> m_34392379(C_50967849<A> c_50967849) {
            return c_50967849.m_73092692(this.f_87802644, this.f_17217926);
        }

        @Override
        public boolean equals(Object object) {
            if (object == this) {
                return true;
            }

            if (!(object instanceof C_43273078.C_86987524)) {
                return false;
            }

            C_43273078.C_86987524<?> c_86987524 = (C_43273078.C_86987524<?>)object;
            return Objects.equals(this.f_87802644, c_86987524.f_87802644) && Objects.equals(this.f_17217926, c_86987524.f_17217926);
        }

        @Override
        public int hashCode() {
            return this.f_99181550;
        }
    }
}

