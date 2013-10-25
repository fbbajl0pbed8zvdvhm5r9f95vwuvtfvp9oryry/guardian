package net.minecraft.client;

import com.mojang.authlib.GameProfile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.MultiplayerServerListPinger;
import net.minecraft.client.network.ServerInfo;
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
import org.apache.commons.lang3.ArrayUtils;

@Environment(EnvType.CLIENT)
class class_1849 implements ClientQueryPacketListener {
    private boolean field_7941;

    class_1849(MultiplayerServerListPinger var1, ServerInfo var2, ClientConnection var3) {
        this.field_7940 = var1;
        this.field_7938 = var2;
        this.field_7939 = var3;
        this.field_7941 = false;
    }

    @Override
    public void onResponse(QueryResponseS2CPacket var1) {
        ServerMetadata var2 = var1.getServerMetadata();
        if (var2.getDescription() != null) {
            this.field_7938.label = var2.getDescription().asFormattedString();
        } else {
            this.field_7938.label = "";
        }

        if (var2.method_8075() != null) {
            this.field_7938.version = var2.method_8075().method_8085();
            this.field_7938.protocolVersion = var2.method_8075().method_8086();
        } else {
            this.field_7938.version = "Old";
            this.field_7938.protocolVersion = 0;
        }

        if (var2.method_8074() != null) {
            this.field_7938.playerCountLabel = Formatting.GRAY
                + ""
                + var2.method_8074().method_8079()
                + ""
                + Formatting.DARK_GRAY
                + "/"
                + Formatting.GRAY
                + var2.method_8074().method_8077();
            if (ArrayUtils.isNotEmpty(var2.method_8074().method_8080())) {
                StringBuilder var3 = new StringBuilder();

                for (GameProfile var7 : var2.method_8074().method_8080()) {
                    if (var3.length() > 0) {
                        var3.append("\n");
                    }

                    var3.append(var7.getName());
                }

                if (var2.method_8074().method_8080().length < var2.method_8074().method_8079()) {
                    if (var3.length() > 0) {
                        var3.append("\n");
                    }

                    var3.append("... and ").append(var2.method_8074().method_8079() - var2.method_8074().method_8080().length).append(" more ...");
                }

                this.field_7938.playerListSummary = var3.toString();
            }
        } else {
            this.field_7938.playerCountLabel = Formatting.DARK_GRAY + "???";
        }

        if (var2.getFavicon() != null) {
            String var8 = var2.getFavicon();
            if (var8.startsWith("data:image/png;base64,")) {
                this.field_7938.setIcon(var8.substring("data:image/png;base64,".length()));
            } else {
                MultiplayerServerListPinger.method_6859().error("Invalid server icon (unknown format)");
            }
        } else {
            this.field_7938.setIcon(null);
        }

        this.field_7939.send(new QueryPingC2SPacket(MinecraftClient.getTime()));
        this.field_7941 = true;
    }

    @Override
    public void onPong(QueryPongS2CPacket var1) {
        long var2 = var1.method_8065();
        long var4 = MinecraftClient.getTime();
        this.field_7938.ping = var4 - var2;
        this.field_7939.disconnect(new LiteralText("Finished"));
    }

    @Override
    public void onDisconnected(Text var1) {
        if (!this.field_7941) {
            MultiplayerServerListPinger.method_6859().error("Can't ping " + this.field_7938.address + ": " + var1.asUnformattedString());
            this.field_7938.label = Formatting.DARK_RED + "Can't connect to server.";
            this.field_7938.playerCountLabel = "";
            MultiplayerServerListPinger.method_6856(this.field_7940, this.field_7938);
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

