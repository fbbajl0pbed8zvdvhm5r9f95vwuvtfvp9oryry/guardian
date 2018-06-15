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

public final class C_49663353 implements C_00455740 {
    private final C_00455740 f_36918091;

    public C_49663353(C_00455740 c_00455740) {
        this.f_36918091 = c_00455740;
    }

    @Override
    public int m_85556432() {
        return this.f_36918091.m_85556432();
    }

    @Override
    public C_97844159 m_32019652(final C_97844159 c_97844159) {
        return new C_97844159() {
            @Override
            public C_50967849<?> m_44626138(int i) {
                return C_17592268.m_88160853(C_49663353.this.f_36918091.m_32019652(c_97844159).m_44626138(i));
            }
        };
    }

    @Override
    public <A, B> C_73660072<A, B> m_03443722(C_73660072<A, B> c_73660072, C_50967849<A> c_50967849, C_50967849<B> c_509678492) {
        return C_97844159.m_46992819(i -> {
            C_90959896<A, B> c_90959896 = this.f_36918091.m_03443722(c_73660072, c_50967849, c_509678492).m_76483207(i);
            Set set = Sets.newHashSet(c_90959896.m_06670901());
            set.add(TraversalP.Mu.f_62211163);
            return new C_90959896<>(set, this.m_43993403(c_90959896.m_81045818()));
        });
    }

    private <S, T, A, B> Optic<?, ?, ?, A, B> m_43993403(Optic<?, S, T, A, B> optic) {
        return new ListTraversal().m_22645825(optic);
    }

    @Override
    public IntFunction<C_14068168<?, ?>> m_75474130(C_97844159 c_97844159, IntFunction<C_14068168<?, ?>> intFunction) {
        return i -> {
            C_14068168<?, ?> c_14068168 = this.f_36918091.m_75474130(c_97844159, intFunction).apply(i);
            return this.m_17593430(this.m_32019652(c_97844159).m_44626138(i), c_14068168);
        };
    }

    private <E> C_14068168<?, ?> m_17593430(C_50967849<?> c_50967849, C_14068168<E, ?> c_14068168) {
        return ((C_49663353.C_24725443)c_50967849).m_05261528(c_14068168);
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof C_49663353 && Objects.equals(this.f_36918091, ((C_49663353)object).f_36918091);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_36918091);
    }

    @Override
    public String toString() {
        return "List[" + this.f_36918091 + "]";
    }

    public static final class C_24725443<A> extends C_50967849<List<A>> {
        protected final C_50967849<A> f_28866850;

        public C_24725443(C_50967849<A> c_50967849) {
            this.f_28866850 = c_50967849;
        }

        @Override
        public C_14068168<List<A>, ?> m_12519100(C_43273078 c_43273078, boolean bl) {
            C_14068168<A, ?> c_14068168 = this.f_28866850.m_20121883(c_43273078);
            return this.m_05261528(c_14068168);
        }

        @Override
        public C_00455740 m_13396519() {
            return C_17592268.m_99867739(this.f_28866850.m_67221555());
        }

        @Override
        public Optional<List<A>> m_96014641() {
            return Optional.of(ImmutableList.of());
        }

        @Override
        public <FT, FR> C_24124181<C_77493202<List<A>, ?, FT, FR>, C_50967849.C_15783759> m_64813052(
            C_50967849<FT> c_50967849, C_50967849<FR> c_509678492, C_50967849.C_28423354<FT, FR> c_28423354, boolean bl
        ) {
            C_24124181<C_77493202<A, ?, FT, FR>, C_50967849.C_15783759> c_24124181 = this.f_28866850.m_51044219(c_50967849, c_509678492, c_28423354, bl);
            return c_24124181.m_56666845(this::m_00980152);
        }

        private <FT, FR, B> C_77493202<List<A>, ?, FT, FR> m_00980152(C_77493202<A, B, FT, FR> c_77493202) {
            return C_77493202.m_34609176(c_77493202.m_56697986(), c_77493202.m_21889140()).m_24769189(c_77493202);
        }

        public <B> C_14068168<List<A>, ?> m_05261528(C_14068168<A, B> c_14068168) {
            return m_56118038(this, c_14068168, C_77493202.m_34609176(this.f_28866850, c_14068168.m_17381176().m_55360476()));
        }

        @Override
        public C_16692459<NbtElement, Optional<List<A>>> m_84768565(NbtElement nbtElement) {
            if (nbtElement instanceof NbtCollection) {
                NbtCollection<?> nbtCollection = (NbtCollection<?>)nbtElement;
                List<A> list = Lists.newArrayList();

                for (NbtElement nbtElement2 : nbtCollection) {
                    C_16692459<NbtElement, Optional<A>> c_16692459 = this.f_28866850.m_84768565(nbtElement2);
                    if (!c_16692459.m_43755248().isPresent()) {
                        return C_16692459.m_80240729(nbtElement, Optional.empty());
                    }

                    list.add(c_16692459.m_43755248().get());
                }

                return C_16692459.m_80240729(new NbtEnd(), Optional.of(list));
            } else {
                return C_16692459.m_80240729(nbtElement, Optional.empty());
            }
        }

        public NbtElement m_70674531(NbtElement nbtElement, List<A> list) {
            NbtList nbtList = new NbtList();

            for (A object : list) {
                nbtList.add(this.f_28866850.m_45288681(new NbtEnd(), object));
            }

            return nbtList;
        }

        @Override
        public String toString() {
            return "List[" + this.f_28866850 + "]";
        }

        @Override
        public boolean m_26727293(Object object, boolean bl) {
            return object instanceof C_49663353.C_24725443 && this.f_28866850.m_26727293(((C_49663353.C_24725443)object).f_28866850, bl);
        }

        @Override
        public int hashCode() {
            return this.f_28866850.hashCode();
        }

        public C_50967849<A> m_71077336() {
            return this.f_28866850;
        }
    }
}

