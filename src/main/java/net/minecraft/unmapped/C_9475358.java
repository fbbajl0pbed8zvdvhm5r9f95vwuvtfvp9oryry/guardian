package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.util.Utils;
import net.minecraft.util.datafix.optics.Optics;
import org.apache.commons.lang3.tuple.Triple;

public abstract class C_9475358<A> implements C_5938125<Object, A> {
    private static final Map<Triple<C_9475358<?>, C_6383824, C_1141128>, Optional<? extends C_6024409<?, ?>>> f_1552350 = Maps.newConcurrentMap();
    @Nullable
    private C_4932706 f_0455095;

    public C_6024409<A, ?> m_7075892(C_6383824 c_6383824) {
        return Utils.m_8479842(c_6383824.m_7927086(this), () -> C_6024409.m_9107684(this));
    }

    public static <S, T, A, B> C_6024409<S, T> m_7047252(C_9475358<S> c_9475358, C_6024409<A, B> c_6024409, C_5119210<S, T, A, B> c_5119210) {
        return (C_6024409<S, T>)(Objects.equals(c_6024409.m_3758623().m_7649838(), C_9972680.m_9652410())
            ? C_6024409.m_9107684(c_9475358)
            : C_6024409.m_3473324(
                C_2344460.m_9013576(
                    c_5119210.m_7823528(),
                    c_5119210.m_4240683(),
                    C_9972680.m_6810802(
                        C_9972680.m_8806627(c_5119210.m_3990808(C_7644056.C_5188625.C_3130873.f_5386887).orElseThrow(IllegalArgumentException::new)),
                        c_6024409.m_3758623().m_7649838(),
                        C_3580359.m_5968275(c_5119210.m_2183758(), c_6024409.m_3758623().m_5158306())
                    )
                ),
                c_6024409.m_9722118()
            ));
    }

    public C_6024409<A, ?> m_7956469(C_6383824 c_6383824, boolean bl) {
        return C_6024409.m_9107684(this);
    }

    public Optional<C_6024409<A, ?>> m_6795985(C_6383824 c_6383824, C_1141128 c_1141128, boolean bl) {
        C_6383824 c_63838242 = C_6383824.m_1918997(
            C_6383824.m_6865470(c_6383824, C_6383824::m_3935686), C_6383824.m_7449658(C_6383824.m_9922839(c_6383824, c_1141128, bl), bl)
        );
        return this.m_9657302(c_63838242, c_1141128);
    }

    public C_4932706 m_0749758() {
        if (this.f_0455095 == null) {
            this.f_0455095 = this.m_3750427();
        }

        return this.f_0455095;
    }

    public abstract C_4932706 m_3750427();

    public Optional<C_9100291.C_1267420<?>> m_6137936(String string, int i) {
        return Optional.empty();
    }

    public Optional<C_9475358<?>> m_9558799(int i) {
        return Optional.empty();
    }

    public final <T> C_3327223<C_8215692<T>, Optional<A>> m_5711097(C_8215692<T> c_8215692) {
        return this.m_8207017(c_8215692.m_6161240(), c_8215692.m_5873097()).m_6189214(object -> new C_8215692<>(c_8215692.m_6161240(), (T)object));
    }

    public abstract <T> C_3327223<T, Optional<A>> m_8207017(C_8785082<T> c_8785082, T object);

    public abstract <T> T m_7349089(C_8785082<T> c_8785082, T object, A object2);

    public final <T> T m_9307288(C_8785082<T> c_8785082, A object) {
        return this.m_7349089(c_8785082, c_8785082.m_9182428(), object);
    }

    public final <T> C_8215692<T> m_0215002(C_8785082<T> c_8785082, A object) {
        return new C_8215692<>(c_8785082, this.m_9307288(c_8785082, object));
    }

    public <T> C_3327223<T, Optional<C_2062529<A>>> m_6462567(C_8215692<T> c_8215692) {
        return this.m_9921340(c_8215692.m_6161240(), c_8215692.m_5873097());
    }

    public <T> C_3327223<T, Optional<C_2062529<A>>> m_9921340(C_8785082<T> c_8785082, T object) {
        return this.m_8207017(c_8785082, object).m_2027688(optional -> optional.map(objectx -> new C_2062529<>(this, c_8785082, (A)objectx)));
    }

    public <T> Optional<T> m_5496294(C_8785082<T> c_8785082, C_9475358<?> c_9475358, C_6383824 c_6383824, C_1141128 c_1141128, T object) {
        C_3327223<T, Optional<A>> c_3327223 = this.m_8207017(c_8785082, object);
        return c_3327223.m_2074969()
            .flatMap(
                objectx -> this.m_9657302(c_6383824, c_1141128)
                    .map(c_6024409 -> this.m_9750593(c_8785082, c_9475358, c_3327223.m_1278000(), (A)objectx, c_6024409.m_3758623()))
            );
    }

    public <T, B> T m_9750593(C_8785082<T> c_8785082, C_9475358<?> c_9475358, T object, A object2, C_2344460<A, B> c_2344460) {
        if (!c_9475358.m_4705506(c_2344460.m_5158306(), true)) {
            throw new IllegalStateException("Rewritten type doesn't match.");
        } else {
            return c_2344460.m_5158306().m_7349089(c_8785082, object, Optics.m_1666121(c_2344460.m_7649838().m_6517925().apply(c_8785082)).apply(object2));
        }
    }

    public Optional<C_6024409<A, ?>> m_9657302(C_6383824 c_6383824, C_1141128 c_1141128) {
        Triple<C_9475358<?>, C_6383824, C_1141128> triple = Triple.of(this, c_6383824, c_1141128);
        if (!f_1552350.containsKey(triple)) {
            Optional<? extends C_6024409<?, ?>> optional = c_6383824.m_7927086(this)
                .flatMap(
                    c_6024409 -> c_6024409.m_3758623()
                        .m_3751645(c_1141128)
                        .map(c_2344460 -> C_6024409.m_3473324((C_2344460<A, ?>)c_2344460, c_6024409.m_9722118()))
                );
            f_1552350.put(triple, optional);
        }

        return (Optional<C_6024409<A, ?>>)f_1552350.get(triple);
    }

    public Optional<C_9475358<?>> m_5412115(String string) {
        return Optional.empty();
    }

    public C_9475358<?> m_7960740(String string) {
        return this.m_5412115(string).orElseThrow(() -> new IllegalArgumentException("Field not found: " + string));
    }

    public C_4742812<?> m_7558365(String string) {
        return new C_0752236<>(string, this.m_7960740(string));
    }

    public Optional<A> m_3233261(C_8785082<?> c_8785082) {
        return Optional.empty();
    }

    public Optional<C_2062529<A>> m_2938451(C_8785082<?> c_8785082) {
        return this.m_3233261(c_8785082).map(object -> new C_2062529<>(this, c_8785082, (A)object));
    }

    public <FT, FR> C_6158535<C_5119210<A, ?, FT, FR>, C_9475358.C_6975227> m_7213744(
        C_9475358<FT> c_9475358, C_9475358<FR> c_94753582, C_9475358.C_4257505<FT, FR> c_4257505, boolean bl
    ) {
        return this.m_2851062(c_9475358, c_94753582, c_4257505, bl);
    }

    public <FT, FR> C_6158535<C_5119210<A, ?, FT, FR>, C_9475358.C_6975227> m_2851062(
        C_9475358<FT> c_9475358, C_9475358<FR> c_94753582, C_9475358.C_4257505<FT, FR> c_4257505, boolean bl
    ) {
        return c_4257505.m_1734890(this)
            .m_5023407(
                C_6158535::m_2008699,
                c_6975227 -> c_6975227 instanceof C_9475358.C_2063123 ? this.m_3731442(c_9475358, c_94753582, c_4257505, bl) : C_6158535.m_8444405(c_6975227)
            );
    }

    public <FT, FR> C_6158535<C_5119210<A, ?, FT, FR>, C_9475358.C_6975227> m_3731442(
        C_9475358<FT> c_9475358, C_9475358<FR> c_94753582, C_9475358.C_4257505<FT, FR> c_4257505, boolean bl
    ) {
        return C_6158535.m_8444405(new C_9475358.C_6975227("No more children"));
    }

    public C_4742812<A> m_5629522() {
        return C_3580359.m_5371591(this);
    }

    public <B> Optional<A> m_5168118(C_2062529<B> c_2062529) {
        return this.m_2340771(c_2062529.m_0644306(), c_2062529.m_1371192());
    }

    public <B> Optional<A> m_2340771(C_9475358<B> c_9475358, B object) {
        return Objects.equals(this, c_9475358) ? Optional.of((A)object) : Optional.empty();
    }

    public <B> Optional<C_6024409<A, ?>> m_0063014(C_9475358<B> c_9475358, C_6024409<B, ?> c_6024409) {
        return this.m_4705506(c_9475358, true) ? Optional.of((C_6024409<A, ?>)c_6024409) : Optional.empty();
    }

    @Override
    public final boolean equals(Object object) {
        return this == object ? true : this.m_4705506(object, false);
    }

    public abstract boolean m_4705506(Object object, boolean bl);

    public static final class C_2063123 extends C_9475358.C_6975227 {
        public C_2063123() {
            super("Continue");
        }
    }

    public interface C_4257505<FT, FR> {
        <S> C_6158535<C_5119210<S, ?, FT, FR>, C_9475358.C_6975227> m_1734890(C_9475358<S> c_9475358);
    }

    public abstract static class C_6276771 {
        private final String f_3556715;

        public C_6276771(String string) {
            this.f_3556715 = string;
        }

        @Override
        public String toString() {
            return this.f_3556715;
        }
    }

    public static class C_6975227 extends C_9475358.C_6276771 {
        public C_6975227(String string) {
            super(string);
        }
    }
}

