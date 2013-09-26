package net.minecraft.client.gui.screen;

import java.net.ConnectException;
import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientNetworkHandler;
import net.minecraft.network.packet.HandshakePacket;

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
        try {
            ConnectScreen.m_4841999(this.f_1948672, new ClientNetworkHandler(this.f_1948672.minecraft, this.f_8502802, this.f_4514367));
            if (ConnectScreen.m_1002123(this.f_1948672)) {
                return;
            }

            ConnectScreen.m_5694642(this.f_1948672)
                .sendPacket(new HandshakePacket(80, this.f_1948672.minecraft.getSession().getUsername(), this.f_8502802, this.f_4514367));
        } catch (UnknownHostException var2) {
            if (ConnectScreen.m_1002123(this.f_1948672)) {
                return;
            }

            ConnectScreen.m_8228083().error("Couldn't connect to server", var2);
            this.f_1948672
                .minecraft
                .openScreen(
                    new DisconnectedScreen(
                        ConnectScreen.m_1715090(this.f_1948672), "connect.failed", "disconnect.genericReason", "Unknown host '" + this.f_8502802 + "'"
                    )
                );
        } catch (ConnectException var3) {
            if (ConnectScreen.m_1002123(this.f_1948672)) {
                return;
            }

            ConnectScreen.m_8228083().error("Couldn't connect to server", var3);
            this.f_1948672
                .minecraft
                .openScreen(new DisconnectedScreen(ConnectScreen.m_1715090(this.f_1948672), "connect.failed", "disconnect.genericReason", var3.getMessage()));
        } catch (Exception var4) {
            if (ConnectScreen.m_1002123(this.f_1948672)) {
                return;
            }

            ConnectScreen.m_8228083().error("Couldn't connect to server", var4);
            this.f_1948672
                .minecraft
                .openScreen(new DisconnectedScreen(ConnectScreen.m_1715090(this.f_1948672), "connect.failed", "disconnect.genericReason", var4.toString()));
        }
    }
}

