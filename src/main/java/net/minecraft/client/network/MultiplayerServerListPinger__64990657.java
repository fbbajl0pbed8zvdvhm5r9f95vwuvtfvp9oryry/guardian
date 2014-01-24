package net.minecraft.client.network;

import com.mojang.authlib.GameProfile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.handler.ClientQueryPacketHandler;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.network.Connection;
import net.minecraft.network.NetworkProtocol;
import net.minecraft.network.packet.c2s.query.PingC2SPacket;
import net.minecraft.network.packet.s2c.query.PingS2CPacket;
import net.minecraft.network.packet.s2c.query.ServerStatusS2CPacket;
import net.minecraft.server.ServerStatus;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import org.apache.commons.lang3.ArrayUtils;

@Environment(EnvType.CLIENT)
class MultiplayerServerListPinger__64990657 implements ClientQueryPacketHandler {
    private boolean success;

    MultiplayerServerListPinger__64990657(MultiplayerServerListPinger var1, ServerListEntry var2, Connection var3) {
        this.pinger = var1;
        this.server = var2;
        this.connection = var3;
        this.success = false;
    }

    @Override
    public void handleServerStatus(ServerStatusS2CPacket var1) {
        ServerStatus var2 = var1.getServerStatus();
        if (var2.getDescription() != null) {
            this.server.motd = var2.getDescription().getFormattedString();
        } else {
            this.server.motd = "";
        }

        if (var2.getVersion() != null) {
            this.server.version = var2.getVersion().getName();
            this.server.protocol = var2.getVersion().getProtocol();
        } else {
            this.server.version = "Old";
            this.server.protocol = 0;
        }

        if (var2.getPlayers() != null) {
            this.server.status = Formatting.GRAY
                + ""
                + var2.getPlayers().getOnline()
                + ""
                + Formatting.DARK_GRAY
                + "/"
                + Formatting.GRAY
                + var2.getPlayers().getMax();
            if (ArrayUtils.isNotEmpty(var2.getPlayers().get())) {
                StringBuilder var3 = new StringBuilder();

                for (GameProfile var7 : var2.getPlayers().get()) {
                    if (var3.length() > 0) {
                        var3.append("\n");
                    }

                    var3.append(var7.getName());
                }

                if (var2.getPlayers().get().length < var2.getPlayers().getOnline()) {
                    if (var3.length() > 0) {
                        var3.append("\n");
                    }

                    var3.append("... and ").append(var2.getPlayers().getOnline() - var2.getPlayers().get().length).append(" more ...");
                }

                this.server.onlinePlayers = var3.toString();
            }
        } else {
            this.server.status = Formatting.DARK_GRAY + "???";
        }

        if (var2.getFavicon() != null) {
            String var8 = var2.getFavicon();
            if (var8.startsWith("data:image/png;base64,")) {
                this.server.setIcon(var8.substring("data:image/png;base64,".length()));
            } else {
                MultiplayerServerListPinger.m_43875554().error("Invalid server icon (unknown format)");
            }
        } else {
            this.server.setIcon(null);
        }

        this.connection.send(new PingC2SPacket(Minecraft.getTime()));
        this.success = true;
    }

    @Override
    public void handlePing(PingS2CPacket var1) {
        long var2 = var1.getTime();
        long var4 = Minecraft.getTime();
        this.server.ping = var4 - var2;
        this.connection.disconnect(new LiteralText("Finished"));
    }

    @Override
    public void onDisconnect(Text var1) {
        if (!this.success) {
            MultiplayerServerListPinger.m_43875554().error("Can't ping " + this.server.ip + ": " + var1.getString());
            this.server.motd = Formatting.DARK_RED + "Can't connect to server.";
            this.server.status = "";
            MultiplayerServerListPinger.m_42868914(this.pinger, this.server);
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

