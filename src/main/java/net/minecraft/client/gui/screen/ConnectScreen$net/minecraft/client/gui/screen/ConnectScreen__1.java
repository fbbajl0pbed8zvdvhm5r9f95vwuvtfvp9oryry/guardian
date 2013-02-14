package net.minecraft.client.gui.screen.ConnectScreen$net.minecraft.client.gui.screen;

import java.net.ConnectException;
import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.network.handler.ClientNetworkHandler;
import net.minecraft.network.packet.HandshakePacket;

@Environment(EnvType.CLIENT)
class ConnectScreen__1 extends Thread {
    ConnectScreen__1(ConnectScreen var1, String var2, int var3) {
        this.f_1948672 = var1;
        this.f_8502802 = var2;
        this.f_4514367 = var3;
    }

    @Override
    public void run() {
        try {
            ConnectScreen.m_4841999(this.f_1948672, new ClientNetworkHandler(ConnectScreen.m_8304183(this.f_1948672), this.f_8502802, this.f_4514367));
            if (ConnectScreen.m_1002123(this.f_1948672)) {
                return;
            }

            ConnectScreen.m_5694642(this.f_1948672)
                .sendPacket(new HandshakePacket(58, ConnectScreen.m_8623821(this.f_1948672).session.username, this.f_8502802, this.f_4514367));
        } catch (UnknownHostException var2) {
            if (ConnectScreen.m_1002123(this.f_1948672)) {
                return;
            }

            ConnectScreen.m_9797894(this.f_1948672)
                .openScreen(
                    new DisconnectedScreen(
                        ConnectScreen.m_1715090(this.f_1948672), "connect.failed", "disconnect.genericReason", "Unknown host '" + this.f_8502802 + "'"
                    )
                );
        } catch (ConnectException var3) {
            if (ConnectScreen.m_1002123(this.f_1948672)) {
                return;
            }

            ConnectScreen.m_3810076(this.f_1948672)
                .openScreen(new DisconnectedScreen(ConnectScreen.m_1715090(this.f_1948672), "connect.failed", "disconnect.genericReason", var3.getMessage()));
        } catch (Exception var4) {
            if (ConnectScreen.m_1002123(this.f_1948672)) {
                return;
            }

            var4.printStackTrace();
            ConnectScreen.m_6868573(this.f_1948672)
                .openScreen(new DisconnectedScreen(ConnectScreen.m_1715090(this.f_1948672), "connect.failed", "disconnect.genericReason", var4.toString()));
        }
    }
}

