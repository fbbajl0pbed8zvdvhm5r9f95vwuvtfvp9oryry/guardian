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
        try {
            if (ConnectScreen.m_64422629(this.f_42681527)) {
                return;
            }

            ConnectScreen.m_48258290(this.f_42681527, Connection.connect(InetAddress.getByName(this.f_86280704), this.f_76917871));
            ConnectScreen.m_92869440(this.f_42681527)
                .setListener(
                    new ClientLoginNetworkHandler(
                        ConnectScreen.m_92869440(this.f_42681527), this.f_42681527.minecraft, ConnectScreen.m_43775968(this.f_42681527)
                    )
                );
            ConnectScreen.m_92869440(this.f_42681527).send(new HandshakeC2SPacket(1, this.f_86280704, this.f_76917871, NetworkProtocol.LOGIN));
            ConnectScreen.m_92869440(this.f_42681527).send(new HelloC2SPacket(this.f_42681527.minecraft.getSession().getProfile()));
        } catch (UnknownHostException var2) {
            if (ConnectScreen.m_64422629(this.f_42681527)) {
                return;
            }

            ConnectScreen.m_43420480().error("Couldn't connect to server", var2);
            this.f_42681527
                .minecraft
                .openScreen(
                    new DisconnectedScreen(
                        ConnectScreen.m_43775968(this.f_42681527),
                        "connect.failed",
                        new TranslatableText("disconnect.genericReason", "Unknown host '" + this.f_86280704 + "'")
                    )
                );
        } catch (Exception var3) {
            if (ConnectScreen.m_64422629(this.f_42681527)) {
                return;
            }

            ConnectScreen.m_43420480().error("Couldn't connect to server", var3);
            this.f_42681527
                .minecraft
                .openScreen(
                    new DisconnectedScreen(
                        ConnectScreen.m_43775968(this.f_42681527), "connect.failed", new TranslatableText("disconnect.genericReason", var3.toString())
                    )
                );
        }
    }
}

