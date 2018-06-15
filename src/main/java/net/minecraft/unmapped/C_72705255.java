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

public final class C_72705255 implements C_00455740 {
    private final C_00455740 f_40601426;

    public C_72705255(C_00455740 c_00455740) {
        this.f_40601426 = c_00455740;
    }

    @Override
    public int m_85556432() {
        return this.f_40601426.m_85556432();
    }

    @Override
    public C_97844159 m_32019652(final C_97844159 c_97844159) {
        return new C_97844159() {
            @Override
            public C_50967849<?> m_44626138(int i) {
                return C_17592268.m_48117320(C_72705255.this.f_40601426.m_32019652(c_97844159).m_44626138(i));
            }
        };
    }

    @Override
    public <A, B> C_73660072<A, B> m_03443722(C_73660072<A, B> c_73660072, C_50967849<A> c_50967849, C_50967849<B> c_509678492) {
        return C_97844159.m_46992819(i -> {
            C_90959896<A, B> c_90959896 = this.f_40601426.m_03443722(c_73660072, c_50967849, c_509678492).m_76483207(i);
            Set set = Sets.newHashSet(c_90959896.m_06670901());
            set.add(TraversalP.Mu.f_62211163);
            return new C_90959896<>(set, this.m_86707712(c_90959896.m_81045818()));
        });
    }

    private <S, T, A, B> Optic<?, ?, ?, A, B> m_86707712(Optic<?, S, T, A, B> optic) {
        return new ListTraversal<C_16692459<F, G>, C_16692459<F, G2>>().m_58568926(Optics.m_86062014()).m_22645825(optic);
    }

    @Override
    public IntFunction<C_14068168<?, ?>> m_75474130(C_97844159 c_97844159, IntFunction<C_14068168<?, ?>> intFunction) {
        return i -> {
            C_14068168<?, ?> c_14068168 = this.f_40601426.m_75474130(c_97844159, intFunction).apply(i);
            return this.m_90674578(this.m_32019652(c_97844159).m_44626138(i), c_14068168);
        };
    }

    private <E> C_14068168<?, ?> m_90674578(C_50967849<?> c_50967849, C_14068168<E, ?> c_14068168) {
        return ((C_72705255.C_67469142)c_50967849).m_00997480(c_14068168);
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof C_72705255 && Objects.equals(this.f_40601426, ((C_72705255)object).f_40601426);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_40601426);
    }

    @Override
    public String toString() {
        return "CompoundList[" + this.f_40601426 + "]";
    }

    public static final class C_67469142<A> extends C_50967849<List<C_16692459<String, A>>> {
        protected final C_50967849<A> f_22666024;

        public C_67469142(C_50967849<A> c_50967849) {
            this.f_22666024 = c_50967849;
        }

        @Override
        public C_14068168<List<C_16692459<String, A>>, ?> m_12519100(C_43273078 c_43273078, boolean bl) {
            C_14068168<A, ?> c_14068168 = this.f_22666024.m_20121883(c_43273078);
            return this.m_00997480(c_14068168);
        }

        @Override
        public C_00455740 m_13396519() {
            return new C_72705255(this.f_22666024.m_67221555());
        }

        @Override
        public Optional<List<C_16692459<String, A>>> m_96014641() {
            return Optional.of(ImmutableList.of());
        }

        @Override
        public <FT, FR> C_24124181<C_77493202<List<C_16692459<String, A>>, ?, FT, FR>, C_50967849.C_15783759> m_64813052(
            C_50967849<FT> c_50967849, C_50967849<FR> c_509678492, C_50967849.C_28423354<FT, FR> c_28423354, boolean bl
        ) {
            C_24124181<C_77493202<A, ?, FT, FR>, C_50967849.C_15783759> c_24124181 = this.f_22666024.m_51044219(c_50967849, c_509678492, c_28423354, bl);
            return c_24124181.m_56666845(this::m_65160630);
        }

        private <FT, FR, B> C_77493202<List<C_16692459<String, A>>, ?, FT, FR> m_65160630(C_77493202<A, B, FT, FR> c_77493202) {
            return C_77493202.m_02744166(c_77493202.m_56697986(), c_77493202.m_21889140()).m_24769189(c_77493202);
        }

        public <B> C_14068168<List<C_16692459<String, A>>, ?> m_00997480(C_14068168<A, B> c_14068168) {
            C_50967849<B> c_50967849 = c_14068168.m_17381176().m_55360476();
            return m_56118038(this, c_14068168, C_77493202.m_02744166(this.f_22666024, c_50967849));
        }

        @Override
        public C_16692459<NbtElement, Optional<List<C_16692459<String, A>>>> m_84768565(NbtElement nbtElement) {
            if (nbtElement instanceof NbtCompound) {
                NbtCompound nbtCompound = ((NbtCompound)nbtElement).copy();
                Builder<C_16692459<String, A>> builder = ImmutableList.builder();

                for (String string : ImmutableSet.copyOf(nbtCompound.getKeys())) {
                    C_16692459<NbtElement, Optional<A>> c_16692459 = this.f_22666024.m_84768565(nbtCompound.get(string));
                    if (c_16692459.m_43755248().isPresent()) {
                        builder.add(C_16692459.m_80240729(string, c_16692459.m_43755248().get()));
                        nbtCompound.remove(string);
                    }
                }

                return C_16692459.m_80240729(nbtCompound, Optional.of(builder.build()));
            } else {
                return C_16692459.m_80240729(nbtElement, Optional.empty());
            }
        }

        public NbtElement m_94818238(NbtElement nbtElement, List<C_16692459<String, A>> list) {
            NbtCompound nbtCompound = nbtElement instanceof NbtCompound ? (NbtCompound)nbtElement : new NbtCompound();
            list.forEach(c_16692459 -> nbtCompound.put(c_16692459.m_91473050(), this.f_22666024.m_45288681(new NbtEnd(), c_16692459.m_43755248())));
            return nbtCompound;
        }

        @Override
        public String toString() {
            return "CompoundList[" + this.f_22666024 + "]";
        }

        @Override
        public boolean m_26727293(Object object, boolean bl) {
            return object instanceof C_72705255.C_67469142 && this.f_22666024.m_26727293(((C_72705255.C_67469142)object).f_22666024, bl);
        }

        @Override
        public int hashCode() {
            return this.f_22666024.hashCode();
        }
    }
}

