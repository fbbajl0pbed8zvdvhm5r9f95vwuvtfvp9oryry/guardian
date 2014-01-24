package net.minecraft.client.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.handler.ClientQueryPacketHandler;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.network.Connection;
import net.minecraft.network.NetworkProtocol;
import net.minecraft.network.packet.c2s.query.PingC2SPacket;
import net.minecraft.network.packet.s2c.query.PingS2CPacket;
import net.minecraft.network.packet.s2c.query.ServerStatusS2CPacket;
import net.minecraft.server.ServerStatus;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
class RealmsServerPinger__84230035 implements ClientQueryPacketHandler {
    private boolean hasResponded;

    RealmsServerPinger__84230035(RealmsServerPinger var1, RealmsServer var2, Connection var3) {
        this.pinger = var1;
        this.server = var2;
        this.connection = var3;
        this.hasResponded = false;
    }

    @Override
    public void handleServerStatus(ServerStatusS2CPacket var1) {
        ServerStatus var2 = var1.getServerStatus();
        if (var2.getPlayers() != null) {
            this.server.playerCount = Formatting.GRAY + "" + var2.getPlayers().getOnline();
        }

        this.connection.send(new PingC2SPacket(Minecraft.getTime()));
        this.hasResponded = true;
    }

    @Override
    public void handlePing(PingS2CPacket var1) {
        this.connection.disconnect(new LiteralText("Finished"));
    }

    @Override
    public void onDisconnect(Text var1) {
        if (!this.hasResponded) {
            RealmsServerPinger.m_77212328().error("Can't ping " + this.server.ip + ": " + var1.getString());
        }
    }

    @Override
    public void changeProtocol(NetworkProtocol var1, NetworkProtocol var2) {
        if (var2 != NetworkProtocol.STATUS) {
            throw new UnsupportedOperationException("Unexpected change in protocol to " + var2);
        }
    }

    @Override
    public void tick() {
    }
}

