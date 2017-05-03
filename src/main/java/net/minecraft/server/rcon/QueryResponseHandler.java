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
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServerAccess;

@Environment(EnvType.SERVER)
public class QueryResponseHandler extends RconBase {
    private long lastQueryTime;
    private int queryPort;
    private final int port;
    private final int maxPlayerCount;
    private final String motd;
    private final String worldSaveName;
    private DatagramSocket socket;
    private final byte[] packetBuffer = new byte[1460];
    private DatagramPacket currentPacket;
    private final Map<SocketAddress, String> f_98183432;
    private String hostIp;
    private String ip;
    private final Map<SocketAddress, QueryResponseHandler.Query> queries;
    private final long f_46443194;
    private final DataStreamHelper dataStreamHelper;
    private long lastResponseTime;

    public QueryResponseHandler(DedicatedServerAccess dedicatedServerAccess) {
        super(dedicatedServerAccess, "Query Listener");
        this.queryPort = dedicatedServerAccess.getIntProperty("query.port", 0);
        this.ip = dedicatedServerAccess.getIp();
        this.port = dedicatedServerAccess.getPort();
        this.motd = dedicatedServerAccess.getMotd();
        this.maxPlayerCount = dedicatedServerAccess.getMaxPlayerCount();
        this.worldSaveName = dedicatedServerAccess.getWorldSaveName();
        this.lastResponseTime = 0L;
        this.hostIp = "0.0.0.0";
        if (!this.ip.isEmpty() && !this.hostIp.equals(this.ip)) {
            this.hostIp = this.ip;
        } else {
            this.ip = "0.0.0.0";

            try {
                InetAddress inetAddress = InetAddress.getLocalHost();
                this.hostIp = inetAddress.getHostAddress();
            } catch (UnknownHostException unknownHostException) {
                this.warn(
                    "Unable to determine local host IP, please set server-ip in '"
                        + dedicatedServerAccess.getPropertiesFilePath()
                        + "' : "
                        + unknownHostException.getMessage()
                );
            }
        }

        if (0 == this.queryPort) {
            this.queryPort = this.port;
            this.info("Setting default query port to " + this.queryPort);
            dedicatedServerAccess.setProperty("query.port", this.queryPort);
            dedicatedServerAccess.setProperty("debug", false);
            dedicatedServerAccess.saveProperties();
        }

        this.f_98183432 = Maps.newHashMap();
        this.dataStreamHelper = new DataStreamHelper(1460);
        this.queries = Maps.newHashMap();
        this.f_46443194 = new Date().getTime();
    }

    private void reply(byte[] bs, DatagramPacket datagramPacket) throws IOException {
        this.socket.send(new DatagramPacket(bs, bs.length, datagramPacket.getSocketAddress()));
    }

    private boolean handle(DatagramPacket datagramPacket) throws IOException {
        byte[] bs = datagramPacket.getData();
        int i = datagramPacket.getLength();
        SocketAddress socketAddress = datagramPacket.getSocketAddress();
        this.log("Packet len " + i + " [" + socketAddress + "]");
        if (3 <= i && -2 == bs[0] && -3 == bs[1]) {
            this.log("Packet '" + BufferHelper.toHex(bs[2]) + "' [" + socketAddress + "]");
            switch (bs[2]) {
                case 0:
                    if (!this.isValidQuery(datagramPacket)) {
                        this.log("Invalid challenge [" + socketAddress + "]");
                        return false;
                    } else if (15 == i) {
                        this.reply(this.createRulesReply(datagramPacket), datagramPacket);
                        this.log("Rules [" + socketAddress + "]");
                    } else {
                        DataStreamHelper dataStreamHelper = new DataStreamHelper(1460);
                        dataStreamHelper.write(0);
                        dataStreamHelper.write(this.getMessageBytes(datagramPacket.getSocketAddress()));
                        dataStreamHelper.writeBytes(this.motd);
                        dataStreamHelper.writeBytes("SMP");
                        dataStreamHelper.writeBytes(this.worldSaveName);
                        dataStreamHelper.writeBytes(Integer.toString(this.getCurrentPlayerCount()));
                        dataStreamHelper.writeBytes(Integer.toString(this.maxPlayerCount));
                        dataStreamHelper.writeShort((short)this.port);
                        dataStreamHelper.writeBytes(this.hostIp);
                        this.reply(dataStreamHelper.bytes(), datagramPacket);
                        this.log("Status [" + socketAddress + "]");
                    }
                default:
                    return true;
                case 9:
                    this.createQuery(datagramPacket);
                    this.log("Challenge [" + socketAddress + "]");
                    return true;
            }
        } else {
            this.log("Invalid packet [" + socketAddress + "]");
            return false;
        }
    }

    private byte[] createRulesReply(DatagramPacket datagramPacket) throws IOException {
        long l = MinecraftServer.getTimeMillis();
        if (l < this.lastResponseTime + 5000L) {
            byte[] bs = this.dataStreamHelper.bytes();
            byte[] cs = this.getMessageBytes(datagramPacket.getSocketAddress());
            bs[1] = cs[0];
            bs[2] = cs[1];
            bs[3] = cs[2];
            bs[4] = cs[3];
            return bs;
        }

        this.lastResponseTime = l;
        this.dataStreamHelper.reset();
        this.dataStreamHelper.write(0);
        this.dataStreamHelper.write(this.getMessageBytes(datagramPacket.getSocketAddress()));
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
        String[] strings = this.server.getPlayerNames();

        for (String string : strings) {
            this.dataStreamHelper.writeBytes(string);
        }

        this.dataStreamHelper.write(0);
        return this.dataStreamHelper.bytes();
    }

    private byte[] getMessageBytes(SocketAddress socketAddress) {
        return this.queries.get(socketAddress).getMessageBytes();
    }

    private Boolean isValidQuery(DatagramPacket datagramPacket) {
        SocketAddress socketAddress = datagramPacket.getSocketAddress();
        if (!this.queries.containsKey(socketAddress)) {
            return false;
        }

        byte[] bs = datagramPacket.getData();
        return this.queries.get(socketAddress).getId() != BufferHelper.getIntBE(bs, 7, datagramPacket.getLength()) ? false : true;
    }

    private void createQuery(DatagramPacket datagramPacket) throws IOException {
        QueryResponseHandler.Query query = new QueryResponseHandler.Query(datagramPacket);
        this.queries.put(datagramPacket.getSocketAddress(), query);
        this.reply(query.getReplyBuf(), datagramPacket);
    }

    private void cleanUp() {
        if (this.running) {
            long l = MinecraftServer.getTimeMillis();
            if (l >= this.lastQueryTime + 30000L) {
                this.lastQueryTime = l;
                Iterator<Entry<SocketAddress, QueryResponseHandler.Query>> iterator = this.queries.entrySet().iterator();

                while (iterator.hasNext()) {
                    Entry<SocketAddress, QueryResponseHandler.Query> entry = iterator.next();
                    if (entry.getValue().startedBefore(l)) {
                        iterator.remove();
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
                } catch (SocketTimeoutException socketTimeoutException) {
                    this.cleanUp();
                } catch (PortUnreachableException var8) {
                } catch (IOException iOException) {
                    this.handleIoException(iOException);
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

    private void handleIoException(Exception exception) {
        if (this.running) {
            this.warn("Unexpected exception, buggy JRE? (" + exception + ")");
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
        } catch (SocketException socketException) {
            this.warn("Unable to initialise query system on " + this.ip + ":" + this.queryPort + " (Socket): " + socketException.getMessage());
        } catch (UnknownHostException unknownHostException) {
            this.warn("Unable to initialise query system on " + this.ip + ":" + this.queryPort + " (Unknown Host): " + unknownHostException.getMessage());
        } catch (Exception exception) {
            this.warn("Unable to initialise query system on " + this.ip + ":" + this.queryPort + " (E): " + exception.getMessage());
        }

        return false;
    }

    @Environment(EnvType.SERVER)
    class Query {
        private final long startTime = new Date().getTime();
        private final int id;
        private final byte[] messageBytes;
        private final byte[] replyBuf;
        private final String message;

        public Query(DatagramPacket datagramPacket) {
            byte[] bs = datagramPacket.getData();
            this.messageBytes = new byte[4];
            this.messageBytes[0] = bs[3];
            this.messageBytes[1] = bs[4];
            this.messageBytes[2] = bs[5];
            this.messageBytes[3] = bs[6];
            this.message = new String(this.messageBytes, StandardCharsets.UTF_8);
            this.id = new Random().nextInt(16777216);
            this.replyBuf = String.format("\t%s%d\u0000", this.message, this.id).getBytes(StandardCharsets.UTF_8);
        }

        public Boolean startedBefore(long l) {
            return this.startTime < l;
        }

        public int getId() {
            return this.id;
        }

        public byte[] getReplyBuf() {
            return this.replyBuf;
        }

        public byte[] getMessageBytes() {
            return this.messageBytes;
        }
    }
}

