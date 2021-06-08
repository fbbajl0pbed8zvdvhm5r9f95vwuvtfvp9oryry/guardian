package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.level.gameevent.vibrations.VibrationPath;

public class ClientboundAddVibrationSignalPacket implements Packet<ClientGamePacketListener> {
    private final VibrationPath vibrationPath;

    public ClientboundAddVibrationSignalPacket(VibrationPath vibrationPath) {
        this.vibrationPath = vibrationPath;
    }

    public ClientboundAddVibrationSignalPacket(FriendlyByteBuf buffer) {
        this.vibrationPath = VibrationPath.read(buffer);
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        VibrationPath.write(buffer, this.vibrationPath);
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleAddVibrationSignal(this);
    }

    public VibrationPath getVibrationPath() {
        return this.vibrationPath;
    }
}

