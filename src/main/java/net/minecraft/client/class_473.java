package net.minecraft.client;

import java.net.ConnectException;
import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.network.ClientLoopbackPlayNetworkHandler;
import net.minecraft.network.packet.c2s.HelloC2SPacket;

@Environment(EnvType.CLIENT)
class class_473 extends Thread {
    class_473(ConnectScreen var1, String var2, int var3) {
        this.field_1635 = var1;
        this.field_1633 = var2;
        this.field_1634 = var3;
    }

    @Override
    public void run() {
        try {
            ConnectScreen.method_1208(
                this.field_1635, new ClientLoopbackPlayNetworkHandler(ConnectScreen.method_1207(this.field_1635), this.field_1633, this.field_1634)
            );
            if (ConnectScreen.method_1210(this.field_1635)) {
                return;
            }

            ConnectScreen.method_1212(this.field_1635)
                .sendPacket(new HelloC2SPacket(73, ConnectScreen.method_1211(this.field_1635).getSession().getUsername(), this.field_1633, this.field_1634));
        } catch (UnknownHostException var2) {
            if (ConnectScreen.method_1210(this.field_1635)) {
                return;
            }

            ConnectScreen.method_1214(this.field_1635)
                .setScreen(
                    new DisconnectedScreen(
                        ConnectScreen.method_5130(this.field_1635), "connect.failed", "disconnect.genericReason", "Unknown host '" + this.field_1633 + "'"
                    )
                );
        } catch (ConnectException var3) {
            if (ConnectScreen.method_1210(this.field_1635)) {
                return;
            }

            ConnectScreen.method_1215(this.field_1635)
                .setScreen(new DisconnectedScreen(ConnectScreen.method_5130(this.field_1635), "connect.failed", "disconnect.genericReason", var3.getMessage()));
        } catch (Exception var4) {
            if (ConnectScreen.method_1210(this.field_1635)) {
                return;
            }

            var4.printStackTrace();
            ConnectScreen.method_1213(this.field_1635)
                .setScreen(new DisconnectedScreen(ConnectScreen.method_5130(this.field_1635), "connect.failed", "disconnect.genericReason", var4.toString()));
        }
    }
}

