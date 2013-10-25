package net.minecraft.network;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.Iterables;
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

    private static final TIntObjectMap TYPE = new TIntObjectHashMap();
    private static final Map PACKET_TO_STATE = Maps.newHashMap();
    private final int stateId;
    private final BiMap CLIENT_TO_SERVER = HashBiMap.create();
    private final BiMap SERVER_TO_CLIENT = HashBiMap.create();

    NetworkState(int var3) {
        this.stateId = var3;
    }

    protected NetworkState registerClientToServer(int var1, Class var2) {
        if (this.CLIENT_TO_SERVER.containsKey(var1)) {
            String var4 = "Serverbound packet ID " + var1 + " is already assigned to " + this.CLIENT_TO_SERVER.get(var1) + "; cannot re-assign to " + var2;
            LogManager.getLogger().fatal(var4);
            throw new IllegalArgumentException(var4);
        } else if (this.CLIENT_TO_SERVER.containsValue(var2)) {
            String var3 = "Serverbound packet "
                + var2
                + " is already assigned to ID "
                + this.CLIENT_TO_SERVER.inverse().get(var2)
                + "; cannot re-assign to "
                + var1;
            LogManager.getLogger().fatal(var3);
            throw new IllegalArgumentException(var3);
        } else {
            this.CLIENT_TO_SERVER.put(var1, var2);
            return this;
        }
    }

    protected NetworkState registerServerToClient(int var1, Class var2) {
        if (this.SERVER_TO_CLIENT.containsKey(var1)) {
            String var4 = "Clientbound packet ID " + var1 + " is already assigned to " + this.SERVER_TO_CLIENT.get(var1) + "; cannot re-assign to " + var2;
            LogManager.getLogger().fatal(var4);
            throw new IllegalArgumentException(var4);
        } else if (this.SERVER_TO_CLIENT.containsValue(var2)) {
            String var3 = "Clientbound packet "
                + var2
                + " is already assigned to ID "
                + this.SERVER_TO_CLIENT.inverse().get(var2)
                + "; cannot re-assign to "
                + var1;
            LogManager.getLogger().fatal(var3);
            throw new IllegalArgumentException(var3);
        } else {
            this.SERVER_TO_CLIENT.put(var1, var2);
            return this;
        }
    }

    public BiMap getClientToServer() {
        return this.CLIENT_TO_SERVER;
    }

    public BiMap getServerToClient() {
        return this.SERVER_TO_CLIENT;
    }

    public BiMap getReceivablePackets(boolean var1) {
        return var1 ? this.getServerToClient() : this.getClientToServer();
    }

    public BiMap getSendablePackets(boolean var1) {
        return var1 ? this.getClientToServer() : this.getServerToClient();
    }

    public int getId() {
        return this.stateId;
    }

    public static NetworkState byId(int var0) {
        return (NetworkState)TYPE.get(var0);
    }

    public static NetworkState getPacketHandlerState(Packet var0) {
        return (NetworkState)PACKET_TO_STATE.get(var0.getClass());
    }

    static {
        for (NetworkState var3 : values()) {
            TYPE.put(var3.getId(), var3);

            for (Class var5 : Iterables.concat(var3.getServerToClient().values(), var3.getClientToServer().values())) {
                if (PACKET_TO_STATE.containsKey(var5) && PACKET_TO_STATE.get(var5) != var3) {
                    throw new Error("Packet " + var5 + " is already assigned to protocol " + PACKET_TO_STATE.get(var5) + " - can't reassign to " + var3);
                }

                PACKET_TO_STATE.put(var5, var3);
            }
        }
    }
}

