package net.minecraft.network.protocol.game;

import java.util.EnumSet;
import java.util.Set;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundPlayerPositionPacket implements Packet<ClientGamePacketListener> {
    private final double x;
    private final double y;
    private final double z;
    private final float yRot;
    private final float xRot;
    private final Set<ClientboundPlayerPositionPacket.RelativeArgument> relativeArguments;
    private final int id;
    private final boolean dismountVehicle;

    public ClientboundPlayerPositionPacket(
        double x,
        double y,
        double z,
        float yRot,
        float xRot,
        Set<ClientboundPlayerPositionPacket.RelativeArgument> relativeArguments,
        int id,
        boolean dismountVehicle
    ) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yRot = yRot;
        this.xRot = xRot;
        this.relativeArguments = relativeArguments;
        this.id = id;
        this.dismountVehicle = dismountVehicle;
    }

    public ClientboundPlayerPositionPacket(FriendlyByteBuf buffer) {
        this.x = buffer.readDouble();
        this.y = buffer.readDouble();
        this.z = buffer.readDouble();
        this.yRot = buffer.readFloat();
        this.xRot = buffer.readFloat();
        this.relativeArguments = ClientboundPlayerPositionPacket.RelativeArgument.unpack(buffer.readUnsignedByte());
        this.id = buffer.readVarInt();
        this.dismountVehicle = buffer.readBoolean();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeDouble(this.x);
        buffer.writeDouble(this.y);
        buffer.writeDouble(this.z);
        buffer.writeFloat(this.yRot);
        buffer.writeFloat(this.xRot);
        buffer.writeByte(ClientboundPlayerPositionPacket.RelativeArgument.pack(this.relativeArguments));
        buffer.writeVarInt(this.id);
        buffer.writeBoolean(this.dismountVehicle);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleMovePlayer(this);
    }

    public double getX() {
        return this.x;
    }

    public double getY() {
        return this.y;
    }

    public double getZ() {
        return this.z;
    }

    public float getYRot() {
        return this.yRot;
    }

    public float getXRot() {
        return this.xRot;
    }

    public int getId() {
        return this.id;
    }

    public boolean requestDismountVehicle() {
        return this.dismountVehicle;
    }

    /**
     * Returns a set of which fields are relative. Items in this set indicate that the value is a relative change applied to the player's position, rather than an exact value.
     */
    public Set<ClientboundPlayerPositionPacket.RelativeArgument> getRelativeArguments() {
        return this.relativeArguments;
    }

    public enum RelativeArgument {
        X(0),
        Y(1),
        Z(2),
        Y_ROT(3),
        X_ROT(4);

        public static final Set<ClientboundPlayerPositionPacket.RelativeArgument> ALL = Set.of(values());
        public static final Set<ClientboundPlayerPositionPacket.RelativeArgument> ROTATION = Set.of(X_ROT, Y_ROT);
        private final int bit;

        RelativeArgument(int bit) {
            this.bit = bit;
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

