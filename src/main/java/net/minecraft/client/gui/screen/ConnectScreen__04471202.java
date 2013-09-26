package net.minecraft.client.gui.screen;

import java.net.ConnectException;
import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientNetworkHandler;
import net.minecraft.network.packet.HandshakePacket;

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
            ConnectScreen.m_48258290(this.f_42681527, new ClientNetworkHandler(this.f_42681527.minecraft, this.f_86280704, this.f_76917871));
            if (ConnectScreen.m_64422629(this.f_42681527)) {
                return;
            }

            ConnectScreen.m_92869440(this.f_42681527)
                .sendPacket(new HandshakePacket(80, this.f_42681527.minecraft.getSession().getUsername(), this.f_86280704, this.f_76917871));
        } catch (UnknownHostException var2) {
            if (ConnectScreen.m_64422629(this.f_42681527)) {
                return;
            }

            ConnectScreen.m_43420480().error("Couldn't connect to server", var2);
            this.f_42681527
                .minecraft
                .openScreen(
                    new DisconnectedScreen(
                        ConnectScreen.m_43775968(this.f_42681527), "connect.failed", "disconnect.genericReason", "Unknown host '" + this.f_86280704 + "'"
                    )
                );
        } catch (ConnectException var3) {
            if (ConnectScreen.m_64422629(this.f_42681527)) {
                return;
            }

            ConnectScreen.m_43420480().error("Couldn't connect to server", var3);
            this.f_42681527
                .minecraft
                .openScreen(new DisconnectedScreen(ConnectScreen.m_43775968(this.f_42681527), "connect.failed", "disconnect.genericReason", var3.getMessage()));
        } catch (Exception var4) {
            if (ConnectScreen.m_64422629(this.f_42681527)) {
                return;
            }

            ConnectScreen.m_43420480().error("Couldn't connect to server", var4);
            this.f_42681527
                .minecraft
                .openScreen(new DisconnectedScreen(ConnectScreen.m_43775968(this.f_42681527), "connect.failed", "disconnect.genericReason", var4.toString()));
        }
    }
}

