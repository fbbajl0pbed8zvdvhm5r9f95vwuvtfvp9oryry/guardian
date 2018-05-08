package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.IntFunction;
import javax.annotation.Nullable;
import net.minecraft.util.Utils;
import net.minecraft.util.datafix.optics.Optic;

public final class C_07618270 implements C_97844159 {
    private final String f_30325840;
    private final C_00455740 f_19573267;
    private final int f_77423158;
    private final Int2ObjectMap<C_38778525.C_10384424<?>> f_62248441 = new Int2ObjectOpenHashMap<>();
    private final int f_82555845;

    public C_07618270(String string, C_00455740 c_00455740) {
        this.f_30325840 = string;
        this.f_19573267 = c_00455740;
        this.f_77423158 = c_00455740.m_85556432();
        this.f_82555845 = Objects.hashCode(c_00455740);
    }

    public static <A, B> C_78771397<A, B> m_30483289(C_50967849<?> c_50967849, C_50967849<?> c_509678492, C_40598989<C_33132821<Object, A, B>> c_40598989) {
        return C_78771397.m_46506640((C_50967849<A>)c_50967849, (C_50967849<B>)c_509678492, c_40598989);
    }

    public <A> C_38778525.C_10384424<A> m_36278400(C_50967849<A> c_50967849, @Nullable C_07618270 c_07618270) {
        if (c_07618270 == null) {
            C_00455740 c_00455740 = c_50967849.m_67221555();
            if (Objects.equals(this.f_19573267, c_00455740)) {
                c_07618270 = this;
            } else {
                c_07618270 = new C_07618270("ruled " + this.f_30325840, c_00455740);
            }
        }

        C_38778525.C_10384424<A> c_10384424 = null;

        for (int i = 0; i < c_07618270.f_77423158; i++) {
            C_38778525.C_10384424<?> c_103844242 = c_07618270.m_80659540(i);
            C_50967849<?> c_509678492 = c_103844242.m_26114401();
            if (c_50967849.m_26727293(c_509678492, true)) {
                c_10384424 = (C_38778525.C_10384424<A>)c_103844242;
                break;
            }
        }

        if (c_10384424 == null) {
            throw new IllegalStateException("Couldn't determine the new type properly");
        } else {
            return c_10384424;
        }
    }

    public String m_75829575() {
        return this.f_30325840;
    }

    public C_00455740 m_38525529() {
        return this.f_19573267;
    }

    public int m_90670445() {
        return this.f_77423158;
    }

    public IntFunction<C_14068168<?, ?>> m_36021480(C_84002844 c_84002844) {
        return i -> {
            C_14068168<?, ?> c_14068168 = c_84002844.m_30272143(i);
            return C_14068168.m_93682829(
                m_30483289(
                    c_14068168.m_17381176().m_18281443(),
                    c_14068168.m_17381176().m_55360476(),
                    C_14737447.m_53409124(this.m_80659540(i), c_14068168, c_84002844, i)
                ),
                c_14068168.m_24310443()
            );
        };
    }

    public C_38778525.C_10384424<?> m_80659540(int i) {
        if (i < 0) {
            throw new IndexOutOfBoundsException();
        } else {
            return this.f_62248441
                .computeIfAbsent(i, integer -> new C_38778525.C_10384424<>(this, integer, () -> this.f_19573267.m_32019652(this).m_44626138(integer)));
        }
    }

    public <A, B> C_24124181<C_77493202<?, ?, A, B>, C_50967849.C_15783759> m_10200358(
        int i, C_50967849<A> c_50967849, C_50967849<B> c_509678492, C_50967849.C_28423354<A, B> c_28423354, boolean bl
    ) {
        return this.m_80659540(i).m_26114401().m_51044219(c_50967849, c_509678492, c_28423354, false).m_72899463(c_77493202 -> {
            C_00455740 c_00455740 = c_77493202.m_21889140().m_67221555();
            ArrayList<C_73660072<A, B>> arrayList = new ArrayList<>();
            C_07618270 c_07618270 = new C_07618270(this.f_30325840, c_00455740);
            C_38778525.C_10384424<?> c_10384424 = this.m_80659540(i);
            C_38778525.C_10384424<?> c_103844242 = c_07618270.m_80659540(i);
            if (bl) {
                C_73660072<A, B> c_73660072 = ixx -> arrayList.get(0).m_76483207(ixx);
                arrayList.add(this.f_19573267.m_03443722(c_73660072, c_50967849, c_509678492));
                C_90959896<A, B> c_90959896 = arrayList.get(0).m_76483207(i);
                return C_24124181.m_30981803(this.m_25106862((C_50967849<A>)c_10384424, (C_50967849<A>)c_103844242, c_50967849, c_509678492, c_90959896));
            } else {
                return this.m_48930002(c_10384424, c_103844242, c_50967849, c_509678492, c_28423354);
            }
        });
    }

    private <S, T, A, B> C_77493202<S, T, A, B> m_25106862(
        C_50967849<S> c_50967849, C_50967849<T> c_509678492, C_50967849<A> c_509678493, C_50967849<B> c_509678494, C_90959896<A, B> c_90959896
    ) {
        return new C_77493202<>(c_90959896.m_06670901(), c_50967849, c_509678492, c_509678493, c_509678494, (Optic<?, S, T, A, B>)c_90959896.m_81045818());
    }

    private <S, T, A, B> C_24124181<C_77493202<?, ?, A, B>, C_50967849.C_15783759> m_48930002(
        C_38778525.C_10384424<S> c_10384424,
        C_38778525.C_10384424<T> c_103844242,
        C_50967849<A> c_50967849,
        C_50967849<B> c_509678492,
        C_50967849.C_28423354<A, B> c_28423354
    ) {
        return c_10384424.m_26114401()
            .m_51044219(c_50967849, c_509678492, c_28423354, false)
            .m_56666845(
                c_77493202 -> this.m_25106862(
                    c_10384424,
                    c_103844242,
                    c_77493202.m_15019532(),
                    c_77493202.m_51780637(),
                    new C_90959896<>(c_77493202.m_68525226(), c_77493202.m_36577497())
                )
            );
    }

    public Optional<C_14068168<?, ?>> m_57585569(int i, C_43273078 c_43273078, C_09727929 c_09727929) {
        C_50967849<?> c_50967849 = this.m_80659540(i).m_26114401();
        C_14068168<?, ?> c_14068168 = Utils.m_35906685(c_50967849.m_05985055(c_43273078, c_09727929, false), C_14068168.m_19849292(c_50967849));
        C_38778525.C_10384424<?> c_10384424 = this.m_36278400(c_14068168.m_17381176().m_55360476(), null);
        C_07618270 c_07618270 = c_10384424.m_29931214();
        List<C_14068168<?, ?>> list = new ArrayList<>();
        boolean bl = false;

        for (int j = 0; j < this.f_77423158; j++) {
            C_38778525.C_10384424<?> c_103844242 = this.m_80659540(j);
            C_50967849<?> c_509678492 = c_103844242.m_26114401();
            boolean bl2 = true;
            C_14068168<?, ?> c_140681682 = Utils.m_35906685(c_509678492.m_05985055(c_43273078, c_09727929, false), C_14068168.m_19849292(c_509678492));
            if (!Objects.equals(c_140681682.m_17381176().m_03897081(), C_14737447.m_39427980())) {
                bl2 = false;
            }

            C_38778525.C_10384424<?> c_103844243 = this.m_36278400(c_140681682.m_17381176().m_55360476(), c_07618270);
            boolean bl3 = this.m_80560368(list, c_103844242, c_43273078, c_09727929, bl2, c_140681682, c_103844243);
            bl = bl || !bl3;
        }

        if (!bl) {
            return Optional.empty();
        }

        C_84002844 c_84002844 = new C_69416716("everywhere", list);
        C_14068168<?, ?> c_140681683 = this.m_36021480(c_84002844).apply(i);
        return Optional.of(C_14068168.m_93682829(m_30483289(this.m_80659540(i), c_10384424, c_140681683.m_17381176().m_03897081()), c_140681683.m_24310443()));
    }

    private <A, B> boolean m_80560368(
        List<C_14068168<?, ?>> list,
        C_38778525.C_10384424<A> c_10384424,
        C_43273078 c_43273078,
        C_09727929 c_09727929,
        boolean bl,
        C_14068168<?, ?> c_14068168,
        C_38778525.C_10384424<B> c_103844242
    ) {
        C_14068168<A, B> c_140681682 = C_14068168.m_93682829(c_103844242.m_77659917(), new BitSet()).m_99819015((C_14068168<A, B>)c_14068168);
        Optional<C_14068168<B, ?>> optional = c_43273078.m_34392379(c_140681682.m_17381176().m_55360476());
        if (optional.isPresent() && !Objects.equals(optional.get().m_17381176().m_03897081(), C_14737447.m_39427980())) {
            bl = false;
            c_14068168 = optional.get().m_99819015(c_140681682);
        }

        c_14068168 = C_14068168.m_93682829(c_14068168.m_17381176().m_89248177(c_09727929), c_14068168.m_24310443());
        list.add(c_14068168);
        return bl;
    }

    @Override
    public String toString() {
        return "Mu[" + this.f_30325840 + ", " + this.f_77423158 + ", " + this.f_19573267 + "]";
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_07618270)) {
            return false;
        }

        C_07618270 c_07618270 = (C_07618270)object;
        return Objects.equals(this.f_19573267, c_07618270.f_19573267);
    }

    @Override
    public int hashCode() {
        return this.f_82555845;
    }
}

