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
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import javax.crypto.SecretKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.encryption.EncryptionUtils;
import net.minecraft.network.packet.ClientReplyPacket;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.MinecraftServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RemoteConnection implements Connection {
    private static final AtomicInteger DISCONNECT_THREAD_COUNTER = new AtomicInteger(0);
    private static final Logger LOGGER = LogManager.getLogger();
    public static AtomicInteger READ_THREAD_COUNTER = new AtomicInteger();
    public static AtomicInteger WRITE_THREAD_COUNTER = new AtomicInteger();
    private final Object lock = new Object();
    private Socket socket;
    private final SocketAddress address;
    private volatile DataInputStream input;
    private volatile DataOutputStream output;
    private volatile boolean open = true;
    private volatile boolean disconnected;
    private Queue readQueue = new ConcurrentLinkedQueue();
    private List sendQueue = Collections.synchronizedList(new ArrayList());
    private List delayedSendQueue = Collections.synchronizedList(new ArrayList());
    private PacketHandler listener;
    private boolean closed;
    private Thread writer;
    private Thread reader;
    private String disconnectReason = "";
    private Object[] disconnectReasonArgs;
    private int timeout;
    private int sendQueueSize;
    public static int[] TOTAL_READ_SIZE = new int[256];
    public static int[] TOTAL_SEND_SIZE = new int[256];
    public int lag;
    boolean inputDecrypted;
    boolean outputEncrypted;
    private SecretKey secretKey;
    private PrivateKey privateKey;
    private int delay = 50;

    @Environment(EnvType.CLIENT)
    public RemoteConnection(Socket var1, String var2, PacketHandler var3) {
        this(var1, var2, var3, null);
    }

    public RemoteConnection(Socket var1, String var2, PacketHandler var3, PrivateKey var4) {
        this.privateKey = var4;
        this.socket = var1;
        this.address = var1.getRemoteSocketAddress();
        this.listener = var3;

        try {
            var1.setSoTimeout(30000);
            var1.setTrafficClass(24);
        } catch (SocketException var6) {
            System.err.println(var6.getMessage());
        }

        this.input = new DataInputStream(var1.getInputStream());
        this.output = new DataOutputStream(new BufferedOutputStream(var1.getOutputStream(), 5120));
        this.reader = new RemoteConnection__99036743(this, var2 + " read thread");
        this.writer = new RemoteConnection__62556030(this, var2 + " write thread");
        this.reader.start();
        this.writer.start();
    }

    @Override
    public void setListener(PacketHandler var1) {
        this.listener = var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void stop() {
        this.interrupt();
        this.writer = null;
        this.reader = null;
    }

    @Override
    public void send(Packet var1) {
        if (!this.closed) {
            synchronized (this.lock) {
                this.sendQueueSize = this.sendQueueSize + var1.getSize() + 1;
                this.sendQueue.add(var1);
            }
        }
    }

    private boolean write() {
        boolean var1 = false;

        try {
            if (this.lag == 0 || !this.sendQueue.isEmpty() && MinecraftServer.getTimeMillis() - ((Packet)this.sendQueue.get(0)).creationTime >= this.lag) {
                Packet var2 = this.pollSendQueue(false);
                if (var2 != null) {
                    Packet.serialize(var2, this.output);
                    if (var2 instanceof ClientReplyPacket && !this.outputEncrypted) {
                        if (!this.listener.isServer()) {
                            this.secretKey = ((ClientReplyPacket)var2).getSecretKey();
                        }

                        this.encryptOutput();
                    }

                    TOTAL_SEND_SIZE[var2.getId()] += var2.getSize() + 1;
                    var1 = true;
                }
            }

            if (this.delay-- <= 0
                && (
                    this.lag == 0
                        || !this.delayedSendQueue.isEmpty()
                            && MinecraftServer.getTimeMillis() - ((Packet)this.delayedSendQueue.get(0)).creationTime >= this.lag
                )) {
                Packet var4 = this.pollSendQueue(true);
                if (var4 != null) {
                    Packet.serialize(var4, this.output);
                    TOTAL_SEND_SIZE[var4.getId()] += var4.getSize() + 1;
                    this.delay = 0;
                    var1 = true;
                }
            }

            return var1;
        } catch (Exception var3) {
            if (!this.disconnected) {
                this.handleException(var3);
            }

            return false;
        }
    }

    private Packet pollSendQueue(boolean var1) {
        Packet var2 = null;
        List var3 = var1 ? this.delayedSendQueue : this.sendQueue;
        synchronized (this.lock) {
            while (!var3.isEmpty() && var2 == null) {
                var2 = (Packet)var3.remove(0);
                this.sendQueueSize = this.sendQueueSize - (var2.getSize() + 1);
                if (this.shouldDiscard(var2, var1)) {
                    var2 = null;
                }
            }

            return var2;
        }
    }

    private boolean shouldDiscard(Packet var1, boolean var2) {
        if (!var1.checkForDuplicates()) {
            return false;
        }

        for (Packet var5 : var2 ? this.delayedSendQueue : this.sendQueue) {
            if (var5.getId() == var1.getId()) {
                return var1.is(var5);
            }
        }

        return false;
    }

    @Override
    public void interrupt() {
        if (this.reader != null) {
            this.reader.interrupt();
        }

        if (this.writer != null) {
            this.writer.interrupt();
        }
    }

    private boolean read() {
        boolean var1 = false;

        try {
            Packet var2 = Packet.deserialize(this.input, this.listener.isServer(), this.socket);
            if (var2 != null) {
                if (var2 instanceof ClientReplyPacket && !this.inputDecrypted) {
                    if (this.listener.isServer()) {
                        this.secretKey = ((ClientReplyPacket)var2).getSecretKey(this.privateKey);
                    }

                    this.decryptInput();
                }

                TOTAL_READ_SIZE[var2.getId()] += var2.getSize() + 1;
                if (!this.closed) {
                    if (var2.canBeHandledOffMainThread() && this.listener.canRunOffMainThread()) {
                        this.timeout = 0;
                        var2.handle(this.listener);
                    } else {
                        this.readQueue.add(var2);
                    }
                }

                var1 = true;
            } else {
                this.disconnect("disconnect.endOfStream");
            }

            return var1;
        } catch (Exception var3) {
            if (!this.disconnected) {
                this.handleException(var3);
            }

            return false;
        }
    }

    private void handleException(Exception var1) {
        LOGGER.error("Exception on tcp connection", var1);
        this.disconnect("disconnect.genericReason", "Internal exception: " + var1.toString());
    }

    @Override
    public void disconnect(String var1, Object... var2) {
        if (this.open) {
            this.disconnected = true;
            this.disconnectReason = var1;
            this.disconnectReasonArgs = var2;
            this.open = false;
            new RemoteConnection__42766668(this, "TCP Shutdown Thread #" + DISCONNECT_THREAD_COUNTER.incrementAndGet()).start();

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
    public void tick() {
        if (this.sendQueueSize > 2097152) {
            this.disconnect("disconnect.overflow");
        }

        if (this.readQueue.isEmpty()) {
            if (this.timeout++ == 1200) {
                this.disconnect("disconnect.timeout");
            }
        } else {
            this.timeout = 0;
        }

        int var1 = 1000;

        while (var1-- >= 0) {
            Packet var2 = (Packet)this.readQueue.poll();
            if (var2 != null && !this.listener.isDisconnected()) {
                var2.handle(this.listener);
            }
        }

        this.interrupt();
        if (this.disconnected && this.readQueue.isEmpty()) {
            this.listener.onDisconnect(this.disconnectReason, this.disconnectReasonArgs);
        }
    }

    @Override
    public SocketAddress getAddress() {
        return this.address;
    }

    @Override
    public void close() {
        if (!this.closed) {
            this.interrupt();
            this.closed = true;
            this.reader.interrupt();
            new RemoteConnection__52522387(this, "TCP Quitter #" + DISCONNECT_THREAD_COUNTER.incrementAndGet()).start();
        }
    }

    private void decryptInput() {
        this.inputDecrypted = true;
        InputStream var1 = this.socket.getInputStream();
        this.input = new DataInputStream(EncryptionUtils.decrypt(this.secretKey, var1));
    }

    private void encryptOutput() {
        this.output.flush();
        this.outputEncrypted = true;
        BufferedOutputStream var1 = new BufferedOutputStream(EncryptionUtils.encrypt(this.secretKey, this.socket.getOutputStream()), 5120);
        this.output = new DataOutputStream(var1);
    }

    @Override
    public int getBlockDataSendQueueSize() {
        return this.delayedSendQueue.size();
    }

    public Socket getSocket() {
        return this.socket;
    }
}

