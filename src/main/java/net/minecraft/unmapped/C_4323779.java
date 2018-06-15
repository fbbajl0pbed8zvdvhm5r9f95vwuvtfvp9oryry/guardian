package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableList.Builder;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.util.datafix.optics.ListTraversal;
import net.minecraft.util.datafix.optics.Optic;
import net.minecraft.util.datafix.optics.Optics;
import net.minecraft.util.datafix.optics.profunctors.TraversalP;

public final class C_4323779 implements C_4932706 {
    private final C_4932706 f_6223123;

    public C_4323779(C_4932706 c_4932706) {
        this.f_6223123 = c_4932706;
    }

    @Override
    public int m_8476351() {
        return this.f_6223123.m_8476351();
    }

    @Override
    public C_5898693 m_7227092(final C_5898693 c_5898693) {
        return new C_5898693() {
            @Override
            public C_9475358<?> apply(int i) {
                return C_3580359.m_3404371(C_4323779.this.f_6223123.m_7227092(c_5898693).apply(i));
            }
        };
    }

    @Override
    public <A, B> C_4820199<A, B> m_8351830(C_4820199<A, B> c_4820199, C_9475358<A> c_9475358, C_9475358<B> c_94753582) {
        return C_5898693.familyOptic(i -> {
            C_5812354<A, B> c_5812354 = this.f_6223123.m_8351830(c_4820199, c_9475358, c_94753582).apply(i);
            Set set = Sets.newHashSet(c_5812354.m_2788362());
            set.add(TraversalP.Mu.f_4082553);
            return new C_5812354<>(set, this.m_8278838(c_5812354.m_8946935()));
        });
    }

    private <S, T, A, B> Optic<?, ?, ?, A, B> m_8278838(Optic<?, S, T, A, B> optic) {
        return new ListTraversal<C_3327223<F, G>, C_3327223<F, G2>>().m_8115087(Optics.m_8615093()).m_1898193(optic);
    }

    @Override
    public IntFunction<C_6024409<?, ?>> m_4562459(C_5898693 c_5898693, IntFunction<C_6024409<?, ?>> intFunction) {
        return i -> {
            C_6024409<?, ?> c_6024409 = this.f_6223123.m_4562459(c_5898693, intFunction).apply(i);
            return this.m_0139042(this.m_7227092(c_5898693).apply(i), c_6024409);
        };
    }

    private <E> C_6024409<?, ?> m_0139042(C_9475358<?> c_9475358, C_6024409<E, ?> c_6024409) {
        return ((C_4323779.C_0384850)c_9475358).m_6579707(c_6024409);
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof C_4323779 && Objects.equals(this.f_6223123, ((C_4323779)object).f_6223123);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_6223123);
    }

    @Override
    public String toString() {
        return "CompoundList[" + this.f_6223123 + "]";
    }

    public static final class C_0384850<A> extends C_9475358<List<C_3327223<String, A>>> {
        protected final C_9475358<A> f_4195856;

        public C_0384850(C_9475358<A> c_9475358) {
            this.f_4195856 = c_9475358;
        }

        @Override
        public C_6024409<List<C_3327223<String, A>>, ?> m_7956469(C_6383824 c_6383824, boolean bl) {
            C_6024409<A, ?> c_6024409 = this.f_4195856.m_7075892(c_6383824);
            return this.m_6579707(c_6024409);
        }

        @Override
        public C_4932706 m_3750427() {
            return new C_4323779(this.f_4195856.m_0749758());
        }

        @Override
        public Optional<List<C_3327223<String, A>>> m_3233261() {
            return Optional.of(ImmutableList.of());
        }

        @Override
        public <FT, FR> C_6158535<C_5119210<List<C_3327223<String, A>>, ?, FT, FR>, C_9475358.C_6975227> m_3731442(
            C_9475358<FT> c_9475358, C_9475358<FR> c_94753582, C_9475358.C_4257505<FT, FR> c_4257505, boolean bl
        ) {
            C_6158535<C_5119210<A, ?, FT, FR>, C_9475358.C_6975227> c_6158535 = this.f_4195856.m_2851062(c_9475358, c_94753582, c_4257505, bl);
            return c_6158535.m_4062417(this::m_1099838);
        }

        private <FT, FR, B> C_5119210<List<C_3327223<String, A>>, ?, FT, FR> m_1099838(C_5119210<A, B, FT, FR> c_5119210) {
            return C_5119210.m_1474511(c_5119210.m_7823528(), c_5119210.m_4240683()).m_9597593(c_5119210);
        }

        public <B> C_6024409<List<C_3327223<String, A>>, ?> m_6579707(C_6024409<A, B> c_6024409) {
            C_9475358<B> c_9475358 = c_6024409.m_3758623().m_5158306();
            return m_7047252(this, c_6024409, C_5119210.m_1474511(this.f_4195856, c_9475358));
        }

        @Override
        public C_3327223<NbtElement, Optional<List<C_3327223<String, A>>>> m_8207017(NbtElement nbtElement) {
            if (nbtElement instanceof NbtCompound) {
                NbtCompound nbtCompound = ((NbtCompound)nbtElement).copy();
                Builder<C_3327223<String, A>> builder = ImmutableList.builder();

                for (String string : ImmutableSet.copyOf(nbtCompound.getKeys())) {
                    C_3327223<NbtElement, Optional<A>> c_3327223 = this.f_4195856.m_8207017(nbtCompound.get(string));
                    if (c_3327223.m_2074969().isPresent()) {
                        builder.add(C_3327223.m_4516495(string, c_3327223.m_2074969().get()));
                        nbtCompound.remove(string);
                    }
                }

                return C_3327223.m_4516495(nbtCompound, Optional.of(builder.build()));
            } else {
                return C_3327223.m_4516495(nbtElement, Optional.empty());
            }
        }

        public NbtElement m_7349089(NbtElement nbtElement, List<C_3327223<String, A>> list) {
            NbtCompound nbtCompound = nbtElement instanceof NbtCompound ? (NbtCompound)nbtElement : new NbtCompound();
            list.forEach(c_3327223 -> nbtCompound.put(c_3327223.m_1278000(), this.f_4195856.m_7349089(new NbtEnd(), c_3327223.m_2074969())));
            return nbtCompound;
        }

        @Override
        public String toString() {
            return "CompoundList[" + this.f_4195856 + "]";
        }

        @Override
        public boolean m_4705506(Object object, boolean bl) {
            return object instanceof C_4323779.C_0384850 && this.f_4195856.m_4705506(((C_4323779.C_0384850)object).f_4195856, bl);
        }

        @Override
        public int hashCode() {
            return this.f_4195856.hashCode();
        }
    }
}

