package net.minecraft.network;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.network.packet.Packet;
import org.apache.logging.log4j.LogManager;

public enum NetworkProtocol {
    HANDSHAKE(-1),
    PLAY(0),
    STATUS(1),
    LOGIN(2);

    private static int MIN_ID = -1;
    private static int MAX_ID = 2;
    private static final NetworkProtocol[] BY_ID = new NetworkProtocol[MAX_ID - MIN_ID + 1];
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
        return var0 >= MIN_ID && var0 <= MAX_ID ? BY_ID[var0 - MIN_ID] : null;
    }

    public static NetworkProtocol byPacket(Packet var0) {
        return (NetworkProtocol)BY_PACKET.get(var0.getClass());
    }

    static {
        for (NetworkProtocol var3 : values()) {
            int var4 = var3.getId();
            if (var4 < MIN_ID || var4 > MAX_ID) {
                throw new Error("Invalid protocol ID " + Integer.toString(var4));
            }

            BY_ID[var4 - MIN_ID] = var3;

            for (PacketFlow var6 : var3.packets.keySet()) {
                for (Class var8 : ((BiMap)var3.packets.get(var6)).values()) {
                    if (BY_PACKET.containsKey(var8) && BY_PACKET.get(var8) != var3) {
                        throw new Error("Packet " + var8 + " is already assigned to protocol " + BY_PACKET.get(var8) + " - can't reassign to " + var3);
                    }

                    try {
                        var8.newInstance();
                    } catch (Throwable var10) {
                        throw new Error("Packet " + var8 + " fails instantiation checks! " + var8);
                    }

                    BY_PACKET.put(var8, var3);
                }
            }
        }
    }
}

