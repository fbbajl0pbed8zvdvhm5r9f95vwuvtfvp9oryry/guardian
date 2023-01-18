package net.minecraft.network.protocol;

import io.netty.util.AttributeKey;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.network.PacketListener;

public interface BundlerInfo {
    AttributeKey<Provider> BUNDLER_PROVIDER = AttributeKey.valueOf("bundler");
    int BUNDLE_SIZE_LIMIT = 4096;
    BundlerInfo EMPTY = new BundlerInfo() {
        public void unbundlePacket(Packet<?> packet, Consumer<Packet<?>> consumer) {
            consumer.accept(packet);
        }

        @Nullable
        public Bundler startPacketBundling(Packet<?> packet) {
            return null;
        }
    };

    static <T extends PacketListener, P extends BundlePacket<T>> BundlerInfo createForPacket(final Class<P> class_, final Function<Iterable<Packet<T>>, P> function, final BundleDelimiterPacket<T> bundleDelimiterPacket) {
        return new BundlerInfo() {
            public void unbundlePacket(Packet<?> packet, Consumer<Packet<?>> consumer) {
                if (packet.getClass() == class_) {
                    P bundlePacket = (BundlePacket)packet;
                    consumer.accept(bundleDelimiterPacket);
                    bundlePacket.subPackets().forEach(consumer);
                    consumer.accept(bundleDelimiterPacket);
                } else {
                    consumer.accept(packet);
                }

            }

            @Nullable
            public Bundler startPacketBundling(Packet<?> packet) {
                return packet == bundleDelimiterPacket ? new Bundler() {
                    private final List<Packet<T>> bundlePackets = new ArrayList();

                    @Nullable
                    public Packet<?> addPacket(Packet<?> packet) {
                        if (packet == bundleDelimiterPacket) {
                            return (Packet)function.apply(this.bundlePackets);
                        } else if (this.bundlePackets.size() >= 4096) {
                            throw new IllegalStateException("Too many packets in a bundle");
                        } else {
                            this.bundlePackets.add(packet);
                            return null;
                        }
                    }
                } : null;
            }
        };
    }

    void unbundlePacket(Packet<?> var1, Consumer<Packet<?>> var2);

    @Nullable
    Bundler startPacketBundling(Packet<?> var1);

    public interface Provider {
        BundlerInfo getBundlerInfo(PacketFlow var1);
    }

    public interface Bundler {
        @Nullable
        Packet<?> addPacket(Packet<?> var1);
    }
}

