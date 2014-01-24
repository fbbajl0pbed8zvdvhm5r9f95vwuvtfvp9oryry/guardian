package net.minecraft.server.rcon;

import com.google.common.collect.Maps;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.PortUnreachableException;
import java.net.SocketAddress;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.Date;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServerAccess;

@Environment(EnvType.SERVER)
public class QueryResponseHandler extends RconBase {
    private long lastQueryTime;
    private int queryPort;
    private int port;
    private int maxPlayerCount;
    private String motd;
    private String worldSaveName;
    private DatagramSocket socket;
    private byte[] packetBuffer = new byte[1460];
    private DatagramPacket currentPacket;
    private Map f_98183432;
    private String hostIp;
    private String ip;
    private Map queries;
    private long f_46443194;
    private DataStreamHelper dataStreamHelper;
    private long lastResponseTime;

    public QueryResponseHandler(DedicatedServerAccess var1) {
        super(var1, "Query Listener");
        this.queryPort = var1.getIntProperty("query.port", 0);
        this.ip = var1.getIp();
        this.port = var1.getPort();
        this.motd = var1.getMotd();
        this.maxPlayerCount = var1.getMaxPlayerCount();
        this.worldSaveName = var1.getWorldSaveName();
        this.lastResponseTime = 0L;
        this.hostIp = "0.0.0.0";
        if (0 != this.ip.length() && !this.hostIp.equals(this.ip)) {
            this.hostIp = this.ip;
        } else {
            this.ip = "0.0.0.0";

            try {
                InetAddress var2 = InetAddress.getLocalHost();
                this.hostIp = var2.getHostAddress();
            } catch (UnknownHostException var3) {
                this.warn("Unable to determine local host IP, please set server-ip in '" + var1.getPropertiesFilePath() + "' : " + var3.getMessage());
            }
        }

        if (0 == this.queryPort) {
            this.queryPort = this.port;
            this.info("Setting default query port to " + this.queryPort);
            var1.setProperty("query.port", this.queryPort);
            var1.setProperty("debug", false);
            var1.saveProperties();
        }

        this.f_98183432 = Maps.newHashMap();
        this.dataStreamHelper = new DataStreamHelper(1460);
        this.queries = Maps.newHashMap();
        this.f_46443194 = new Date().getTime();
    }

    private void reply(byte[] var1, DatagramPacket var2) {
        this.socket.send(new DatagramPacket(var1, var1.length, var2.getSocketAddress()));
    }

    private boolean handle(DatagramPacket var1) {
        byte[] var2 = var1.getData();
        int var3 = var1.getLength();
        SocketAddress var4 = var1.getSocketAddress();
        this.log("Packet len " + var3 + " [" + var4 + "]");
        if (3 <= var3 && -2 == var2[0] && -3 == var2[1]) {
            this.log("Packet '" + BufferHelper.toHex(var2[2]) + "' [" + var4 + "]");
            switch (var2[2]) {
                case 0:
                    if (!this.isValidQuery(var1)) {
                        this.log("Invalid challenge [" + var4 + "]");
                        return false;
                    } else if (15 == var3) {
                        this.reply(this.createRulesReply(var1), var1);
                        this.log("Rules [" + var4 + "]");
                    } else {
                        DataStreamHelper var5 = new DataStreamHelper(1460);
                        var5.write(0);
                        var5.write(this.getMessageBytes(var1.getSocketAddress()));
                        var5.writeBytes(this.motd);
                        var5.writeBytes("SMP");
                        var5.writeBytes(this.worldSaveName);
                        var5.writeBytes(Integer.toString(this.getCurrentPlayerCount()));
                        var5.writeBytes(Integer.toString(this.maxPlayerCount));
                        var5.writeShort((short)this.port);
                        var5.writeBytes(this.hostIp);
                        this.reply(var5.bytes(), var1);
                        this.log("Status [" + var4 + "]");
                    }
                default:
                    return true;
                case 9:
                    this.createQuery(var1);
                    this.log("Challenge [" + var4 + "]");
                    return true;
            }
        } else {
            this.log("Invalid packet [" + var4 + "]");
            return false;
        }
    }

    private byte[] createRulesReply(DatagramPacket var1) {
        long var2 = MinecraftServer.getTimeMillis();
        if (var2 < this.lastResponseTime + 5000L) {
            byte[] var9 = this.dataStreamHelper.bytes();
            byte[] var10 = this.getMessageBytes(var1.getSocketAddress());
            var9[1] = var10[0];
            var9[2] = var10[1];
            var9[3] = var10[2];
            var9[4] = var10[3];
            return var9;
        }

        this.lastResponseTime = var2;
        this.dataStreamHelper.reset();
        this.dataStreamHelper.write(0);
        this.dataStreamHelper.write(this.getMessageBytes(var1.getSocketAddress()));
        this.dataStreamHelper.writeBytes("splitnum");
        this.dataStreamHelper.write(128);
        this.dataStreamHelper.write(0);
        this.dataStreamHelper.writeBytes("hostname");
        this.dataStreamHelper.writeBytes(this.motd);
        this.dataStreamHelper.writeBytes("gametype");
        this.dataStreamHelper.writeBytes("SMP");
        this.dataStreamHelper.writeBytes("game_id");
        this.dataStreamHelper.writeBytes("MINECRAFT");
        this.dataStreamHelper.writeBytes("version");
        this.dataStreamHelper.writeBytes(this.server.getGameVersion());
        this.dataStreamHelper.writeBytes("plugins");
        this.dataStreamHelper.writeBytes(this.server.getPlugins());
        this.dataStreamHelper.writeBytes("map");
        this.dataStreamHelper.writeBytes(this.worldSaveName);
        this.dataStreamHelper.writeBytes("numplayers");
        this.dataStreamHelper.writeBytes("" + this.getCurrentPlayerCount());
        this.dataStreamHelper.writeBytes("maxplayers");
        this.dataStreamHelper.writeBytes("" + this.maxPlayerCount);
        this.dataStreamHelper.writeBytes("hostport");
        this.dataStreamHelper.writeBytes("" + this.port);
        this.dataStreamHelper.writeBytes("hostip");
        this.dataStreamHelper.writeBytes(this.hostIp);
        this.dataStreamHelper.write(0);
        this.dataStreamHelper.write(1);
        this.dataStreamHelper.writeBytes("player_");
        this.dataStreamHelper.write(0);
        String[] var4 = this.server.getPlayerNames();

        for (String var8 : var4) {
            this.dataStreamHelper.writeBytes(var8);
        }

        this.dataStreamHelper.write(0);
        return this.dataStreamHelper.bytes();
    }

    private byte[] getMessageBytes(SocketAddress var1) {
        return ((QueryResponseHandler__Query)this.queries.get(var1)).getMessageBytes();
    }

    private Boolean isValidQuery(DatagramPacket var1) {
        SocketAddress var2 = var1.getSocketAddress();
        if (!this.queries.containsKey(var2)) {
            return false;
        }

        byte[] var3 = var1.getData();
        return ((QueryResponseHandler__Query)this.queries.get(var2)).getId() != BufferHelper.getIntBE(var3, 7, var1.getLength()) ? false : true;
    }

    private void createQuery(DatagramPacket var1) {
        QueryResponseHandler__Query var2 = new QueryResponseHandler__Query(this, var1);
        this.queries.put(var1.getSocketAddress(), var2);
        this.reply(var2.getReplyBuf(), var1);
    }

    private void cleanUp() {
        if (this.running) {
            long var1 = MinecraftServer.getTimeMillis();
            if (var1 >= this.lastQueryTime + 30000L) {
                this.lastQueryTime = var1;
                Iterator var3 = this.queries.entrySet().iterator();

                while (var3.hasNext()) {
                    Entry var4 = (Entry)var3.next();
                    if (((QueryResponseHandler__Query)var4.getValue()).startedBefore(var1)) {
                        var3.remove();
                    }
                }
            }
        }
    }

    @Override
    public void run() {
        this.info("Query running on " + this.ip + ":" + this.queryPort);
        this.lastQueryTime = MinecraftServer.getTimeMillis();
        this.currentPacket = new DatagramPacket(this.packetBuffer, this.packetBuffer.length);

        try {
            while (this.running) {
                try {
                    this.socket.receive(this.currentPacket);
                    this.cleanUp();
                    this.handle(this.currentPacket);
                } catch (SocketTimeoutException var7) {
                    this.cleanUp();
                } catch (PortUnreachableException var8) {
                } catch (IOException var9) {
                    this.handleIoException(var9);
                }
            }
        } finally {
            this.forceClose();
        }
    }

    @Override
    public void start() {
        if (!this.running) {
            if (0 < this.queryPort && 65535 >= this.queryPort) {
                if (this.initialize()) {
                    super.start();
                }
            } else {
                this.warn("Invalid query port " + this.queryPort + " found in '" + this.server.getPropertiesFilePath() + "' (queries disabled)");
            }
        }
    }

    private void handleIoException(Exception var1) {
        if (this.running) {
            this.warn("Unexpected exception, buggy JRE? (" + var1.toString() + ")");
            if (!this.initialize()) {
                this.logError("Failed to recover from buggy JRE, shutting down!");
                this.running = false;
            }
        }
    }

    private boolean initialize() {
        try {
            this.socket = new DatagramSocket(this.queryPort, InetAddress.getByName(this.ip));
            this.registerSocket(this.socket);
            this.socket.setSoTimeout(500);
            return true;
        } catch (SocketException var2) {
            this.warn("Unable to initialise query system on " + this.ip + ":" + this.queryPort + " (Socket): " + var2.getMessage());
        } catch (UnknownHostException var3) {
            this.warn("Unable to initialise query system on " + this.ip + ":" + this.queryPort + " (Unknown Host): " + var3.getMessage());
        } catch (Exception var4) {
            this.warn("Unable to initialise query system on " + this.ip + ":" + this.queryPort + " (E): " + var4.getMessage());
        }

        return false;
    }
}

