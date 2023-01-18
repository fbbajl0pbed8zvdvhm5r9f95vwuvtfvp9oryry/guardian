package net.minecraft.network.protocol;

import io.netty.util.AttributeKey;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.network.PacketListener;

public interface BundlerInfo {
    AttributeKey<BundlerInfo.Provider> BUNDLER_PROVIDER = AttributeKey.valueOf("bundler");
    int BUNDLE_SIZE_LIMIT = 4096;
    BundlerInfo EMPTY = new BundlerInfo() {
        @Override
        public void unbundlePacket(Packet<?> packet, Consumer<Packet<?>> consumer) {
            consumer.accept(packet);
        }

        @Nullable
        @Override
        public BundlerInfo.Bundler startPacketBundling(Packet<?> packet) {
            return null;
        }
    };

    static <T extends PacketListener, P extends BundlePacket<T>> BundlerInfo createForPacket(
        final Class<P> class_, final Function<Iterable<Packet<T>>, P> function, final BundleDelimiterPacket<T> bundleDelimiterPacket
    ) {
        return new BundlerInfo() {
            @Override
            public void unbundlePacket(Packet<?> packet, Consumer<Packet<?>> consumer) {
                if (packet.getClass() == class_) {
                    P bundlePacket = (P)packet;
                    consumer.accept(bundleDelimiterPacket);
                    bundlePacket.subPackets().forEach(consumer);
                    consumer.accept(bundleDelimiterPacket);
                } else {
                    consumer.accept(packet);
                }
            }

            @Nullable
            @Override
            public BundlerInfo.Bundler startPacketBundling(Packet<?> packet) {
                return packet == bundleDelimiterPacket ? new BundlerInfo.Bundler() {
                    private final List<Packet<T>> bundlePackets = new ArrayList<>();

                    @Nullable
                    @Override
                    public Packet<?> addPacket(Packet<?> packet) {
                        if (packet == bundleDelimiterPacket) {
                            return function.apply(this.bundlePackets);
                        }

                        Packet<T> packet2 = (Packet<T>)packet;
                        if (this.bundlePackets.size() >= 4096) {
                            throw new IllegalStateException("Too many packets in a bundle");
                        }

                        this.bundlePackets.add(packet2);
                        return null;
                    }
                } : null;
            }
        };
    }

    void unbundlePacket(Packet<?> packet, Consumer<Packet<?>> consumer);

    @Nullable
    BundlerInfo.Bundler startPacketBundling(Packet<?> packet);

    interface Bundler {
        @Nullable
        Packet<?> addPacket(Packet<?> packet);
    }

    interface Provider {
        BundlerInfo getBundlerInfo(PacketFlow packetFlow);
    }
}

