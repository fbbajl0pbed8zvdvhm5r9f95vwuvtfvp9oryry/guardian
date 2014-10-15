package net.minecraft.client.gui.screen;

import java.net.InetAddress;
import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientLoginNetworkHandler;
import net.minecraft.network.Connection;
import net.minecraft.network.NetworkProtocol;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.login.HelloC2SPacket;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
class ConnectScreen__8187103 extends Thread {
    ConnectScreen__8187103(ConnectScreen var1, String var2, String var3, int var4) {
        super(var2);
        this.f_1948672 = var1;
        this.f_8502802 = var3;
        this.f_4514367 = var4;
    }

    @Override
    public void run() {
        InetAddress var1 = null;

        try {
            if (ConnectScreen.m_1002123(this.f_1948672)) {
                return;
            }

            var1 = InetAddress.getByName(this.f_8502802);
            ConnectScreen.m_4841999(this.f_1948672, Connection.connect(var1, this.f_4514367, this.f_1948672.minecraft.options.shouldUseNativeTransport()));
            ConnectScreen.m_5694642(this.f_1948672)
                .setListener(
                    new ClientLoginNetworkHandler(ConnectScreen.m_5694642(this.f_1948672), this.f_1948672.minecraft, ConnectScreen.m_1715090(this.f_1948672))
                );
            ConnectScreen.m_5694642(this.f_1948672).send(new HandshakeC2SPacket(47, this.f_8502802, this.f_4514367, NetworkProtocol.LOGIN));
            ConnectScreen.m_5694642(this.f_1948672).send(new HelloC2SPacket(this.f_1948672.minecraft.getSession().getProfile()));
        } catch (UnknownHostException var5) {
            if (ConnectScreen.m_1002123(this.f_1948672)) {
                return;
            }

            ConnectScreen.m_8228083().error("Couldn't connect to server", var5);
            this.f_1948672
                .minecraft
                .openScreen(
                    new DisconnectedScreen(
                        ConnectScreen.m_1715090(this.f_1948672), "connect.failed", new TranslatableText("disconnect.genericReason", "Unknown host")
                    )
                );
        } catch (Exception var6) {
            if (ConnectScreen.m_1002123(this.f_1948672)) {
                return;
            }

            ConnectScreen.m_8228083().error("Couldn't connect to server", var6);
            String var3 = var6.toString();
            if (var1 != null) {
                String var4 = var1.toString() + ":" + this.f_4514367;
                var3 = var3.replaceAll(var4, "");
            }

            this.f_1948672
                .minecraft
                .openScreen(
                    new DisconnectedScreen(ConnectScreen.m_1715090(this.f_1948672), "connect.failed", new TranslatableText("disconnect.genericReason", var3))
                );
        }
    }
}

