package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2668$class_5402;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.listener.ClientPlayPacketListener;

public class GameStateChangeS2CPacket implements Packet<ClientPlayPacketListener> {
    public static final class_2668$class_5402 field_25645 = new class_2668$class_5402(0);
    public static final class_2668$class_5402 field_25646 = new class_2668$class_5402(1);
    public static final class_2668$class_5402 field_25647 = new class_2668$class_5402(2);
    public static final class_2668$class_5402 field_25648 = new class_2668$class_5402(3);
    public static final class_2668$class_5402 field_25649 = new class_2668$class_5402(4);
    public static final class_2668$class_5402 field_25650 = new class_2668$class_5402(5);
    public static final class_2668$class_5402 field_25651 = new class_2668$class_5402(6);
    public static final class_2668$class_5402 field_25652 = new class_2668$class_5402(7);
    public static final class_2668$class_5402 field_25653 = new class_2668$class_5402(8);
    public static final class_2668$class_5402 field_25654 = new class_2668$class_5402(9);
    public static final class_2668$class_5402 field_25655 = new class_2668$class_5402(10);
    public static final class_2668$class_5402 field_25656 = new class_2668$class_5402(11);
    private class_2668$class_5402 reason;
    private float value;

    public GameStateChangeS2CPacket() {
    }

    public GameStateChangeS2CPacket(class_2668$class_5402 lvt1, float value) {
        this.reason = lvt1;
        this.value = value;
    }

    @Override
    public void read(PacketByteBuf buf) throws IOException {
        this.reason = (class_2668$class_5402)class_2668$class_5402.method_30004().get(buf.readUnsignedByte());
        this.value = buf.readFloat();
    }

    @Override
    public void write(PacketByteBuf buf) throws IOException {
        buf.writeByte(class_2668$class_5402.method_30005(this.reason));
        buf.writeFloat(this.value);
    }

    public void apply(ClientPlayPacketListener clientPlayPacketListener) {
        clientPlayPacketListener.onGameStateChange(this);
    }

    @Environment(EnvType.CLIENT)
    public class_2668$class_5402 getReason() {
        return this.reason;
    }

    @Environment(EnvType.CLIENT)
    public float getValue() {
        return this.value;
    }
}

