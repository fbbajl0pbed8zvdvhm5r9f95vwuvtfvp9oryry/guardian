package net.minecraft.client;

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
class class_1812 extends Thread {
    class_1812(ConnectScreen var1, String var2, String var3, int var4) {
        super(var2);
        this.field_7758 = var1;
        this.field_7756 = var3;
        this.field_7757 = var4;
    }

    @Override
    public void run() {
        try {
            if (ConnectScreen.method_1210(this.field_7758)) {
                return;
            }

            ConnectScreen.method_1208(this.field_7758, ClientConnection.connect(InetAddress.getByName(this.field_7756), this.field_7757));
            ConnectScreen.method_1212(this.field_7758)
                .setPacketListener(
                    new ClientLoginNetworkHandler(
                        ConnectScreen.method_1212(this.field_7758), this.field_7758.field_22534, ConnectScreen.method_5130(this.field_7758)
                    )
                );
            ConnectScreen.method_1212(this.field_7758).send(new HandshakeC2SPacket(4, this.field_7756, this.field_7757, NetworkState.LOGIN));
            ConnectScreen.method_1212(this.field_7758).send(new LoginHelloC2SPacket(this.field_7758.field_22534.getSession().getProfile()));
        } catch (UnknownHostException var2) {
            if (ConnectScreen.method_1210(this.field_7758)) {
                return;
            }

            ConnectScreen.method_6741().error("Couldn't connect to server", var2);
            this.field_7758
                .field_22534
                .setScreen(
                    new DisconnectedScreen(
                        ConnectScreen.method_5130(this.field_7758),
                        "connect.failed",
                        new TranslatableText("disconnect.genericReason", "Unknown host '" + this.field_7756 + "'")
                    )
                );
        } catch (Exception var3) {
            if (ConnectScreen.method_1210(this.field_7758)) {
                return;
            }

            ConnectScreen.method_6741().error("Couldn't connect to server", var3);
            this.field_7758
                .field_22534
                .setScreen(
                    new DisconnectedScreen(
                        ConnectScreen.method_5130(this.field_7758), "connect.failed", new TranslatableText("disconnect.genericReason", var3.toString())
                    )
                );
        }
    }
}

