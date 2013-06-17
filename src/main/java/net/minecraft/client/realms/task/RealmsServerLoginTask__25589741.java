package net.minecraft.client.realms.task;

import java.net.ConnectException;
import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.menu.ServerDisconnectedScreen;
import net.minecraft.client.network.handler.ClientNetworkHandler;
import net.minecraft.locale.Language;
import net.minecraft.network.packet.HandshakePacket;

@Environment(EnvType.CLIENT)
class RealmsServerLoginTask__25589741 extends Thread {
    RealmsServerLoginTask__25589741(RealmsServerLoginTask var1, String var2, int var3) {
        this.realmsServerLoginTask = var1;
        this.serverAddress = var2;
        this.serverPort = var3;
    }

    @Override
    public void run() {
        try {
            RealmsServerLoginTask.setConnection(
                this.realmsServerLoginTask,
                new ClientNetworkHandler(
                    this.realmsServerLoginTask.getMinecraft(), this.serverAddress, this.serverPort, RealmsServerLoginTask.getScreen(this.realmsServerLoginTask)
                )
            );
            if (this.realmsServerLoginTask.isCancelled()) {
                return;
            }

            this.realmsServerLoginTask.setTitle(Language.getInstance().translate("mco.connect.authorizing"));
            RealmsServerLoginTask.getConnection(this.realmsServerLoginTask)
                .sendPacket(new HandshakePacket(71, this.realmsServerLoginTask.getMinecraft().getSession().getUsername(), this.serverAddress, this.serverPort));
        } catch (UnknownHostException var2) {
            if (this.realmsServerLoginTask.isCancelled()) {
                return;
            }

            this.realmsServerLoginTask
                .getMinecraft()
                .openScreen(
                    new ServerDisconnectedScreen(
                        RealmsServerLoginTask.getScreen(this.realmsServerLoginTask),
                        "connect.failed",
                        "disconnect.genericReason",
                        "Unknown host '" + this.serverAddress + "'"
                    )
                );
        } catch (ConnectException var3) {
            if (this.realmsServerLoginTask.isCancelled()) {
                return;
            }

            this.realmsServerLoginTask
                .getMinecraft()
                .openScreen(
                    new ServerDisconnectedScreen(
                        RealmsServerLoginTask.getScreen(this.realmsServerLoginTask), "connect.failed", "disconnect.genericReason", var3.getMessage()
                    )
                );
        } catch (Exception var4) {
            if (this.realmsServerLoginTask.isCancelled()) {
                return;
            }

            var4.printStackTrace();
            this.realmsServerLoginTask
                .getMinecraft()
                .openScreen(
                    new ServerDisconnectedScreen(
                        RealmsServerLoginTask.getScreen(this.realmsServerLoginTask), "connect.failed", "disconnect.genericReason", var4.toString()
                    )
                );
        }
    }
}

