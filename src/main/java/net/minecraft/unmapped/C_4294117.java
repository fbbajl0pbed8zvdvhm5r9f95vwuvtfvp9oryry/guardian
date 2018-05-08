package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.IntFunction;
import net.minecraft.nbt.NbtElement;

public final class C_4294117 implements C_4932706 {
    private final C_4932706 f_6775896;
    private final Function<NbtElement, NbtElement> f_3758718;
    private final Function<NbtElement, NbtElement> f_1836197;

    public C_4294117(C_4932706 c_4932706, Function<NbtElement, NbtElement> function, Function<NbtElement, NbtElement> function2) {
        this.f_6775896 = c_4932706;
        this.f_3758718 = function;
        this.f_1836197 = function2;
    }

    @Override
    public int m_8476351() {
        return this.f_6775896.m_8476351();
    }

    @Override
    public C_5898693 m_7227092(C_5898693 c_5898693) {
        return i -> C_3580359.m_4264755(this.f_6775896.m_7227092(c_5898693).apply(i), this.f_3758718, this.f_1836197);
    }

    @Override
    public <A, B> C_4820199<A, B> m_8351830(C_4820199<A, B> c_4820199, C_9475358<A> c_9475358, C_9475358<B> c_94753582) {
        return C_5898693.familyOptic(i -> this.f_6775896.m_8351830(c_4820199, c_9475358, c_94753582).apply(i));
    }

    @Override
    public IntFunction<C_6024409<?, ?>> m_4562459(C_5898693 c_5898693, IntFunction<C_6024409<?, ?>> intFunction) {
        return i -> {
            C_6024409<?, ?> c_6024409 = this.f_6775896.m_4562459(c_5898693, intFunction).apply(i);
            return this.m_6474572(c_5898693, i, c_6024409);
        };
    }

    private <A> C_6024409<A, ?> m_6474572(C_5898693 c_5898693, int i, C_6024409<A, ?> c_6024409) {
        return C_4294117.C_9454067.m_0483433((C_4294117.C_9454067<A>)this.m_7227092(c_5898693).apply(i), c_6024409);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_4294117)) {
            return false;
        }

        C_4294117 c_4294117 = (C_4294117)object;
        return Objects.equals(this.f_6775896, c_4294117.f_6775896)
            && Objects.equals(this.f_3758718, c_4294117.f_3758718)
            && Objects.equals(this.f_1836197, c_4294117.f_1836197);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_6775896, this.f_3758718, this.f_1836197);
    }

    @Override
    public String toString() {
        return "Hook[" + this.f_6775896 + ", " + this.f_3758718 + ", " + this.f_1836197 + "]";
    }

    public static final class C_9454067<A> extends C_9475358<A> {
        private final C_9475358<A> f_6843882;
        private final Function<NbtElement, NbtElement> f_1024043;
        private final Function<NbtElement, NbtElement> f_8314765;

        public C_9454067(C_9475358<A> c_9475358, Function<NbtElement, NbtElement> function, Function<NbtElement, NbtElement> function2) {
            this.f_6843882 = c_9475358;
            this.f_1024043 = function;
            this.f_8314765 = function2;
        }

        @Override
        public C_3327223<NbtElement, Optional<A>> m_8207017(NbtElement nbtElement) {
            return this.f_6843882.m_8207017(this.f_1024043.apply(nbtElement));
        }

        @Override
        public NbtElement m_7349089(NbtElement nbtElement, A object) {
            return this.f_8314765.apply(this.f_6843882.m_7349089(nbtElement, object));
        }

        @Override
        public C_6024409<A, ?> m_7956469(C_6383824 c_6383824, boolean bl) {
            return m_0483433(this, this.f_6843882.m_7075892(c_6383824));
        }

        @Override
        public C_4932706 m_3750427() {
            return C_3580359.m_3073695(this.f_6843882.m_0749758(), this.f_1024043, this.f_8314765);
        }

        @Override
        public Optional<C_9100291.C_1267420<?>> m_6137936(String string, int i) {
            return this.f_6843882.m_6137936(string, i);
        }

        @Override
        public Optional<C_9475358<?>> m_9558799(int i) {
            return this.f_6843882.m_9558799(i);
        }

        @Override
        public Optional<C_9475358<?>> m_5412115(String string) {
            return this.f_6843882.m_5412115(string);
        }

        @Override
        public Optional<A> m_3233261() {
            return this.f_6843882.m_3233261();
        }

        @Override
        public <FT, FR> C_6158535<C_5119210<A, ?, FT, FR>, C_9475358.C_6975227> m_3731442(
            C_9475358<FT> c_9475358, C_9475358<FR> c_94753582, C_9475358.C_4257505<FT, FR> c_4257505, boolean bl
        ) {
            return this.f_6843882
                .m_2851062(c_9475358, c_94753582, c_4257505, bl)
                .m_4062417(c_5119210 -> m_2239102((C_5119210<A, ?, FT, FR>)c_5119210, this.f_1024043, this.f_8314765));
        }

        public static <A, B> C_6024409<A, ?> m_0483433(C_4294117.C_9454067<A> c_9454067, C_6024409<A, B> c_6024409) {
            return Objects.equals(c_6024409.m_3758623().m_7649838(), C_9972680.m_9652410())
                ? C_6024409.m_9107684(c_9454067)
                : m_7047252(
                    c_9454067,
                    c_6024409,
                    m_2239102(
                        C_3580359.m_8750275(c_6024409.m_3758623().m_5056772(), c_6024409.m_3758623().m_5158306()), c_9454067.f_1024043, c_9454067.f_8314765
                    )
                );
        }

        protected static <A, B, FT, FR> C_5119210<A, B, FT, FR> m_2239102(
            C_5119210<A, B, FT, FR> c_5119210, Function<NbtElement, NbtElement> function, Function<NbtElement, NbtElement> function2
        ) {
            return new C_5119210<>(
                c_5119210.m_1043375(),
                C_3580359.m_4264755(c_5119210.m_7823528(), function, function2),
                C_3580359.m_4264755(c_5119210.m_4240683(), function, function2),
                c_5119210.m_2183758(),
                c_5119210.m_1702592(),
                c_5119210.m_6143692()
            );
        }

        @Override
        public String toString() {
            return "HookType[" + this.f_6843882 + ", " + this.f_1024043 + ", " + this.f_8314765 + "]";
        }

        @Override
        public boolean m_4705506(Object object, boolean bl) {
            if (!(object instanceof C_4294117.C_9454067)) {
                return false;
            }

            C_4294117.C_9454067<?> c_9454067 = (C_4294117.C_9454067<?>)object;
            return this.f_6843882.m_4705506(c_9454067.f_6843882, bl)
                && Objects.equals(this.f_1024043, c_9454067.f_1024043)
                && Objects.equals(this.f_8314765, c_9454067.f_8314765);
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_6843882, this.f_1024043, this.f_8314765);
        }
    }
}

