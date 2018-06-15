package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;
import net.minecraft.nbt.NbtCollection;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.datafix.optics.ListTraversal;
import net.minecraft.util.datafix.optics.Optic;
import net.minecraft.util.datafix.optics.profunctors.TraversalP;

public final class C_7470289 implements C_4932706 {
    private final C_4932706 f_9451195;

    public C_7470289(C_4932706 c_4932706) {
        this.f_9451195 = c_4932706;
    }

    @Override
    public int m_8476351() {
        return this.f_9451195.m_8476351();
    }

    @Override
    public C_5898693 m_7227092(final C_5898693 c_5898693) {
        return new C_5898693() {
            @Override
            public C_9475358<?> apply(int i) {
                return C_3580359.m_5294473(C_7470289.this.f_9451195.m_7227092(c_5898693).apply(i));
            }
        };
    }

    @Override
    public <A, B> C_4820199<A, B> m_8351830(C_4820199<A, B> c_4820199, C_9475358<A> c_9475358, C_9475358<B> c_94753582) {
        return C_5898693.familyOptic(i -> {
            C_5812354<A, B> c_5812354 = this.f_9451195.m_8351830(c_4820199, c_9475358, c_94753582).apply(i);
            Set set = Sets.newHashSet(c_5812354.m_2788362());
            set.add(TraversalP.Mu.f_4082553);
            return new C_5812354<>(set, this.m_3913860(c_5812354.m_8946935()));
        });
    }

    private <S, T, A, B> Optic<?, ?, ?, A, B> m_3913860(Optic<?, S, T, A, B> optic) {
        return new ListTraversal().m_1898193(optic);
    }

    @Override
    public IntFunction<C_6024409<?, ?>> m_4562459(C_5898693 c_5898693, IntFunction<C_6024409<?, ?>> intFunction) {
        return i -> {
            C_6024409<?, ?> c_6024409 = this.f_9451195.m_4562459(c_5898693, intFunction).apply(i);
            return this.m_3617921(this.m_7227092(c_5898693).apply(i), c_6024409);
        };
    }

    private <E> C_6024409<?, ?> m_3617921(C_9475358<?> c_9475358, C_6024409<E, ?> c_6024409) {
        return ((C_7470289.C_1583387)c_9475358).m_5398768(c_6024409);
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof C_7470289 && Objects.equals(this.f_9451195, ((C_7470289)object).f_9451195);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_9451195);
    }

    @Override
    public String toString() {
        return "List[" + this.f_9451195 + "]";
    }

    public static final class C_1583387<A> extends C_9475358<List<A>> {
        protected final C_9475358<A> f_8196265;

        public C_1583387(C_9475358<A> c_9475358) {
            this.f_8196265 = c_9475358;
        }

        @Override
        public C_6024409<List<A>, ?> m_7956469(C_6383824 c_6383824, boolean bl) {
            C_6024409<A, ?> c_6024409 = this.f_8196265.m_7075892(c_6383824);
            return this.m_5398768(c_6024409);
        }

        @Override
        public C_4932706 m_3750427() {
            return C_3580359.m_7051433(this.f_8196265.m_0749758());
        }

        @Override
        public Optional<List<A>> m_3233261() {
            return Optional.of(ImmutableList.of());
        }

        @Override
        public <FT, FR> C_6158535<C_5119210<List<A>, ?, FT, FR>, C_9475358.C_6975227> m_3731442(
            C_9475358<FT> c_9475358, C_9475358<FR> c_94753582, C_9475358.C_4257505<FT, FR> c_4257505, boolean bl
        ) {
            C_6158535<C_5119210<A, ?, FT, FR>, C_9475358.C_6975227> c_6158535 = this.f_8196265.m_2851062(c_9475358, c_94753582, c_4257505, bl);
            return c_6158535.m_4062417(this::m_9605113);
        }

        private <FT, FR, B> C_5119210<List<A>, ?, FT, FR> m_9605113(C_5119210<A, B, FT, FR> c_5119210) {
            return C_5119210.m_8319253(c_5119210.m_7823528(), c_5119210.m_4240683()).m_9597593(c_5119210);
        }

        public <B> C_6024409<List<A>, ?> m_5398768(C_6024409<A, B> c_6024409) {
            return m_7047252(this, c_6024409, C_5119210.m_8319253(this.f_8196265, c_6024409.m_3758623().m_5158306()));
        }

        @Override
        public C_3327223<NbtElement, Optional<List<A>>> m_8207017(NbtElement nbtElement) {
            if (nbtElement instanceof NbtCollection) {
                NbtCollection<?> nbtCollection = (NbtCollection<?>)nbtElement;
                List<A> list = Lists.newArrayList();

                for (NbtElement nbtElement2 : nbtCollection) {
                    C_3327223<NbtElement, Optional<A>> c_3327223 = this.f_8196265.m_8207017(nbtElement2);
                    if (!c_3327223.m_2074969().isPresent()) {
                        return C_3327223.m_4516495(nbtElement, Optional.empty());
                    }

                    list.add(c_3327223.m_2074969().get());
                }

                return C_3327223.m_4516495(new NbtEnd(), Optional.of(list));
            } else {
                return C_3327223.m_4516495(nbtElement, Optional.empty());
            }
        }

        public NbtElement m_7349089(NbtElement nbtElement, List<A> list) {
            NbtList nbtList = new NbtList();

            for (A object : list) {
                nbtList.add(this.f_8196265.m_7349089(new NbtEnd(), object));
            }

            return nbtList;
        }

        @Override
        public String toString() {
            return "List[" + this.f_8196265 + "]";
        }

        @Override
        public boolean m_4705506(Object object, boolean bl) {
            return object instanceof C_7470289.C_1583387 && this.f_8196265.m_4705506(((C_7470289.C_1583387)object).f_8196265, bl);
        }

        @Override
        public int hashCode() {
            return this.f_8196265.hashCode();
        }

        public C_9475358<A> m_4298319() {
            return this.f_8196265;
        }
    }
}

