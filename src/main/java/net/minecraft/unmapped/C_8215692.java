package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import javax.annotation.Nullable;

public class C_8215692<T> {
    private final C_8785082<T> f_4983030;
    private final T f_8739715;

    public C_8215692(C_8785082<T> c_8785082) {
        this(c_8785082, c_8785082.m_9182428());
    }

    public C_8215692(C_8785082<T> c_8785082, @Nullable T object) {
        this.f_4983030 = c_8785082;
        this.f_8739715 = object == null ? c_8785082.m_9182428() : object;
    }

    public C_8785082<T> m_6161240() {
        return this.f_4983030;
    }

    public T m_5873097() {
        return this.f_8739715;
    }

    public C_8215692<T> m_2619603() {
        return new C_8215692<>(this.f_4983030);
    }

    public C_8215692<T> m_3449506(Function<? super T, ? extends T> function) {
        return new C_8215692<>(this.f_4983030, (T)function.apply(this.f_8739715));
    }

    public Optional<Number> m_3169012() {
        return this.f_4983030.m_9120380(this.f_8739715);
    }

    public Number m_2261361(Number number) {
        return this.m_3169012().orElse(number);
    }

    public Optional<String> m_4405949() {
        return this.f_4983030.m_2081494(this.f_8739715);
    }

    public <U> C_8215692<U> m_9959113(C_8785082<U> c_8785082) {
        if (!Objects.equals(this.f_4983030, c_8785082)) {
            throw new IllegalStateException("Dynamic type doesn't match");
        } else {
            return (C_8215692<U>)this;
        }
    }

    public <U> U m_1835348(C_8785082<U> c_8785082) {
        return this.m_9959113(c_8785082).m_5873097();
    }

    public C_8215692<T> m_8166869(C_8215692<?> c_8215692) {
        return this.m_3449506(object -> this.f_4983030.m_9153651((T)object, c_8215692.m_1835348(this.f_4983030)));
    }

    public C_8215692<T> m_5158786(C_8215692<?> c_8215692, C_8215692<?> c_82156922) {
        return this.m_3449506(object -> this.f_4983030.m_1134959((T)object, c_8215692.m_1835348(this.f_4983030), c_82156922.m_1835348(this.f_4983030)));
    }

    public Optional<Map<C_8215692<T>, C_8215692<T>>> m_6593643() {
        return this.f_4983030.m_6858287(this.f_8739715).map(map -> {
            Builder<C_8215692<T>, C_8215692<T>> builder = ImmutableMap.builder();

            for (Entry<T, T> entry : map.entrySet()) {
                builder.put(new C_8215692<>(this.f_4983030, entry.getKey()), new C_8215692<>(this.f_4983030, entry.getValue()));
            }

            return builder.build();
        });
    }

    public C_8215692<T> m_3926393(Map<? extends C_8215692<?>, ? extends C_8215692<?>> map) {
        Builder<T, T> builder = ImmutableMap.builder();

        for (Entry<? extends C_8215692<?>, ? extends C_8215692<?>> entry : map.entrySet()) {
            builder.put(entry.getKey().m_1835348(this.f_4983030), entry.getValue().m_1835348(this.f_4983030));
        }

        return new C_8215692<>(this.f_4983030, this.f_4983030.m_5749116(builder.build()));
    }

    public Optional<Stream<C_8215692<T>>> m_3199031() {
        return this.f_4983030.m_9106712(this.f_8739715).map(stream -> stream.map(object -> new C_8215692<>(this.f_4983030, (T)object)));
    }

    public C_8215692<T> m_9862181(Stream<? extends C_8215692<?>> stream) {
        return new C_8215692<>(this.f_4983030, this.f_4983030.m_4799619(stream.map(c_8215692 -> c_8215692.m_1835348(this.f_4983030))));
    }

    public Optional<ByteBuffer> m_5543358() {
        return this.f_4983030.m_5498350(this.f_8739715);
    }

    public C_8215692<?> m_6517917(IntStream intStream) {
        return new C_8215692<>(this.f_4983030, this.f_4983030.m_0734694(intStream));
    }

    public Optional<LongStream> m_0238463() {
        return this.f_4983030.m_3429504(this.f_8739715);
    }

    public C_8215692<?> m_7180596(LongStream longStream) {
        return new C_8215692<>(this.f_4983030, this.f_4983030.m_4448562(longStream));
    }

    public C_8215692<T> m_4282120(String string) {
        return this.m_3449506(object -> this.f_4983030.m_5850938((T)object, string));
    }

    public C_8215692<T> m_9719591(String string) {
        return this.m_4434135(string).orElseGet(this::m_2619603);
    }

    public Optional<C_8215692<T>> m_4434135(String string) {
        return this.f_4983030.m_6628306(this.f_8739715, string).map(object -> new C_8215692<>(this.f_4983030, (T)object));
    }

    public C_8215692<T> m_8354728(String string, C_8215692<?> c_8215692) {
        return this.m_3449506(object -> this.f_4983030.m_2339814((T)object, string, c_8215692.m_1835348(this.f_4983030)));
    }

    public C_8215692<T> m_3332863(String string, Function<C_8215692<?>, C_8215692<?>> function) {
        return this.m_3449506(
            object -> this.f_4983030
                .m_8383898((T)object, string, objectx -> function.apply(new C_8215692<>(this.f_4983030, (T)objectx)).m_1835348(this.f_4983030))
        );
    }

    public C_8215692<T> m_5470005(byte b) {
        return new C_8215692<>(this.f_4983030, this.f_4983030.m_6792765(b));
    }

    public C_8215692<T> m_5370300(short s) {
        return new C_8215692<>(this.f_4983030, this.f_4983030.m_9845701(s));
    }

    public C_8215692<T> m_2000097(int i) {
        return new C_8215692<>(this.f_4983030, this.f_4983030.m_7281767(i));
    }

    public C_8215692<T> m_4007054(long l) {
        return new C_8215692<>(this.f_4983030, this.f_4983030.m_7867403(l));
    }

    public C_8215692<T> m_5076417(float f) {
        return new C_8215692<>(this.f_4983030, this.f_4983030.m_4932294(f));
    }

    public C_8215692<T> m_9505200(boolean bl) {
        return new C_8215692<>(this.f_4983030, this.f_4983030.m_2334340(bl));
    }

    public C_8215692<T> m_7591689(String string) {
        return new C_8215692<>(this.f_4983030, this.f_4983030.m_2177288(string));
    }

    public int m_5130177(String string) {
        return this.m_5614350(string, 0).intValue();
    }

    public byte m_2926390(String string) {
        return this.m_5614350(string, 0).byteValue();
    }

    public short m_3866912(String string) {
        return this.m_5614350(string, 0).shortValue();
    }

    public boolean m_1542783(String string) {
        return this.m_5614350(string, 0).intValue() != 0;
    }

    public String m_6577351(String string) {
        return this.m_4329208(string).flatMap(this.f_4983030::m_2081494).orElse("");
    }

    public int m_7804424(String string, int i) {
        return this.m_5614350(string, i).intValue();
    }

    public Number m_5614350(String string, Number number) {
        return this.m_7023367(string).orElse(number);
    }

    public Optional<Number> m_7023367(String string) {
        return this.m_4329208(string).flatMap(this.f_4983030::m_9120380);
    }

    public Optional<T> m_4329208(String string) {
        return this.m_7304454(this.f_4983030.m_2177288(string));
    }

    public Optional<T> m_7304454(T object) {
        return this.f_4983030.m_6858287(this.f_8739715).flatMap(map -> Optional.ofNullable(map.get(object)));
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            C_8215692<?> c_8215692 = (C_8215692<?>)object;
            return Objects.equals(this.f_4983030, c_8215692.f_4983030) && Objects.equals(this.f_8739715, c_8215692.f_8739715);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_4983030, this.f_8739715);
    }

    @Override
    public String toString() {
        return String.format("%s[%s]", this.f_4983030, this.f_8739715);
    }
}

