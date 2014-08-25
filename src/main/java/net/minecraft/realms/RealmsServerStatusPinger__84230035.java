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
public class RealmsServerStatusPinger__84230035 implements ClientQueryPacketHandler {
    private boolean f_45313585;

    public RealmsServerStatusPinger__84230035(RealmsServerStatusPinger var1, RealmsServerPing var2, Connection var3, String var4) {
        this.f_79613866 = var1;
        this.f_27564752 = var2;
        this.f_54604018 = var3;
        this.f_67916075 = var4;
        this.f_45313585 = false;
    }

    @Override
    public void handleServerStatus(ServerStatusS2CPacket var1) {
        ServerStatus var2 = var1.getServerStatus();
        if (var2.getPlayers() != null) {
            this.f_27564752.f_54108787 = String.valueOf(var2.getPlayers().getOnline());
        }

        this.f_54604018.send(new PingC2SPacket(Realms.getTime()));
        this.f_45313585 = true;
    }

    @Override
    public void handlePing(PingS2CPacket var1) {
        this.f_54604018.disconnect(new LiteralText("Finished"));
    }

    @Override
    public void onDisconnect(Text var1) {
        if (!this.f_45313585) {
            RealmsServerStatusPinger.m_77212328().error("Can't ping " + this.f_67916075 + ": " + var1.getString());
        }
    }
}

