package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkState;
import net.minecraft.network.listener.ClientQueryPacketListener;
import net.minecraft.network.packet.c2s.query.QueryPingC2SPacket;
import net.minecraft.network.packet.s2c.query.QueryPongS2CPacket;
import net.minecraft.network.packet.s2c.query.QueryResponseS2CPacket;
import net.minecraft.server.ServerMetadata;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

@Environment(EnvType.CLIENT)
class class_1938 implements ClientQueryPacketListener {
    private boolean field_8369;

    class_1938(class_5045 var1, class_5067 var2, ClientConnection var3) {
        this.field_8368 = var1;
        this.field_8365 = var2;
        this.field_8366 = var3;
        this.field_8369 = false;
    }

    @Override
    public void onResponse(QueryResponseS2CPacket var1) {
        ServerMetadata var2 = var1.getServerMetadata();
        if (var2.method_8074() != null) {
            this.field_8365.field_22865 = Formatting.GRAY + "" + var2.method_8074().method_8079();
        }

        this.field_8366.send(new QueryPingC2SPacket(MinecraftClient.getTime()));
        this.field_8369 = true;
    }

    @Override
    public void onPong(QueryPongS2CPacket var1) {
        this.field_8366.disconnect(new LiteralText("Finished"));
    }

    @Override
    public void onDisconnected(Text var1) {
        if (!this.field_8369) {
            class_5045.method_22227().error("Can't ping " + this.field_8365.field_22857 + ": " + var1.asUnformattedString());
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

