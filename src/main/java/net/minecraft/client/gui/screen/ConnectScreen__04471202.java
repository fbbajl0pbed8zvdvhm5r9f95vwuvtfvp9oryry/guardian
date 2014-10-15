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
class ConnectScreen__04471202 extends Thread {
    ConnectScreen__04471202(ConnectScreen var1, String var2, String var3, int var4) {
        super(var2);
        this.f_42681527 = var1;
        this.f_86280704 = var3;
        this.f_76917871 = var4;
    }

    @Override
    public void run() {
        InetAddress var1 = null;

        try {
            if (ConnectScreen.m_64422629(this.f_42681527)) {
                return;
            }

            var1 = InetAddress.getByName(this.f_86280704);
            ConnectScreen.m_48258290(this.f_42681527, Connection.connect(var1, this.f_76917871, this.f_42681527.minecraft.options.shouldUseNativeTransport()));
            ConnectScreen.m_92869440(this.f_42681527)
                .setListener(
                    new ClientLoginNetworkHandler(
                        ConnectScreen.m_92869440(this.f_42681527), this.f_42681527.minecraft, ConnectScreen.m_43775968(this.f_42681527)
                    )
                );
            ConnectScreen.m_92869440(this.f_42681527).send(new HandshakeC2SPacket(47, this.f_86280704, this.f_76917871, NetworkProtocol.LOGIN));
            ConnectScreen.m_92869440(this.f_42681527).send(new HelloC2SPacket(this.f_42681527.minecraft.getSession().getProfile()));
        } catch (UnknownHostException var5) {
            if (ConnectScreen.m_64422629(this.f_42681527)) {
                return;
            }

            ConnectScreen.m_43420480().error("Couldn't connect to server", var5);
            this.f_42681527
                .minecraft
                .openScreen(
                    new DisconnectedScreen(
                        ConnectScreen.m_43775968(this.f_42681527), "connect.failed", new TranslatableText("disconnect.genericReason", "Unknown host")
                    )
                );
        } catch (Exception var6) {
            if (ConnectScreen.m_64422629(this.f_42681527)) {
                return;
            }

            ConnectScreen.m_43420480().error("Couldn't connect to server", var6);
            String var3 = var6.toString();
            if (var1 != null) {
                String var4 = var1.toString() + ":" + this.f_76917871;
                var3 = var3.replaceAll(var4, "");
            }

            this.f_42681527
                .minecraft
                .openScreen(
                    new DisconnectedScreen(ConnectScreen.m_43775968(this.f_42681527), "connect.failed", new TranslatableText("disconnect.genericReason", var3))
                );
        }
    }
}

