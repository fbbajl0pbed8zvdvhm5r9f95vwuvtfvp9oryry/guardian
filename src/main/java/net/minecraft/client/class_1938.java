package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkState;
import net.minecraft.network.listener.ClientQueryPacketListener;
import net.minecraft.network.packet.c2s.query.QueryPingC2SPacket;
import net.minecraft.network.packet.s2c.query.QueryPongS2CPacket;
import net.minecraft.network.packet.s2c.query.QueryResponseS2CPacket;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsServerStatusPinger;
import net.minecraft.realms.ServerPing;
import net.minecraft.server.ServerMetadata;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class class_1938 implements ClientQueryPacketListener {
    private boolean field_8369;

    public class_1938(RealmsServerStatusPinger var1, ServerPing var2, ClientConnection var3, String var4) {
        this.field_8368 = var1;
        this.field_8365 = var2;
        this.field_8366 = var3;
        this.field_8367 = var4;
        this.field_8369 = false;
    }

    @Override
    public void onResponse(QueryResponseS2CPacket var1) {
        ServerMetadata var2 = var1.getServerMetadata();
        if (var2.method_8074() != null) {
            this.field_8365.nrOfPlayers = String.valueOf(var2.method_8074().method_8079());
        }

        this.field_8366.send(new QueryPingC2SPacket(Realms.currentTimeMillis()));
        this.field_8369 = true;
    }

    @Override
    public void onPong(QueryPongS2CPacket var1) {
        this.field_8366.disconnect(new LiteralText("Finished"));
    }

    @Override
    public void onDisconnected(Text var1) {
        if (!this.field_8369) {
            RealmsServerStatusPinger.access$000().error("Can't ping " + this.field_8367 + ": " + var1.asUnformattedString());
        }
    }

    @Override
    public void switchNetworkState(NetworkState var1, NetworkState var2) {
        if (var2 != NetworkState.STATUS) {
            throw new UnsupportedOperationException("Unexpected change in protocol to " + var2);
        }
    }

    @Override
    public void tick() {
    }
}

