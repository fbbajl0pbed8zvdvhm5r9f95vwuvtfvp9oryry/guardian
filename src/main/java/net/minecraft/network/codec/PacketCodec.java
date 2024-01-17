package net.minecraft.network.codec;

import com.mojang.datafixers.util.Function3;
import io.netty.buffer.ByteBuf;
import java.util.function.BiFunction;
import java.util.function.Function;

public interface PacketCodec<B, V> extends PacketDecoder<B, V>, PacketEncoder<B, V> {
    static <B, V> PacketCodec<B, V> of(final PacketEncoder<B, V> encoder, final PacketDecoder<B, V> decoder) {
        return new PacketCodec<B, V>() {
            @Override
            public V decode(B buf) {
                return decoder.decode(buf);
            }

            @Override
            public void encode(B buf, V value) {
                encoder.encode(buf, value);
            }
        };
    }

    static <B, V> PacketCodec<B, V> of(final ValueFirstEncoder<B, V> encoder, final PacketDecoder<B, V> decoder) {
        return new PacketCodec<B, V>() {
            @Override
            public V decode(B buf) {
                return decoder.decode(buf);
            }

            @Override
            public void encode(B buf, V value) {
                encoder.encode(value, buf);
            }
        };
    }

    static <B, V> PacketCodec<B, V> unit(final V value) {
        return new PacketCodec<B, V>() {
            @Override
            public V decode(B buf) {
                return value;
            }

            @Override
            public void encode(B buf, V valuex) {
                if (!value.equals(value)) {
                    throw new IllegalStateException("Can't encode '" + value + "', expected '" + value + "'");
                }
            }
        };
    }

    default <O> PacketCodec<B, O> mapResult(PacketCodec.ResultFunction<B, V, O> function) {
        return function.apply(this);
    }

    default <O> PacketCodec<B, O> xmap(final Function<? super V, ? extends O> to, final Function<? super O, ? extends V> from) {
        return new PacketCodec<B, O>() {
            @Override
            public O decode(B buf) {
                return (O)to.apply(PacketCodec.this.decode(buf));
            }

            @Override
            public void encode(B buf, O value) {
                PacketCodec.this.encode(buf, (V)from.apply(value));
            }
        };
    }

    default <O extends ByteBuf> PacketCodec<O, V> mapBuf(final Function<O, ? extends B> function) {
        return new PacketCodec<O, V>() {
            public V decode(O byteBuf) {
                B object = (B)function.apply(byteBuf);
                return PacketCodec.this.decode(object);
            }

            public void encode(O byteBuf, V object) {
                B object2 = (B)function.apply(byteBuf);
                PacketCodec.this.encode(object2, object);
            }
        };
    }

    default <U> PacketCodec<B, U> dispatch(
        final Function<? super U, ? extends V> type, final Function<? super V, ? extends PacketCodec<? super B, ? extends U>> codec
    ) {
        return new PacketCodec<B, U>() {
            @Override
            public U decode(B buf) {
                V object = PacketCodec.this.decode(buf);
                PacketCodec<? super B, ? extends U> packetCodec = (PacketCodec<? super B, ? extends U>)codec.apply(object);
                return (U)packetCodec.decode(buf);
            }

            @Override
            public void encode(B buf, U value) {
                V object = (V)type.apply(value);
                PacketCodec<B, U> packetCodec = (PacketCodec<B, U>)codec.apply(object);
                PacketCodec.this.encode(buf, object);
                packetCodec.encode(buf, value);
            }
        };
    }

    static <B, C, T1> PacketCodec<B, C> tuple(final PacketCodec<? super B, T1> codec, final Function<C, T1> from, final Function<T1, C> to) {
        return new PacketCodec<B, C>() {
            @Override
            public C decode(B buf) {
                T1 object = codec.decode(buf);
                return to.apply(object);
            }

            @Override
            public void encode(B buf, C value) {
                codec.encode(buf, from.apply(value));
            }
        };
    }

    static <B, C, T1, T2> PacketCodec<B, C> tuple(
        final PacketCodec<? super B, T1> codec1,
        final Function<C, T1> from1,
        final PacketCodec<? super B, T2> codec2,
        final Function<C, T2> from2,
        final BiFunction<T1, T2, C> to
    ) {
        return new PacketCodec<B, C>() {
            @Override
            public C decode(B buf) {
                T1 object = codec1.decode(buf);
                T2 object2 = codec2.decode(buf);
                return to.apply(object, object2);
            }

            @Override
            public void encode(B buf, C value) {
                codec1.encode(buf, from1.apply(value));
                codec2.encode(buf, from2.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3> PacketCodec<B, C> tuple(
        final PacketCodec<? super B, T1> codec1,
        final Function<C, T1> from1,
        final PacketCodec<? super B, T2> codec2,
        final Function<C, T2> from2,
        final PacketCodec<? super B, T3> codec3,
        final Function<C, T3> from3,
        final Function3<T1, T2, T3, C> to
    ) {
        return new PacketCodec<B, C>() {
            @Override
            public C decode(B buf) {
                T1 object = codec1.decode(buf);
                T2 object2 = codec2.decode(buf);
                T3 object3 = codec3.decode(buf);
                return to.apply(object, object2, object3);
            }

            @Override
            public void encode(B buf, C value) {
                codec1.encode(buf, from1.apply(value));
                codec2.encode(buf, from2.apply(value));
                codec3.encode(buf, from3.apply(value));
            }
        };
    }

    default <S extends B> PacketCodec<S, V> cast() {
        return this;
    }

    @FunctionalInterface
    interface ResultFunction<B, S, T> {
        PacketCodec<B, T> apply(PacketCodec<B, S> codec);
    }
}

