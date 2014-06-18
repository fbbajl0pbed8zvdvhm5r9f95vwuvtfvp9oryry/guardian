package net.minecraft.network;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.Maps;
import gnu.trove.map.TIntObjectMap;
import gnu.trove.map.hash.TIntObjectHashMap;
import java.util.Map;
import net.minecraft.network.packet.Packet;
import org.apache.logging.log4j.LogManager;

public enum NetworkProtocol {
    HANDSHAKE(-1),
    PLAY(0),
    STATUS(1),
    LOGIN(2);

    private static final TIntObjectMap BY_ID = new TIntObjectHashMap();
    private static final Map BY_PACKET = Maps.newHashMap();
    private final int id;
    private final Map packets = Maps.newEnumMap(PacketFlow.class);

    NetworkProtocol(int var3) {
        this.id = var3;
    }

    protected NetworkProtocol register(PacketFlow var1, Class var2) {
        BiMap var3 = (BiMap)this.packets.get(var1);
        if (var3 == null) {
            var3 = HashBiMap.create();
            this.packets.put(var1, var3);
        }

        if (var3.containsValue(var2)) {
            String var4 = var1 + " packet " + var2 + " is already known to ID " + var3.inverse().get(var2);
            LogManager.getLogger().fatal(var4);
            throw new IllegalArgumentException(var4);
        } else {
            var3.put(var3.size(), var2);
            return this;
        }
    }

    public Integer getPacketId(PacketFlow var1, Packet var2) {
        return (Integer)((BiMap)this.packets.get(var1)).inverse().get(var2.getClass());
    }

    public Packet createPacket(PacketFlow var1, int var2) {
        Class var3 = (Class)((BiMap)this.packets.get(var1)).get(var2);
        return var3 == null ? null : (Packet)var3.newInstance();
    }

    public int getId() {
        return this.id;
    }

    public static NetworkProtocol byId(int var0) {
        return (NetworkProtocol)BY_ID.get(var0);
    }

    public static NetworkProtocol byPacket(Packet var0) {
        return (NetworkProtocol)BY_PACKET.get(var0.getClass());
    }

    static {
        for (NetworkProtocol var3 : values()) {
            BY_ID.put(var3.getId(), var3);

            for (PacketFlow var5 : var3.packets.keySet()) {
                for (Class var7 : ((BiMap)var3.packets.get(var5)).values()) {
                    if (BY_PACKET.containsKey(var7) && BY_PACKET.get(var7) != var3) {
                        throw new Error("Packet " + var7 + " is already assigned to protocol " + BY_PACKET.get(var7) + " - can't reassign to " + var3);
                    }

                    try {
                        var7.newInstance();
                    } catch (Throwable var9) {
                        throw new Error("Packet " + var7 + " fails instantiation checks! " + var7);
                    }

                    BY_PACKET.put(var7, var3);
                }
            }
        }
    }
}

