package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ServerboundPlayerInputPacket implements Packet<ServerGamePacketListener> {
    /**
     * Positive for left strafe, negative for right
     */
    private float xxa;
    private float zza;
    private boolean isJumping;
    private boolean isShiftKeyDown;

    public ServerboundPlayerInputPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ServerboundPlayerInputPacket(float xxa, float zza, boolean isJumping, boolean isShiftKeyDown) {
        this.xxa = xxa;
        this.zza = zza;
        this.isJumping = isJumping;
        this.isShiftKeyDown = isShiftKeyDown;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.xxa = friendlyByteBuf.readFloat();
        this.zza = friendlyByteBuf.readFloat();
        byte b = friendlyByteBuf.readByte();
        this.isJumping = (b & 1) > 0;
        this.isShiftKeyDown = (b & 2) > 0;
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeFloat(this.xxa);
        buffer.writeFloat(this.zza);
        byte b = 0;
        if (this.isJumping) {
            b = (byte)(b | 1);
        }

        if (this.isShiftKeyDown) {
            b = (byte)(b | 2);
        }

        buffer.writeByte(b);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerGamePacketListener handler) {
        handler.handlePlayerInput(this);
    }

    public float getXxa() {
        return this.xxa;
    }

    public float getZza() {
        return this.zza;
    }

    public boolean isJumping() {
        return this.isJumping;
    }

    public boolean isShiftKeyDown() {
        return this.isShiftKeyDown;
    }
}

