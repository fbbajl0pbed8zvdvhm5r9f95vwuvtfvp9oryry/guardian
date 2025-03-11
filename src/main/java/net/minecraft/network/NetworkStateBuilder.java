package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.class_10945;
import net.minecraft.class_10946;
import net.minecraft.class_10947;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.handler.PacketBundleHandler;
import net.minecraft.network.handler.SideValidatingDispatchingCodecBuilder;
import net.minecraft.network.listener.ClientPacketListener;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.listener.ServerPacketListener;
import net.minecraft.network.packet.BundlePacket;
import net.minecraft.network.packet.BundleSplitterPacket;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.Unit;

public class NetworkStateBuilder<T extends PacketListener, B extends ByteBuf, C> {
    final NetworkPhase type;
    final NetworkSide side;
    private final List<NetworkStateBuilder.PacketType<T, ?, B, C>> packetTypes = new ArrayList<>();
    @Nullable
    private PacketBundleHandler bundleHandler;

    public NetworkStateBuilder(NetworkPhase type, NetworkSide side) {
        this.type = type;
        this.side = side;
    }

    public <P extends Packet<? super T>> NetworkStateBuilder<T, B, C> add(net.minecraft.network.packet.PacketType<P> id, PacketCodec<? super B, P> codec) {
        this.packetTypes.add(new NetworkStateBuilder.PacketType<>(id, codec, null));
        return this;
    }

    public <P extends Packet<? super T>> NetworkStateBuilder<T, B, C> method_68870(
        net.minecraft.network.packet.PacketType<P> packetType, PacketCodec<? super B, P> packetCodec, class_10945<B, P, C> lvt3
    ) {
        this.packetTypes.add(new NetworkStateBuilder.PacketType<>(packetType, packetCodec, lvt3));
        return this;
    }

    public <P extends BundlePacket<? super T>, D extends BundleSplitterPacket<? super T>> NetworkStateBuilder<T, B, C> addBundle(
        net.minecraft.network.packet.PacketType<P> id, Function<Iterable<Packet<? super T>>, P> bundler, D splitter
    ) {
        PacketCodec<ByteBuf, D> packetCodec = PacketCodec.unit(splitter);
        net.minecraft.network.packet.PacketType<D> packetType = (net.minecraft.network.packet.PacketType<D>)splitter.getPacketType();
        this.packetTypes.add(new NetworkStateBuilder.PacketType<>(packetType, packetCodec, null));
        this.bundleHandler = PacketBundleHandler.create(id, bundler, splitter);
        return this;
    }

    PacketCodec<ByteBuf, Packet<? super T>> createCodec(
        Function<ByteBuf, B> bufUpgrader, List<NetworkStateBuilder.PacketType<T, ?, B, C>> packetTypes, C object
    ) {
        SideValidatingDispatchingCodecBuilder<ByteBuf, T> sideValidatingDispatchingCodecBuilder = new SideValidatingDispatchingCodecBuilder<>(this.side);

        for (NetworkStateBuilder.PacketType<T, ?, B, C> packetType : packetTypes) {
            packetType.add(sideValidatingDispatchingCodecBuilder, bufUpgrader, object);
        }

        return sideValidatingDispatchingCodecBuilder.build();
    }

    private static NetworkState.Factory method_68869(
        final NetworkPhase networkPhase, final NetworkSide networkSide, final List<? extends NetworkStateBuilder.PacketType<?, ?, ?, ?>> list
    ) {
        return new NetworkState.Factory() {
            @Override
            public NetworkPhase phase() {
                return networkPhase;
            }

            @Override
            public NetworkSide side() {
                return networkSide;
            }

            @Override
            public void forEachPacketType(NetworkState.Factory.PacketTypeConsumer callback) {
                for (int i = 0; i < list.size(); i++) {
                    NetworkStateBuilder.PacketType<?, ?, ?, ?> packetType = (NetworkStateBuilder.PacketType<?, ?, ?, ?>)list.get(i);
                    callback.accept(packetType.id, i);
                }
            }
        };
    }

    public class_10946<T, B> method_68868(final C object) {
        final List<NetworkStateBuilder.PacketType<T, ?, B, C>> list = List.copyOf(this.packetTypes);
        final PacketBundleHandler packetBundleHandler = this.bundleHandler;
        final NetworkState.Factory factory = method_68869(this.type, this.side, list);
        return new class_10946<T, B>() {
            @Override
            public NetworkState<T> method_68874(Function<ByteBuf, B> function) {
                return new NetworkStateBuilder.NetworkStateImpl<>(
                    NetworkStateBuilder.this.type,
                    NetworkStateBuilder.this.side,
                    NetworkStateBuilder.this.createCodec(function, list, object),
                    packetBundleHandler
                );
            }

            @Override
            public NetworkState.Factory method_68854() {
                return factory;
            }
        };
    }

    public class_10947<T, B, C> buildFactory() {
        final List<NetworkStateBuilder.PacketType<T, ?, B, C>> list = List.copyOf(this.packetTypes);
        final PacketBundleHandler packetBundleHandler = this.bundleHandler;
        final NetworkState.Factory factory = method_68869(this.type, this.side, list);
        return new class_10947<T, B, C>() {
            @Override
            public NetworkState<T> method_68875(Function<ByteBuf, B> function, C object) {
                return new NetworkStateBuilder.NetworkStateImpl<>(
                    NetworkStateBuilder.this.type,
                    NetworkStateBuilder.this.side,
                    NetworkStateBuilder.this.createCodec(function, list, object),
                    packetBundleHandler
                );
            }

            @Override
            public NetworkState.Factory method_68854() {
                return factory;
            }
        };
    }

    private static <L extends PacketListener, B extends ByteBuf> class_10946<L, B> build(
        NetworkPhase type, NetworkSide side, Consumer<NetworkStateBuilder<L, B, Unit>> registrar
    ) {
        NetworkStateBuilder<L, B, Unit> networkStateBuilder = new NetworkStateBuilder<>(type, side);
        registrar.accept(networkStateBuilder);
        return networkStateBuilder.method_68868(Unit.INSTANCE);
    }

    public static <T extends ServerPacketListener, B extends ByteBuf> class_10946<T, B> c2s(
        NetworkPhase type, Consumer<NetworkStateBuilder<T, B, Unit>> registrar
    ) {
        return build(type, NetworkSide.SERVERBOUND, registrar);
    }

    public static <T extends ClientPacketListener, B extends ByteBuf> class_10946<T, B> s2c(
        NetworkPhase type, Consumer<NetworkStateBuilder<T, B, Unit>> registrar
    ) {
        return build(type, NetworkSide.CLIENTBOUND, registrar);
    }

    private static <L extends PacketListener, B extends ByteBuf, C> class_10947<L, B, C> method_68871(
        NetworkPhase networkPhase, NetworkSide networkSide, Consumer<NetworkStateBuilder<L, B, C>> consumer
    ) {
        NetworkStateBuilder<L, B, C> networkStateBuilder = new NetworkStateBuilder<>(networkPhase, networkSide);
        consumer.accept(networkStateBuilder);
        return networkStateBuilder.buildFactory();
    }

    public static <T extends ServerPacketListener, B extends ByteBuf, C> class_10947<T, B, C> method_68872(
        NetworkPhase networkPhase, Consumer<NetworkStateBuilder<T, B, C>> consumer
    ) {
        return method_68871(networkPhase, NetworkSide.SERVERBOUND, consumer);
    }

    public static <T extends ClientPacketListener, B extends ByteBuf, C> class_10947<T, B, C> method_68873(
        NetworkPhase networkPhase, Consumer<NetworkStateBuilder<T, B, C>> consumer
    ) {
        return method_68871(networkPhase, NetworkSide.CLIENTBOUND, consumer);
    }

    record NetworkStateImpl<L extends PacketListener>(
        NetworkPhase id, NetworkSide side, PacketCodec<ByteBuf, Packet<? super L>> codec, @Nullable PacketBundleHandler bundleHandler
    ) implements NetworkState<L> {
    }

    record PacketType<T extends PacketListener, P extends Packet<? super T>, B extends ByteBuf, C>(
        net.minecraft.network.packet.PacketType<P> id, PacketCodec<? super B, P> codec, @Nullable class_10945<B, P, C> modifier
    ) {
        public void add(SideValidatingDispatchingCodecBuilder<ByteBuf, T> builder, Function<ByteBuf, B> function, C object) {
            PacketCodec<? super B, P> packetCodec;
            if (this.modifier != null) {
                packetCodec = this.modifier.apply(this.codec, object);
            } else {
                packetCodec = this.codec;
            }

            PacketCodec<ByteBuf, P> packetCodec3 = packetCodec.mapBuf(function);
            builder.add(this.id, packetCodec3);
        }
    }
}

