package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;
import java.util.function.IntFunction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;

public final class C_5685649 implements C_4932706 {
    private final String f_6593281;
    private final C_4932706 f_1366083;

    public C_5685649(String string, C_4932706 c_4932706) {
        this.f_6593281 = string;
        this.f_1366083 = c_4932706;
    }

    @Override
    public int m_8476351() {
        return this.f_1366083.m_8476351();
    }

    @Override
    public C_5898693 m_7227092(final C_5898693 c_5898693) {
        return new C_5898693() {
            @Override
            public C_9475358<?> apply(int i) {
                return C_3580359.m_6752539(C_5685649.this.f_6593281, C_5685649.this.f_1366083.m_7227092(c_5898693).apply(i));
            }
        };
    }

    @Override
    public <A, B> C_4820199<A, B> m_8351830(C_4820199<A, B> c_4820199, C_9475358<A> c_9475358, C_9475358<B> c_94753582) {
        return C_5898693.familyOptic(i -> this.f_1366083.m_8351830(c_4820199, c_9475358, c_94753582).apply(i));
    }

    @Override
    public IntFunction<C_6024409<?, ?>> m_4562459(C_5898693 c_5898693, IntFunction<C_6024409<?, ?>> intFunction) {
        return this.f_1366083.m_4562459(c_5898693, intFunction);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_5685649)) {
            return false;
        }

        C_5685649 c_5685649 = (C_5685649)object;
        return Objects.equals(this.f_6593281, c_5685649.f_6593281) && Objects.equals(this.f_1366083, c_5685649.f_1366083);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_6593281, this.f_1366083);
    }

    @Override
    public String toString() {
        return "NameTag[" + this.f_6593281 + ": " + this.f_1366083 + "]";
    }

    public static final class C_2973896<A> extends C_9475358<A> {
        protected final String f_0180060;
        protected final C_9475358<A> f_9113266;

        public C_2973896(String string, C_9475358<A> c_9475358) {
            this.f_0180060 = string;
            this.f_9113266 = c_9475358;
        }

        @Override
        public C_6024409<A, ?> m_7956469(C_6383824 c_6383824, boolean bl) {
            C_6024409<A, ?> c_6024409 = this.f_9113266.m_7075892(c_6383824);
            return C_6024409.m_3473324(this.m_8437723(c_6024409.m_3758623()), c_6024409.m_9722118());
        }

        private <B> C_2344460<A, ?> m_8437723(C_2344460<A, B> c_2344460) {
            return Objects.equals(c_2344460.m_7649838(), C_9972680.m_9652410())
                ? C_2344460.m_0056011(this)
                : C_2344460.m_9013576(this, C_3580359.m_6752539(this.f_0180060, c_2344460.m_5158306()), c_2344460.m_7649838());
        }

        @Override
        public C_4932706 m_3750427() {
            return C_3580359.m_4864217(this.f_0180060, this.f_9113266.m_0749758());
        }

        @Override
        public C_3327223<NbtElement, Optional<A>> m_8207017(NbtElement nbtElement) {
            if (nbtElement instanceof NbtCompound) {
                NbtCompound nbtCompound = (NbtCompound)nbtElement;
                if (nbtCompound.contains(this.f_0180060)) {
                    NbtElement nbtElement2 = nbtCompound.get(this.f_0180060);
                    Optional<A> optional = this.f_9113266.m_8207017(nbtElement2).m_2074969();
                    if (optional.isPresent()) {
                        NbtCompound nbtCompound2 = nbtCompound.copy();
                        nbtCompound2.remove(this.f_0180060);
                        return C_3327223.m_4516495(nbtCompound2, optional);
                    }
                }
            }

            return C_3327223.m_4516495(nbtElement, Optional.empty());
        }

        @Override
        public NbtElement m_7349089(NbtElement nbtElement, A object) {
            NbtCompound nbtCompound = nbtElement instanceof NbtCompound ? (NbtCompound)nbtElement : new NbtCompound();
            nbtCompound.put(this.f_0180060, this.f_9113266.m_7349089(new NbtEnd(), object));
            return nbtCompound;
        }

        @Override
        public String toString() {
            return "Tag[\"" + this.f_0180060 + "\", " + this.f_9113266 + "]";
        }

        @Override
        public boolean m_4705506(Object object, boolean bl) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                C_5685649.C_2973896<?> c_2973896 = (C_5685649.C_2973896<?>)object;
                return Objects.equals(this.f_0180060, c_2973896.f_0180060) && this.f_9113266.m_4705506(c_2973896.f_9113266, bl);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.f_0180060, this.f_9113266);
        }

        @Override
        public Optional<C_9475358<?>> m_5412115(String string) {
            return Objects.equals(string, this.f_0180060) ? Optional.of(this.f_9113266) : Optional.empty();
        }

        @Override
        public Optional<A> m_3233261() {
            return this.f_9113266.m_3233261();
        }

        @Override
        public <FT, FR> C_6158535<C_5119210<A, ?, FT, FR>, C_9475358.C_6975227> m_3731442(
            C_9475358<FT> c_9475358, C_9475358<FR> c_94753582, C_9475358.C_4257505<FT, FR> c_4257505, boolean bl
        ) {
            return this.f_9113266.m_2851062(c_9475358, c_94753582, c_4257505, bl).m_4062417(this::m_0338424);
        }

        private <B, FT, FR> C_5119210<A, B, FT, FR> m_0338424(C_5119210<A, B, FT, FR> c_5119210) {
            return new C_5119210<>(
                c_5119210.m_1043375(),
                C_3580359.m_6752539(this.f_0180060, c_5119210.m_7823528()),
                C_3580359.m_6752539(this.f_0180060, c_5119210.m_4240683()),
                c_5119210.m_2183758(),
                c_5119210.m_1702592(),
                c_5119210.m_6143692()
            );
        }

        public String m_5022255() {
            return this.f_0180060;
        }

        public C_9475358<A> m_2238676() {
            return this.f_9113266;
        }
    }
}

