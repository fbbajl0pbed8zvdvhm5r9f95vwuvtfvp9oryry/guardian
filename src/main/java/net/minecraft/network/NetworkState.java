package net.minecraft.network;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.Maps;
import gnu.trove.map.TIntObjectMap;
import gnu.trove.map.hash.TIntObjectHashMap;
import java.util.Map;
import org.apache.logging.log4j.LogManager;

public enum NetworkState {
    HANDSHAKING(-1),
    PLAY(0),
    STATUS(1),
    LOGIN(2);

    private static final TIntObjectMap field_22433 = new TIntObjectHashMap();
    private static final Map PACKET_TO_STATE = Maps.newHashMap();
    private final int stateId;
    private final Map packetClasses = Maps.newEnumMap(NetworkSide.class);

    NetworkState(int var3) {
        this.stateId = var3;
    }

    protected NetworkState register(NetworkSide var1, Class var2) {
        BiMap var3 = (BiMap)this.packetClasses.get(var1);
        if (var3 == null) {
            var3 = HashBiMap.create();
            this.packetClasses.put(var1, var3);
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

    public Integer getRawId(NetworkSide var1, Packet var2) {
        return (Integer)((BiMap)this.packetClasses.get(var1)).inverse().get(var2.getClass());
    }

    public Packet createPacket(NetworkSide var1, int var2) {
        Class var3 = (Class)((BiMap)this.packetClasses.get(var1)).get(var2);
        return var3 == null ? null : (Packet)var3.newInstance();
    }

    public int getId() {
        return this.stateId;
    }

    public static NetworkState byId(int var0) {
        return (NetworkState)field_22433.get(var0);
    }

    public static NetworkState getPacketHandlerState(Packet var0) {
        return (NetworkState)PACKET_TO_STATE.get(var0.getClass());
    }

    static {
        for (NetworkState var3 : values()) {
            field_22433.put(var3.getId(), var3);

            for (NetworkSide var5 : var3.packetClasses.keySet()) {
                for (Class var7 : ((BiMap)var3.packetClasses.get(var5)).values()) {
                    if (PACKET_TO_STATE.containsKey(var7) && PACKET_TO_STATE.get(var7) != var3) {
                        throw new Error("Packet " + var7 + " is already assigned to protocol " + PACKET_TO_STATE.get(var7) + " - can't reassign to " + var3);
                    }

                    try {
                        var7.newInstance();
                    } catch (Throwable var9) {
                        throw new Error("Packet " + var7 + " fails instantiation checks! " + var7);
                    }

                    PACKET_TO_STATE.put(var7, var3);
                }
            }
        }
    }
}

