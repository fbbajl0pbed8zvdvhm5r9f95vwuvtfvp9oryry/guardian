package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import java.util.EnumSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class PlayerMoveS2CPacket implements Packet<ClientPlayPacketHandler> {
    private double x;
    private double y;
    private double z;
    private float yaw;
    private float pitch;
    private Set<PlayerMoveS2CPacket.Argument> relativeArgs;
    private int teleportId;

    public PlayerMoveS2CPacket() {
    }

    public PlayerMoveS2CPacket(double d, double e, double f, float g, float h, Set<PlayerMoveS2CPacket.Argument> set, int i) {
        this.x = d;
        this.y = e;
        this.z = f;
        this.yaw = g;
        this.pitch = h;
        this.relativeArgs = set;
        this.teleportId = i;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.x = packetByteBuf.readDouble();
        this.y = packetByteBuf.readDouble();
        this.z = packetByteBuf.readDouble();
        this.yaw = packetByteBuf.readFloat();
        this.pitch = packetByteBuf.readFloat();
        this.relativeArgs = PlayerMoveS2CPacket.Argument.byFlags(packetByteBuf.readUnsignedByte());
        this.teleportId = packetByteBuf.readVarInt();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeDouble(this.x);
        packetByteBuf.writeDouble(this.y);
        packetByteBuf.writeDouble(this.z);
        packetByteBuf.writeFloat(this.yaw);
        packetByteBuf.writeFloat(this.pitch);
        packetByteBuf.writeByte(PlayerMoveS2CPacket.Argument.getFlags(this.relativeArgs));
        packetByteBuf.writeVarInt(this.teleportId);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handlePlayerMove(this);
    }

    @Environment(EnvType.CLIENT)
    public double getX() {
        return this.x;
    }

    @Environment(EnvType.CLIENT)
    public double getY() {
        return this.y;
    }

    @Environment(EnvType.CLIENT)
    public double getZ() {
        return this.z;
    }

    @Environment(EnvType.CLIENT)
    public float getYaw() {
        return this.yaw;
    }

    @Environment(EnvType.CLIENT)
    public float getPitch() {
        return this.pitch;
    }

    @Environment(EnvType.CLIENT)
    public int getTeleportId() {
        return this.teleportId;
    }

    @Environment(EnvType.CLIENT)
    public Set<PlayerMoveS2CPacket.Argument> getRelativeArgs() {
        return this.relativeArgs;
    }

    public enum Argument {
        X(0),
        Y(1),
        Z(2),
        YAW(3),
        PITCH(4);

        private final int index;

        Argument(int i) {
            this.index = i;
        }

        private int getFlag() {
            return 1 << this.index;
        }

        private boolean isSet(int i) {
            return (i & this.getFlag()) == this.getFlag();
        }

        public static Set<PlayerMoveS2CPacket.Argument> byFlags(int i) {
            Set<PlayerMoveS2CPacket.Argument> set = EnumSet.noneOf(PlayerMoveS2CPacket.Argument.class);

            for (PlayerMoveS2CPacket.Argument argument : values()) {
                if (argument.isSet(i)) {
                    set.add(argument);
                }
            }

            return set;
        }

        public static int getFlags(Set<PlayerMoveS2CPacket.Argument> set) {
            int i = 0;

            for (PlayerMoveS2CPacket.Argument argument : set) {
                i |= argument.getFlag();
            }

            return i;
        }
    }
}

