package net.minecraft.network.protocol;

import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.network.ClientboundPacketListener;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.PacketListener;
import net.minecraft.network.ProtocolInfo;
import net.minecraft.network.ServerboundPacketListener;
import net.minecraft.network.codec.StreamCodec;

public class ProtocolInfoBuilder<T extends PacketListener, B extends ByteBuf> {
    private final ConnectionProtocol protocol;
    private final PacketFlow flow;
    private final List<ProtocolInfoBuilder.CodecEntry<T, ?, B>> codecs = new ArrayList<>();
    @Nullable
    private BundlerInfo bundlerInfo;

    public ProtocolInfoBuilder(ConnectionProtocol protocol, PacketFlow flow) {
        this.protocol = protocol;
        this.flow = flow;
    }

    public <P extends Packet<? super T>> ProtocolInfoBuilder<T, B> addPacket(PacketType<P> type, StreamCodec<? super B, P> serializer) {
        this.codecs.add(new ProtocolInfoBuilder.CodecEntry<>(type, serializer));
        return this;
    }

    public <P extends BundlePacket<? super T>, D extends BundleDelimiterPacket<? super T>> ProtocolInfoBuilder<T, B> withBundlePacket(
        PacketType<P> type, Function<Iterable<Packet<? super T>>, P> bundler, D packet
    ) {
        StreamCodec<ByteBuf, D> streamCodec = StreamCodec.unit(packet);
        PacketType<D> packetType = (PacketType<D>)packet.type();
        this.codecs.add(new ProtocolInfoBuilder.CodecEntry<>(packetType, streamCodec));
        this.bundlerInfo = BundlerInfo.createForPacket(type, bundler, packet);
        return this;
    }

    private StreamCodec<ByteBuf, Packet<? super T>> buildPacketCodec(Function<ByteBuf, B> bufferFactory, List<ProtocolInfoBuilder.CodecEntry<T, ?, B>> codecs) {
        ProtocolCodecBuilder<ByteBuf, T> protocolCodecBuilder = new ProtocolCodecBuilder<>(this.flow);

        for (ProtocolInfoBuilder.CodecEntry<T, ?, B> codecEntry : codecs) {
            codecEntry.addToBuilder(protocolCodecBuilder, bufferFactory);
        }

        return protocolCodecBuilder.build();
    }

    public ProtocolInfo<T> build(Function<ByteBuf, B> bufferFactory) {
        return new ProtocolInfoBuilder.Implementation<>(this.protocol, this.flow, this.buildPacketCodec(bufferFactory, this.codecs), this.bundlerInfo);
    }

    public ProtocolInfo.Unbound<T, B> buildUnbound() {
        List<ProtocolInfoBuilder.CodecEntry<T, ?, B>> list = List.copyOf(this.codecs);
        BundlerInfo bundlerInfo = this.bundlerInfo;
        return function -> new ProtocolInfoBuilder.Implementation<>(this.protocol, this.flow, this.buildPacketCodec(function, list), bundlerInfo);
    }

    private static <L extends PacketListener> ProtocolInfo<L> protocol(
        ConnectionProtocol protocol, PacketFlow flow, Consumer<ProtocolInfoBuilder<L, FriendlyByteBuf>> consumer
    ) {
        ProtocolInfoBuilder<L, FriendlyByteBuf> protocolInfoBuilder = new ProtocolInfoBuilder<>(protocol, flow);
        consumer.accept(protocolInfoBuilder);
        return protocolInfoBuilder.build(FriendlyByteBuf::new);
    }

    public static <T extends ServerboundPacketListener> ProtocolInfo<T> serverboundProtocol(
        ConnectionProtocol protocol, Consumer<ProtocolInfoBuilder<T, FriendlyByteBuf>> builder
    ) {
        return protocol(protocol, PacketFlow.SERVERBOUND, builder);
    }

    public static <T extends ClientboundPacketListener> ProtocolInfo<T> clientboundProtocol(
        ConnectionProtocol protocol, Consumer<ProtocolInfoBuilder<T, FriendlyByteBuf>> builder
    ) {
        return protocol(protocol, PacketFlow.CLIENTBOUND, builder);
    }

    private static <L extends PacketListener, B extends ByteBuf> ProtocolInfo.Unbound<L, B> protocolUnbound(
        ConnectionProtocol protocol, PacketFlow flow, Consumer<ProtocolInfoBuilder<L, B>> builder
    ) {
        ProtocolInfoBuilder<L, B> protocolInfoBuilder = new ProtocolInfoBuilder<>(protocol, flow);
        builder.accept(protocolInfoBuilder);
        return protocolInfoBuilder.buildUnbound();
    }

    public static <T extends ServerboundPacketListener, B extends ByteBuf> ProtocolInfo.Unbound<T, B> serverboundProtocolUnbound(
        ConnectionProtocol protocol, Consumer<ProtocolInfoBuilder<T, B>> builder
    ) {
        return protocolUnbound(protocol, PacketFlow.SERVERBOUND, builder);
    }

    public static <T extends ClientboundPacketListener, B extends ByteBuf> ProtocolInfo.Unbound<T, B> clientboundProtocolUnbound(
        ConnectionProtocol protocol, Consumer<ProtocolInfoBuilder<T, B>> builder
    ) {
        return protocolUnbound(protocol, PacketFlow.CLIENTBOUND, builder);
    }

    record CodecEntry<T extends PacketListener, P extends Packet<? super T>, B extends ByteBuf>(PacketType<P> type, StreamCodec<? super B, P> serializer) {
        public void addToBuilder(ProtocolCodecBuilder<ByteBuf, T> codecBuilder, Function<ByteBuf, B> bufferFactory) {
            StreamCodec<ByteBuf, P> streamCodec = this.serializer.mapStream(bufferFactory);
            codecBuilder.add(this.type, streamCodec);
        }
    }

    record Implementation<L extends PacketListener>(
        ConnectionProtocol id, PacketFlow flow, StreamCodec<ByteBuf, Packet<? super L>> codec, @Nullable BundlerInfo bundlerInfo
    ) implements ProtocolInfo<L> {
    }
}

