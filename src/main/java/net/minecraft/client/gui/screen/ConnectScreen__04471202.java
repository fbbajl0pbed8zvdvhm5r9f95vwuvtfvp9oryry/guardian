package net.minecraft.client.gui.screen;

import java.net.ConnectException;
import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientNetworkHandler;
import net.minecraft.network.packet.HandshakePacket;

@Environment(EnvType.CLIENT)
class ConnectScreen__04471202 extends Thread {
    ConnectScreen__04471202(ConnectScreen var1, String var2, int var3) {
        this.f_42681527 = var1;
        this.f_86280704 = var2;
        this.f_76917871 = var3;
    }

    @Override
    public void run() {
        try {
            ConnectScreen.m_48258290(this.f_42681527, new ClientNetworkHandler(ConnectScreen.m_90624796(this.f_42681527), this.f_86280704, this.f_76917871));
            if (ConnectScreen.m_64422629(this.f_42681527)) {
                return;
            }

            ConnectScreen.m_92869440(this.f_42681527)
                .sendPacket(new HandshakePacket(65, ConnectScreen.m_27827231(this.f_42681527).getSession().getUsername(), this.f_86280704, this.f_76917871));
        } catch (UnknownHostException var2) {
            if (ConnectScreen.m_64422629(this.f_42681527)) {
                return;
            }

            ConnectScreen.m_03768517(this.f_42681527)
                .openScreen(
                    new DisconnectedScreen(
                        ConnectScreen.m_43775968(this.f_42681527), "connect.failed", "disconnect.genericReason", "Unknown host '" + this.f_86280704 + "'"
                    )
                );
        } catch (ConnectException var3) {
            if (ConnectScreen.m_64422629(this.f_42681527)) {
                return;
            }

            ConnectScreen.m_37236992(this.f_42681527)
                .openScreen(new DisconnectedScreen(ConnectScreen.m_43775968(this.f_42681527), "connect.failed", "disconnect.genericReason", var3.getMessage()));
        } catch (Exception var4) {
            if (ConnectScreen.m_64422629(this.f_42681527)) {
                return;
            }

            var4.printStackTrace();
            ConnectScreen.m_58621692(this.f_42681527)
                .openScreen(new DisconnectedScreen(ConnectScreen.m_43775968(this.f_42681527), "connect.failed", "disconnect.genericReason", var4.toString()));
        }
    }
}

