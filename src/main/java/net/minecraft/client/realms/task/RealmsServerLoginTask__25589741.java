package net.minecraft.client.realms.task;

import java.net.InetAddress;
import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.menu.ServerDisconnectedScreen;
import net.minecraft.client.network.handler.ClientLoginNetworkHandler;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.Connection;
import net.minecraft.network.NetworkProtocol;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.login.HelloC2SPacket;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
class RealmsServerLoginTask__25589741 extends Thread {
    RealmsServerLoginTask__25589741(RealmsServerLoginTask var1, String var2, String var3, int var4) {
        super(var2);
        this.realmsServerLoginTask = var1;
        this.serverAddress = var3;
        this.serverPort = var4;
    }

    @Override
    public void run() {
        try {
            if (this.realmsServerLoginTask.isCancelled()) {
                return;
            }

            RealmsServerLoginTask.setConnection(this.realmsServerLoginTask, Connection.connect(InetAddress.getByName(this.serverAddress), this.serverPort));
            if (this.realmsServerLoginTask.isCancelled()) {
                return;
            }

            RealmsServerLoginTask.getConnection(this.realmsServerLoginTask)
                .setListener(
                    new ClientLoginNetworkHandler(
                        RealmsServerLoginTask.getConnection(this.realmsServerLoginTask),
                        this.realmsServerLoginTask.getMinecraft(),
                        RealmsServerLoginTask.getScreen(this.realmsServerLoginTask)
                    )
                );
            if (this.realmsServerLoginTask.isCancelled()) {
                return;
            }

            RealmsServerLoginTask.getConnection(this.realmsServerLoginTask)
                .send(new HandshakeC2SPacket(2, this.serverAddress, this.serverPort, NetworkProtocol.LOGIN));
            if (this.realmsServerLoginTask.isCancelled()) {
                return;
            }

            RealmsServerLoginTask.getConnection(this.realmsServerLoginTask)
                .send(new HelloC2SPacket(this.realmsServerLoginTask.getMinecraft().getSession().getProfile()));
            this.realmsServerLoginTask.setTitle(I18n.translate("mco.connect.authorizing"));
        } catch (UnknownHostException var2) {
            if (this.realmsServerLoginTask.isCancelled()) {
                return;
            }

            RealmsServerLoginTask.getLogger().error("Couldn't connect to world", var2);
            this.realmsServerLoginTask
                .getMinecraft()
                .openScreen(
                    new ServerDisconnectedScreen(
                        RealmsServerLoginTask.getScreen(this.realmsServerLoginTask),
                        "connect.failed",
                        new TranslatableText("disconnect.genericReason", "Unknown host '" + this.serverAddress + "'")
                    )
                );
        } catch (Exception var3) {
            if (this.realmsServerLoginTask.isCancelled()) {
                return;
            }

            RealmsServerLoginTask.getLogger().error("Couldn't connect to world", var3);
            this.realmsServerLoginTask
                .getMinecraft()
                .openScreen(
                    new ServerDisconnectedScreen(
                        RealmsServerLoginTask.getScreen(this.realmsServerLoginTask),
                        "connect.failed",
                        new TranslatableText("disconnect.genericReason", var3.toString())
                    )
                );
        }
    }
}

