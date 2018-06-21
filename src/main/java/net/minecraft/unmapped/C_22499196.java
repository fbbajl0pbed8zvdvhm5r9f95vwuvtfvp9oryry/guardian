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

public class C_22499196<T> {
    private final C_30519644<T> f_21605912;
    private final T f_28234457;

    public C_22499196(C_30519644<T> c_30519644) {
        this(c_30519644, c_30519644.m_91957396());
    }

    public C_22499196(C_30519644<T> c_30519644, @Nullable T object) {
        this.f_21605912 = c_30519644;
        this.f_28234457 = object == null ? c_30519644.m_91957396() : object;
    }

    public C_30519644<T> m_46858893() {
        return this.f_21605912;
    }

    public T m_42157289() {
        return this.f_28234457;
    }

    public C_22499196<T> m_09841679() {
        return new C_22499196<>(this.f_21605912);
    }

    public C_22499196<T> m_02485462(Function<? super T, ? extends T> function) {
        return new C_22499196<>(this.f_21605912, (T)function.apply(this.f_28234457));
    }

    public Optional<Number> m_12658505() {
        return this.f_21605912.m_98194468(this.f_28234457);
    }

    public Number m_88698080(Number number) {
        return this.m_12658505().orElse(number);
    }

    public Optional<String> m_14072185() {
        return this.f_21605912.m_61796767(this.f_28234457);
    }

    public <U> C_22499196<U> m_12350734(C_30519644<U> c_30519644) {
        if (!Objects.equals(this.f_21605912, c_30519644)) {
            throw new IllegalStateException("Dynamic type doesn't match");
        } else {
            return (C_22499196<U>)this;
        }
    }

    public <U> U m_97642069(C_30519644<U> c_30519644) {
        return this.m_12350734(c_30519644).m_42157289();
    }

    public C_22499196<T> m_59896967(C_22499196<?> c_22499196) {
        return this.m_02485462(object -> this.f_21605912.m_34905734((T)object, c_22499196.m_97642069(this.f_21605912)));
    }

    public C_22499196<T> m_63018850(C_22499196<?> c_22499196, C_22499196<?> c_224991962) {
        return this.m_02485462(object -> this.f_21605912.m_17616074((T)object, c_22499196.m_97642069(this.f_21605912), c_224991962.m_97642069(this.f_21605912)));
    }

    public Optional<Map<C_22499196<T>, C_22499196<T>>> m_18835418() {
        return this.f_21605912.m_39398547(this.f_28234457).map(map -> {
            Builder<C_22499196<T>, C_22499196<T>> builder = ImmutableMap.builder();

            for (Entry<T, T> entry : map.entrySet()) {
                builder.put(new C_22499196<>(this.f_21605912, entry.getKey()), new C_22499196<>(this.f_21605912, entry.getValue()));
            }

            return builder.build();
        });
    }

    public C_22499196<T> m_13847146(Map<? extends C_22499196<?>, ? extends C_22499196<?>> map) {
        Builder<T, T> builder = ImmutableMap.builder();

        for (Entry<? extends C_22499196<?>, ? extends C_22499196<?>> entry : map.entrySet()) {
            builder.put(entry.getKey().m_97642069(this.f_21605912), entry.getValue().m_97642069(this.f_21605912));
        }

        return new C_22499196<>(this.f_21605912, this.f_21605912.m_82865882(builder.build()));
    }

    public Optional<Stream<C_22499196<T>>> m_65668453() {
        return this.f_21605912.m_19236117(this.f_28234457).map(stream -> stream.map(object -> new C_22499196<>(this.f_21605912, (T)object)));
    }

    public C_22499196<T> m_24652055(Stream<? extends C_22499196<?>> stream) {
        return new C_22499196<>(this.f_21605912, this.f_21605912.m_64706740(stream.map(c_22499196 -> c_22499196.m_97642069(this.f_21605912))));
    }

    public Optional<ByteBuffer> m_02796294() {
        return this.f_21605912.m_51825670(this.f_28234457);
    }

    public C_22499196<?> m_71979577(IntStream intStream) {
        return new C_22499196<>(this.f_21605912, this.f_21605912.m_83785225(intStream));
    }

    public Optional<LongStream> m_14192073() {
        return this.f_21605912.m_89545485(this.f_28234457);
    }

    public C_22499196<?> m_43115848(LongStream longStream) {
        return new C_22499196<>(this.f_21605912, this.f_21605912.m_64227725(longStream));
    }

    public C_22499196<T> m_02104771(String string) {
        return this.m_02485462(object -> this.f_21605912.m_11623119((T)object, string));
    }

    public C_22499196<T> m_01189493(String string) {
        return this.m_58132698(string).orElseGet(this::m_09841679);
    }

    public Optional<C_22499196<T>> m_58132698(String string) {
        return this.f_21605912.m_23447957(this.f_28234457, string).map(object -> new C_22499196<>(this.f_21605912, (T)object));
    }

    public C_22499196<T> m_19569765(String string, C_22499196<?> c_22499196) {
        return this.m_02485462(object -> this.f_21605912.m_25611443((T)object, string, c_22499196.m_97642069(this.f_21605912)));
    }

    public C_22499196<T> m_11142215(String string, Function<C_22499196<?>, C_22499196<?>> function) {
        return this.m_02485462(
            object -> this.f_21605912
                .m_72499880((T)object, string, objectx -> function.apply(new C_22499196<>(this.f_21605912, (T)objectx)).m_97642069(this.f_21605912))
        );
    }

    public C_22499196<T> m_39078229(byte b) {
        return new C_22499196<>(this.f_21605912, this.f_21605912.m_52134451(b));
    }

    public C_22499196<T> m_03445762(short s) {
        return new C_22499196<>(this.f_21605912, this.f_21605912.m_55357514(s));
    }

    public C_22499196<T> m_74323788(int i) {
        return new C_22499196<>(this.f_21605912, this.f_21605912.m_38870953(i));
    }

    public C_22499196<T> m_77152608(long l) {
        return new C_22499196<>(this.f_21605912, this.f_21605912.m_60875119(l));
    }

    public C_22499196<T> m_10304392(float f) {
        return new C_22499196<>(this.f_21605912, this.f_21605912.m_05134359(f));
    }

    public C_22499196<T> m_41356851(boolean bl) {
        return new C_22499196<>(this.f_21605912, this.f_21605912.m_36707132(bl));
    }

    public C_22499196<T> m_87124683(String string) {
        return new C_22499196<>(this.f_21605912, this.f_21605912.m_67888972(string));
    }

    public int m_62446335(String string) {
        return this.m_59772870(string, 0).intValue();
    }

    public byte m_47825650(String string) {
        return this.m_59772870(string, 0).byteValue();
    }

    public short m_39280561(String string) {
        return this.m_59772870(string, 0).shortValue();
    }

    public boolean m_01521526(String string) {
        return this.m_59772870(string, 0).intValue() != 0;
    }

    public String m_54032749(String string) {
        return this.m_16042102(string).flatMap(this.f_21605912::m_61796767).orElse("");
    }

    public int m_99166680(String string, int i) {
        return this.m_59772870(string, i).intValue();
    }

    public Number m_59772870(String string, Number number) {
        return this.m_58738755(string).orElse(number);
    }

    public Optional<Number> m_58738755(String string) {
        return this.m_16042102(string).flatMap(this.f_21605912::m_98194468);
    }

    public Optional<T> m_16042102(String string) {
        return this.m_67697096(this.f_21605912.m_67888972(string));
    }

    public Optional<T> m_67697096(T object) {
        return this.f_21605912.m_39398547(this.f_28234457).flatMap(map -> Optional.ofNullable(map.get(object)));
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            C_22499196<?> c_22499196 = (C_22499196<?>)object;
            return Objects.equals(this.f_21605912, c_22499196.f_21605912) && Objects.equals(this.f_28234457, c_22499196.f_28234457);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.f_21605912, this.f_28234457);
    }

    @Override
    public String toString() {
        return String.format("%s[%s]", this.f_21605912, this.f_28234457);
    }
}

