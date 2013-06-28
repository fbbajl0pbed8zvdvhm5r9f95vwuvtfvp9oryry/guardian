package net.minecraft.network;

import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketException;
import java.security.PrivateKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javax.crypto.SecretKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.c2s.login.LoginKeyC2SPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.logging.LogManager;

public class OutboundConnection implements Connection {
    public static AtomicInteger READ_THREAD_COUNT = new AtomicInteger();
    public static AtomicInteger WRITE_THREAD_COUNT = new AtomicInteger();
    private final Object lock = new Object();
    private final LogManager logger;
    private Socket socket;
    private final SocketAddress address;
    private volatile DataInputStream input;
    private volatile DataOutputStream output;
    private volatile boolean open = true;
    private volatile boolean ignoreExceptions;
    private List field_6693 = Collections.synchronizedList(new ArrayList());
    private List sendQueue = Collections.synchronizedList(new ArrayList());
    private List worldSendQueue = Collections.synchronizedList(new ArrayList());
    private PacketListener packetListener;
    private boolean disconnecting;
    private Thread writeThread;
    private Thread readThread;
    private String disconnectReason = "";
    private Object[] args;
    private int ticksWithoutPackets;
    private int queuedBytes;
    public static int[] READ_BYTES_BY_ID = new int[256];
    public static int[] WRITTEN_BYTES_BY_ID = new int[256];
    public int field_2318;
    boolean decryptingInput;
    boolean encryptingOutput;
    private SecretKey field_2339;
    private PrivateKey key;
    private int field_2313 = 50;

    @Environment(EnvType.CLIENT)
    public OutboundConnection(LogManager var1, Socket var2, String var3, PacketListener var4) {
        this(var1, var2, var3, var4, null);
    }

    public OutboundConnection(LogManager var1, Socket var2, String var3, PacketListener var4, PrivateKey var5) {
        this.key = var5;
        this.socket = var2;
        this.logger = var1;
        this.address = var2.getRemoteSocketAddress();
        this.packetListener = var4;

        try {
            var2.setSoTimeout(30000);
            var2.setTrafficClass(24);
        } catch (SocketException var7) {
            System.err.println(var7.getMessage());
        }

        this.input = new DataInputStream(var2.getInputStream());
        this.output = new DataOutputStream(new BufferedOutputStream(var2.getOutputStream(), 5120));
        this.readThread = new PacketReaderThread(this, var3 + " read thread");
        this.writeThread = new PacketWriterThread(this, var3 + " write thread");
        this.readThread.start();
        this.writeThread.start();
    }

    @Override
    public void setPacketListener(PacketListener var1) {
        this.packetListener = var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void close() {
        this.wakeThreads();
        this.writeThread = null;
        this.readThread = null;
    }

    @Override
    public void send(Packet var1) {
        if (!this.disconnecting) {
            synchronized (this.lock) {
                this.queuedBytes = this.queuedBytes + var1.getSize() + 1;
                this.sendQueue.add(var1);
            }
        }
    }

    private boolean writePacket() {
        boolean var1 = false;

        try {
            if (this.field_2318 == 0
                || !this.sendQueue.isEmpty() && MinecraftServer.getTimeMillis() - ((Packet)this.sendQueue.get(0)).startTime >= this.field_2318) {
                Packet var2 = this.pollPacket(false);
                if (var2 != null) {
                    Packet.writePacket(var2, this.output);
                    if (var2 instanceof LoginKeyC2SPacket && !this.encryptingOutput) {
                        if (!this.packetListener.method_1846()) {
                            this.field_2339 = ((LoginKeyC2SPacket)var2).method_1937();
                        }

                        this.encryptOutput();
                    }

                    WRITTEN_BYTES_BY_ID[var2.getPacketId()] += var2.getSize() + 1;
                    var1 = true;
                }
            }

            if (this.field_2313-- <= 0
                && (
                    this.field_2318 == 0
                        || !this.worldSendQueue.isEmpty()
                            && MinecraftServer.getTimeMillis() - ((Packet)this.worldSendQueue.get(0)).startTime >= this.field_2318
                )) {
                Packet var4 = this.pollPacket(true);
                if (var4 != null) {
                    Packet.writePacket(var4, this.output);
                    WRITTEN_BYTES_BY_ID[var4.getPacketId()] += var4.getSize() + 1;
                    this.field_2313 = 0;
                    var1 = true;
                }
            }

            return var1;
        } catch (Exception var3) {
            if (!this.ignoreExceptions) {
                this.exceptionCaught(var3);
            }

            return false;
        }
    }

    private Packet pollPacket(boolean var1) {
        Packet var2 = null;
        List var3 = var1 ? this.worldSendQueue : this.sendQueue;
        synchronized (this.lock) {
            while (!var3.isEmpty() && var2 == null) {
                var2 = (Packet)var3.remove(0);
                this.queuedBytes = this.queuedBytes - (var2.getSize() + 1);
                if (this.isRedundant(var2, var1)) {
                    var2 = null;
                }
            }

            return var2;
        }
    }

    private boolean isRedundant(Packet var1, boolean var2) {
        if (!var1.targetsEntity()) {
            return false;
        }

        for (Packet var5 : var2 ? this.worldSendQueue : this.sendQueue) {
            if (var5.getPacketId() == var1.getPacketId()) {
                return var1.targetsSameEntity(var5);
            }
        }

        return false;
    }

    @Override
    public void wakeThreads() {
        if (this.readThread != null) {
            this.readThread.interrupt();
        }

        if (this.writeThread != null) {
            this.writeThread.interrupt();
        }
    }

    private boolean readPacket() {
        boolean var1 = false;

        try {
            Packet var2 = Packet.readPacket(this.logger, this.input, this.packetListener.method_1846(), this.socket);
            if (var2 != null) {
                if (var2 instanceof LoginKeyC2SPacket && !this.decryptingInput) {
                    if (this.packetListener.method_1846()) {
                        this.field_2339 = ((LoginKeyC2SPacket)var2).method_1935(this.key);
                    }

                    this.decryptInput();
                }

                READ_BYTES_BY_ID[var2.getPacketId()] += var2.getSize() + 1;
                if (!this.disconnecting) {
                    if (var2.canApplyAsync() && this.packetListener.method_1918()) {
                        this.ticksWithoutPackets = 0;
                        var2.apply(this.packetListener);
                    } else {
                        this.field_6693.add(var2);
                    }
                }

                var1 = true;
            } else {
                this.disconnect("disconnect.endOfStream");
            }

            return var1;
        } catch (Exception var3) {
            if (!this.ignoreExceptions) {
                this.exceptionCaught(var3);
            }

            return false;
        }
    }

    private void exceptionCaught(Exception var1) {
        var1.printStackTrace();
        this.disconnect("disconnect.genericReason", "Internal exception: " + var1.toString());
    }

    @Override
    public void disconnect(String var1, Object... var2) {
        if (this.open) {
            this.ignoreExceptions = true;
            this.disconnectReason = var1;
            this.args = var2;
            this.open = false;
            new ShutdownThread(this).start();

            try {
                this.input.close();
            } catch (Throwable var6) {
            }

            try {
                this.output.close();
            } catch (Throwable var5) {
            }

            try {
                this.socket.close();
            } catch (Throwable var4) {
            }

            this.input = null;
            this.output = null;
            this.socket = null;
        }
    }

    @Override
    public void applyQueuedPackets() {
        if (this.queuedBytes > 2097152) {
            this.disconnect("disconnect.overflow");
        }

        if (this.field_6693.isEmpty()) {
            if (this.ticksWithoutPackets++ == 1200) {
                this.disconnect("disconnect.timeout");
            }
        } else {
            this.ticksWithoutPackets = 0;
        }

        int var1 = 1000;

        while (!this.field_6693.isEmpty() && var1-- >= 0) {
            Packet var2 = (Packet)this.field_6693.remove(0);
            var2.apply(this.packetListener);
        }

        this.wakeThreads();
        if (this.ignoreExceptions && this.field_6693.isEmpty()) {
            this.packetListener.onDisconnected(this.disconnectReason, this.args);
        }
    }

    @Override
    public SocketAddress getAddress() {
        return this.address;
    }

    @Override
    public void scheduleDisconnect() {
        if (!this.disconnecting) {
            this.wakeThreads();
            this.disconnecting = true;
            this.readThread.interrupt();
            new DisconnectThread(this).start();
        }
    }

    private void decryptInput() {
        this.decryptingInput = true;
        InputStream var1 = this.socket.getInputStream();
        this.input = new DataInputStream(NetworkEncryptionUtils.method_2287(this.field_2339, var1));
    }

    private void encryptOutput() {
        this.output.flush();
        this.encryptingOutput = true;
        BufferedOutputStream var1 = new BufferedOutputStream(NetworkEncryptionUtils.method_2288(this.field_2339, this.socket.getOutputStream()), 5120);
        this.output = new DataOutputStream(var1);
    }

    @Override
    public int getQueuedWorldUpdates() {
        return this.worldSendQueue.size();
    }

    public Socket getSocket() {
        return this.socket;
    }
}

