package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.util.Utils;
import net.minecraft.util.datafix.optics.Optics;
import org.apache.commons.lang3.tuple.Triple;

public abstract class C_50967849<A> implements C_79245188<Object, A> {
    private static final Map<Triple<C_50967849<?>, C_43273078, C_09727929>, Optional<? extends C_14068168<?, ?>>> f_27997339 = Maps.newConcurrentMap();
    @Nullable
    private C_00455740 f_03083611;

    public C_14068168<A, ?> m_20121883(C_43273078 c_43273078) {
        return Utils.m_74214186(c_43273078.m_34392379(this), () -> C_14068168.m_19849292(this));
    }

    public static <S, T, A, B> C_14068168<S, T> m_56118038(C_50967849<S> c_50967849, C_14068168<A, B> c_14068168, C_77493202<S, T, A, B> c_77493202) {
        return (C_14068168<S, T>)(Objects.equals(c_14068168.m_17381176().m_03897081(), C_14737447.m_39427980())
            ? C_14068168.m_19849292(c_50967849)
            : C_14068168.m_93682829(
                C_78771397.m_46506640(
                    c_77493202.m_56697986(),
                    c_77493202.m_21889140(),
                    C_14737447.m_11802624(
                        C_14737447.m_06555678(c_77493202.m_16874573(C_84040674.C_02564549.C_08227661.f_27992379).orElseThrow(IllegalArgumentException::new)),
                        c_14068168.m_17381176().m_03897081(),
                        C_17592268.m_37738905(c_77493202.m_15019532(), c_14068168.m_17381176().m_55360476())
                    )
                ),
                c_14068168.m_24310443()
            ));
    }

    public C_14068168<A, ?> m_12519100(C_43273078 c_43273078, boolean bl) {
        return C_14068168.m_19849292(this);
    }

    public Optional<C_14068168<A, ?>> m_05985055(C_43273078 c_43273078, C_09727929 c_09727929, boolean bl) {
        C_43273078 c_432730782 = C_43273078.m_66561194(
            C_43273078.m_67707076(c_43273078, C_43273078::m_96913416), C_43273078.m_64424064(C_43273078.m_28657576(c_43273078, c_09727929, bl), bl)
        );
        return this.m_69103296(c_432730782, c_09727929);
    }

    public C_00455740 m_67221555() {
        if (this.f_03083611 == null) {
            this.f_03083611 = this.m_13396519();
        }

        return this.f_03083611;
    }

    public abstract C_00455740 m_13396519();

    public Optional<C_57879492.C_86853855<?>> m_16225006(String string, int i) {
        return Optional.empty();
    }

    public Optional<C_50967849<?>> m_96797657(int i) {
        return Optional.empty();
    }

    public final <T> C_16692459<C_22499196<T>, Optional<A>> m_80657699(C_22499196<T> c_22499196) {
        return this.m_84768565(c_22499196.m_46858893(), c_22499196.m_42157289()).m_27341386(object -> new C_22499196<>(c_22499196.m_46858893(), (T)object));
    }

    public abstract <T> C_16692459<T, Optional<A>> m_84768565(C_30519644<T> c_30519644, T object);

    public abstract <T> T m_45288681(C_30519644<T> c_30519644, T object, A object2);

    public final <T> T m_68919540(C_30519644<T> c_30519644, A object) {
        return this.m_45288681(c_30519644, c_30519644.m_91957396(), object);
    }

    public final <T> C_22499196<T> m_54958678(C_30519644<T> c_30519644, A object) {
        return new C_22499196<>(c_30519644, this.m_68919540(c_30519644, object));
    }

    public <T> C_16692459<T, Optional<C_32811432<A>>> m_50411663(C_22499196<T> c_22499196) {
        return this.m_85950793(c_22499196.m_46858893(), c_22499196.m_42157289());
    }

    public <T> C_16692459<T, Optional<C_32811432<A>>> m_85950793(C_30519644<T> c_30519644, T object) {
        return this.m_84768565(c_30519644, object).m_12029887(optional -> optional.map(objectx -> new C_32811432<>(this, c_30519644, (A)objectx)));
    }

    public <T> Optional<T> m_86989404(C_30519644<T> c_30519644, C_50967849<?> c_50967849, C_43273078 c_43273078, C_09727929 c_09727929, T object) {
        C_16692459<T, Optional<A>> c_16692459 = this.m_84768565(c_30519644, object);
        return c_16692459.m_43755248()
            .flatMap(
                objectx -> this.m_69103296(c_43273078, c_09727929)
                    .map(c_14068168 -> this.m_12011021(c_30519644, c_50967849, c_16692459.m_91473050(), (A)objectx, c_14068168.m_17381176()))
            );
    }

    public <T, B> T m_12011021(C_30519644<T> c_30519644, C_50967849<?> c_50967849, T object, A object2, C_78771397<A, B> c_78771397) {
        if (!c_50967849.m_26727293(c_78771397.m_55360476(), true)) {
            throw new IllegalStateException("Rewritten type doesn't match.");
        } else {
            return c_78771397.m_55360476()
                .m_45288681(c_30519644, object, Optics.m_12628033(c_78771397.m_03897081().m_19435465().apply(c_30519644)).apply(object2));
        }
    }

    public Optional<C_14068168<A, ?>> m_69103296(C_43273078 c_43273078, C_09727929 c_09727929) {
        Triple<C_50967849<?>, C_43273078, C_09727929> triple = Triple.of(this, c_43273078, c_09727929);
        if (!f_27997339.containsKey(triple)) {
            Optional<? extends C_14068168<?, ?>> optional = c_43273078.m_34392379(this)
                .flatMap(
                    c_14068168 -> c_14068168.m_17381176()
                        .m_50467503(c_09727929)
                        .map(c_78771397 -> C_14068168.m_93682829((C_78771397<A, ?>)c_78771397, c_14068168.m_24310443()))
                );
            f_27997339.put(triple, optional);
        }

        return (Optional<C_14068168<A, ?>>)f_27997339.get(triple);
    }

    public Optional<C_50967849<?>> m_39393719(String string) {
        return Optional.empty();
    }

    public C_50967849<?> m_14105428(String string) {
        return this.m_39393719(string).orElseThrow(() -> new IllegalArgumentException("Field not found: " + string));
    }

    public C_82644596<?> m_75424284(String string) {
        return new C_54323813<>(string, this.m_14105428(string));
    }

    public Optional<A> m_96014641(C_30519644<?> c_30519644) {
        return Optional.empty();
    }

    public Optional<C_32811432<A>> m_02018918(C_30519644<?> c_30519644) {
        return this.m_96014641(c_30519644).map(object -> new C_32811432<>(this, c_30519644, (A)object));
    }

    public <FT, FR> C_24124181<C_77493202<A, ?, FT, FR>, C_50967849.C_15783759> m_86691783(
        C_50967849<FT> c_50967849, C_50967849<FR> c_509678492, C_50967849.C_28423354<FT, FR> c_28423354, boolean bl
    ) {
        return this.m_51044219(c_50967849, c_509678492, c_28423354, bl);
    }

    public <FT, FR> C_24124181<C_77493202<A, ?, FT, FR>, C_50967849.C_15783759> m_51044219(
        C_50967849<FT> c_50967849, C_50967849<FR> c_509678492, C_50967849.C_28423354<FT, FR> c_28423354, boolean bl
    ) {
        return c_28423354.m_21258706(this)
            .m_85412209(
                C_24124181::m_30981803,
                c_15783759 -> c_15783759 instanceof C_50967849.C_29922496
                    ? this.m_64813052(c_50967849, c_509678492, c_28423354, bl)
                    : C_24124181.m_35805582(c_15783759)
            );
    }

    public <FT, FR> C_24124181<C_77493202<A, ?, FT, FR>, C_50967849.C_15783759> m_64813052(
        C_50967849<FT> c_50967849, C_50967849<FR> c_509678492, C_50967849.C_28423354<FT, FR> c_28423354, boolean bl
    ) {
        return C_24124181.m_35805582(new C_50967849.C_15783759("No more children"));
    }

    public C_82644596<A> m_83153719() {
        return C_17592268.m_80820022(this);
    }

    public <B> Optional<A> m_98045820(C_32811432<B> c_32811432) {
        return this.m_35265330(c_32811432.m_42817709(), c_32811432.m_90848313());
    }

    public <B> Optional<A> m_35265330(C_50967849<B> c_50967849, B object) {
        return Objects.equals(this, c_50967849) ? Optional.of((A)object) : Optional.empty();
    }

    public <B> Optional<C_14068168<A, ?>> m_73092692(C_50967849<B> c_50967849, C_14068168<B, ?> c_14068168) {
        return this.m_26727293(c_50967849, true) ? Optional.of((C_14068168<A, ?>)c_14068168) : Optional.empty();
    }

    @Override
    public final boolean equals(Object object) {
        return this == object ? true : this.m_26727293(object, false);
    }

    public abstract boolean m_26727293(Object object, boolean bl);

    public static class C_15783759 extends C_50967849.C_35579392 {
        public C_15783759(String string) {
            super(string);
        }
    }

    public interface C_28423354<FT, FR> {
        <S> C_24124181<C_77493202<S, ?, FT, FR>, C_50967849.C_15783759> m_21258706(C_50967849<S> c_50967849);
    }

    public static final class C_29922496 extends C_50967849.C_15783759 {
        public C_29922496() {
            super("Continue");
        }
    }

    public abstract static class C_35579392 {
        private final String f_16176902;

        public C_35579392(String string) {
            this.f_16176902 = string;
        }

        @Override
        public String toString() {
            return this.f_16176902;
        }
    }
}

