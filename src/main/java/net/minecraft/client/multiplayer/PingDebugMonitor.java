package net.minecraft.client.multiplayer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.network.protocol.status.ClientboundPongResponsePacket;
import net.minecraft.network.protocol.status.ServerboundPingRequestPacket;
import net.minecraft.util.SampleLogger;

@Environment(EnvType.CLIENT)
public class PingDebugMonitor {
    private final ClientPacketListener connection;
    private final SampleLogger delayTimer;

    public PingDebugMonitor(ClientPacketListener connection, SampleLogger delayTimer) {
        this.connection = connection;
        this.delayTimer = delayTimer;
    }

    public void tick() {
        this.connection.send(new ServerboundPingRequestPacket(Util.getMillis()));
    }

    public void onPongReceived(ClientboundPongResponsePacket packet) {
        this.delayTimer.logSample(Util.getMillis() - packet.getTime());
    }
}

