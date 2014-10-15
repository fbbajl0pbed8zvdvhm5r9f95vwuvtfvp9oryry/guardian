package net.minecraft;

import java.net.InetAddress;
import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.network.ClientLoginNetworkHandler;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkState;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.login.LoginHelloC2SPacket;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
class class_4739 extends Thread {
    class_4739(ConnectScreen var1, String var2, String var3, int var4) {
        super(var2);
        this.field_7758 = var1;
        this.field_7756 = var3;
        this.field_7757 = var4;
    }

    @Override
    public void run() {
        InetAddress var1 = null;

        try {
            if (ConnectScreen.method_1210(this.field_7758)) {
                return;
            }

            var1 = InetAddress.getByName(this.field_7756);
            ConnectScreen.method_1208(
                this.field_7758, ClientConnection.connect(var1, this.field_7757, this.field_7758.client.options.shouldUseNativeTransport())
            );
            ConnectScreen.method_1212(this.field_7758)
                .setPacketListener(
                    new ClientLoginNetworkHandler(
                        ConnectScreen.method_1212(this.field_7758), this.field_7758.client, ConnectScreen.method_5130(this.field_7758)
                    )
                );
            ConnectScreen.method_1212(this.field_7758).send(new HandshakeC2SPacket(47, this.field_7756, this.field_7757, NetworkState.LOGIN));
            ConnectScreen.method_1212(this.field_7758).send(new LoginHelloC2SPacket(this.field_7758.client.getSession().getProfile()));
        } catch (UnknownHostException var5) {
            if (ConnectScreen.method_1210(this.field_7758)) {
                return;
            }

            ConnectScreen.method_6741().error("Couldn't connect to server", var5);
            this.field_7758
                .client
                .setScreen(
                    new DisconnectedScreen(
                        ConnectScreen.method_5130(this.field_7758), "connect.failed", new TranslatableText("disconnect.genericReason", "Unknown host")
                    )
                );
        } catch (Exception var6) {
            if (ConnectScreen.method_1210(this.field_7758)) {
                return;
            }

            ConnectScreen.method_6741().error("Couldn't connect to server", var6);
            String var3 = var6.toString();
            if (var1 != null) {
                String var4 = var1.toString() + ":" + this.field_7757;
                var3 = var3.replaceAll(var4, "");
            }

            this.field_7758
                .client
                .setScreen(
                    new DisconnectedScreen(ConnectScreen.method_5130(this.field_7758), "connect.failed", new TranslatableText("disconnect.genericReason", var3))
                );
        }
    }
}

