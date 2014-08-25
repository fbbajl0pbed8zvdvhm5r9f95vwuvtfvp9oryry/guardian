package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientQueryPacketHandler;
import net.minecraft.network.Connection;
import net.minecraft.network.packet.c2s.query.PingC2SPacket;
import net.minecraft.network.packet.s2c.query.PingS2CPacket;
import net.minecraft.network.packet.s2c.query.ServerStatusS2CPacket;
import net.minecraft.server.ServerStatus;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class RealmsServerStatusPinger__3352951 implements ClientQueryPacketHandler {
    private boolean f_8915524;

    public RealmsServerStatusPinger__3352951(RealmsServerStatusPinger var1, RealmsServerPing var2, Connection var3, String var4) {
        this.f_2305980 = var1;
        this.f_5560157 = var2;
        this.f_0931902 = var3;
        this.f_5021670 = var4;
        this.f_8915524 = false;
    }

    @Override
    public void handleServerStatus(ServerStatusS2CPacket var1) {
        ServerStatus var2 = var1.getServerStatus();
        if (var2.getPlayers() != null) {
            this.f_5560157.nrOfPlayers = String.valueOf(var2.getPlayers().getOnline());
        }

        this.f_0931902.send(new PingC2SPacket(Realms.currentTimeMillis()));
        this.f_8915524 = true;
    }

    @Override
    public void handlePing(PingS2CPacket var1) {
        this.f_0931902.disconnect(new LiteralText("Finished"));
    }

    @Override
    public void onDisconnect(Text var1) {
        if (!this.f_8915524) {
            RealmsServerStatusPinger.access$000().error("Can't ping " + this.f_5021670 + ": " + var1.getString());
        }
    }
}

