package net.minecraft.network.packet;

import com.google.common.collect.BiMap;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.handler.PacketHandler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class Packet {
    private static final Logger LOGGER = LogManager.getLogger();

    public static Packet create(BiMap var0, int var1) {
        try {
            Class var2 = (Class)var0.get(var1);
            return var2 == null ? null : (Packet)var2.newInstance();
        } catch (Exception var3) {
            LOGGER.error("Couldn't create packet " + var1, var3);
            return null;
        }
    }

    public static void writeByteArray(ByteBuf var0, byte[] var1) {
        var0.writeShort(var1.length);
        var0.writeBytes(var1);
    }

    public static byte[] readByteArray(ByteBuf var0) {
        short var1 = var0.readShort();
        if (var1 < 0) {
            throw new IOException("Key was smaller than nothing!  Weird key!");
        }

        byte[] var2 = new byte[var1];
        var0.readBytes(var2);
        return var2;
    }

    public abstract void read(PacketByteBuf packetByteBuf);

    public abstract void write(PacketByteBuf packetByteBuf);

    public abstract void handle(PacketHandler packetHandler);

    public boolean canBeHandledOffMainThread() {
        return false;
    }

    @Override
    public String toString() {
        return this.getClass().getSimpleName();
    }

    public String asString() {
        return "";
    }

    protected static byte[] getBytes(ByteBuf var0) {
        int var1 = var0.writerIndex();
        byte[] var2 = new byte[var1];
        var0.getBytes(0, var2);
        return var2;
    }
}

