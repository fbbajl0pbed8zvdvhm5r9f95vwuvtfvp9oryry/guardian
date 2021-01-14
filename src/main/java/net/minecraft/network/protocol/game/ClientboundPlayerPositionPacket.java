package net.minecraft.network.protocol.game;

import java.io.IOException;
import java.util.EnumSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundPlayerPositionPacket implements Packet<ClientGamePacketListener> {
    private double x;
    private double y;
    private double z;
    private float yRot;
    private float xRot;
    private Set<ClientboundPlayerPositionPacket.RelativeArgument> relativeArguments;
    private int id;

    public ClientboundPlayerPositionPacket() {
    }

    public ClientboundPlayerPositionPacket(double d, double e, double f, float g, float h, Set<ClientboundPlayerPositionPacket.RelativeArgument> set, int i) {
        this.x = d;
        this.y = e;
        this.z = f;
        this.yRot = g;
        this.xRot = h;
        this.relativeArguments = set;
        this.id = i;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.x = friendlyByteBuf.readDouble();
        this.y = friendlyByteBuf.readDouble();
        this.z = friendlyByteBuf.readDouble();
        this.yRot = friendlyByteBuf.readFloat();
        this.xRot = friendlyByteBuf.readFloat();
        this.relativeArguments = ClientboundPlayerPositionPacket.RelativeArgument.unpack(friendlyByteBuf.readUnsignedByte());
        this.id = friendlyByteBuf.readVarInt();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeDouble(this.x);
        buffer.writeDouble(this.y);
        buffer.writeDouble(this.z);
        buffer.writeFloat(this.yRot);
        buffer.writeFloat(this.xRot);
        buffer.writeByte(ClientboundPlayerPositionPacket.RelativeArgument.pack(this.relativeArguments));
        buffer.writeVarInt(this.id);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleMovePlayer(this);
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
    public float getYRot() {
        return this.yRot;
    }

    @Environment(EnvType.CLIENT)
    public float getXRot() {
        return this.xRot;
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    /**
     * Returns a set of which fields are relative. Items in this set indicate that the value is a relative change applied to the player's position, rather than an exact value.
     */
    @Environment(EnvType.CLIENT)
    public Set<ClientboundPlayerPositionPacket.RelativeArgument> getRelativeArguments() {
        return this.relativeArguments;
    }

    public enum RelativeArgument {
        X(0),
        Y(1),
        Z(2),
        Y_ROT(3),
        X_ROT(4);

        private final int bit;

        RelativeArgument(int i) {
            this.bit = i;
        }

        private int getMask() {
            return 1 << this.bit;
        }

        /**
         * Checks if this flag is set within the given set of flags.
         */
        private boolean isSet(int flags) {
            return (flags & this.getMask()) == this.getMask();
        }

        public static Set<ClientboundPlayerPositionPacket.RelativeArgument> unpack(int flags) {
            Set<ClientboundPlayerPositionPacket.RelativeArgument> set = EnumSet.noneOf(ClientboundPlayerPositionPacket.RelativeArgument.class);

            for (ClientboundPlayerPositionPacket.RelativeArgument relativeArgument : values()) {
                if (relativeArgument.isSet(flags)) {
                    set.add(relativeArgument);
                }
            }

            return set;
        }

        public static int pack(Set<ClientboundPlayerPositionPacket.RelativeArgument> flags) {
            int i = 0;

            for (ClientboundPlayerPositionPacket.RelativeArgument relativeArgument : flags) {
                i |= relativeArgument.getMask();
            }

            return i;
        }
    }
}

