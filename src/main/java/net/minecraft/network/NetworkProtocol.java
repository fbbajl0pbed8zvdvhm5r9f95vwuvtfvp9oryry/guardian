package net.minecraft.network;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.Iterables;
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
    private final BiMap c2sPackets = HashBiMap.create();
    private final BiMap s2cPackets = HashBiMap.create();

    NetworkProtocol(int var3) {
        this.id = var3;
    }

    protected NetworkProtocol registerC2S(int var1, Class var2) {
        if (this.c2sPackets.containsKey(var1)) {
            String var4 = "Serverbound packet ID " + var1 + " is already assigned to " + this.c2sPackets.get(var1) + "; cannot re-assign to " + var2;
            LogManager.getLogger().fatal(var4);
            throw new IllegalArgumentException(var4);
        } else if (this.c2sPackets.containsValue(var2)) {
            String var3 = "Serverbound packet " + var2 + " is already assigned to ID " + this.c2sPackets.inverse().get(var2) + "; cannot re-assign to " + var1;
            LogManager.getLogger().fatal(var3);
            throw new IllegalArgumentException(var3);
        } else {
            this.c2sPackets.put(var1, var2);
            return this;
        }
    }

    protected NetworkProtocol registerS2C(int var1, Class var2) {
        if (this.s2cPackets.containsKey(var1)) {
            String var4 = "Clientbound packet ID " + var1 + " is already assigned to " + this.s2cPackets.get(var1) + "; cannot re-assign to " + var2;
            LogManager.getLogger().fatal(var4);
            throw new IllegalArgumentException(var4);
        } else if (this.s2cPackets.containsValue(var2)) {
            String var3 = "Clientbound packet " + var2 + " is already assigned to ID " + this.s2cPackets.inverse().get(var2) + "; cannot re-assign to " + var1;
            LogManager.getLogger().fatal(var3);
            throw new IllegalArgumentException(var3);
        } else {
            this.s2cPackets.put(var1, var2);
            return this;
        }
    }

    public BiMap getC2SPackets() {
        return this.c2sPackets;
    }

    public BiMap getS2CPackets() {
        return this.s2cPackets;
    }

    public BiMap getIncomingPackets(boolean var1) {
        return var1 ? this.getS2CPackets() : this.getC2SPackets();
    }

    public BiMap getOutgoingPackets(boolean var1) {
        return var1 ? this.getC2SPackets() : this.getS2CPackets();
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

            for (Class var5 : Iterables.concat(var3.getS2CPackets().values(), var3.getC2SPackets().values())) {
                if (BY_PACKET.containsKey(var5) && BY_PACKET.get(var5) != var3) {
                    throw new Error("Packet " + var5 + " is already assigned to protocol " + BY_PACKET.get(var5) + " - can't reassign to " + var3);
                }

                try {
                    Packet var6 = (Packet)var5.newInstance();
                } catch (Throwable var8) {
                    throw new Error("Packet " + var5 + " fails instantiation checks! " + var5);
                }

                BY_PACKET.put(var5, var3);
            }
        }
    }
}

