package net.minecraft.network.protocol.login;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.SerializableUUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundGameProfilePacket implements Packet<ClientLoginPacketListener> {
    private final GameProfile gameProfile;

    public ClientboundGameProfilePacket(GameProfile gameProfile) {
        this.gameProfile = gameProfile;
    }

    public ClientboundGameProfilePacket(FriendlyByteBuf buffer) {
        int[] is = new int[4];

        for (int i = 0; i < is.length; i++) {
            is[i] = buffer.readInt();
        }

        UUID uUID = SerializableUUID.uuidFromIntArray(is);
        String string = buffer.readUtf(16);
        this.gameProfile = new GameProfile(uUID, string);
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        for (int i : SerializableUUID.uuidToIntArray(this.gameProfile.getId())) {
            buffer.writeInt(i);
        }

        buffer.writeUtf(this.gameProfile.getName());
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientLoginPacketListener handler) {
        handler.handleGameProfile(this);
    }

    public GameProfile getGameProfile() {
        return this.gameProfile;
    }
}

