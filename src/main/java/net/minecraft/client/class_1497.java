package net.minecraft.client;

import java.net.ConnectException;
import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientLoopbackPlayNetworkHandler;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.packet.c2s.HelloC2SPacket;

@Environment(EnvType.CLIENT)
class class_1497 extends Thread {
    class_1497(class_1496 var1, String var2, int var3) {
        this.field_5849 = var1;
        this.field_5847 = var2;
        this.field_5848 = var3;
    }

    @Override
    public void run() {
        try {
            class_1496.method_5023(
                this.field_5849,
                new ClientLoopbackPlayNetworkHandler(this.field_5849.method_4979(), this.field_5847, this.field_5848, class_1496.method_5022(this.field_5849))
            );
            if (this.field_5849.method_4981()) {
                return;
            }

            this.field_5849.method_4980(I18n.method_5933("mco.connect.authorizing"));
            class_1496.method_5025(this.field_5849)
                .sendPacket(new HelloC2SPacket(73, this.field_5849.method_4979().getSession().getUsername(), this.field_5847, this.field_5848));
        } catch (UnknownHostException var2) {
            if (this.field_5849.method_4981()) {
                return;
            }

            this.field_5849
                .method_4979()
                .setScreen(
                    new class_1484(
                        class_1496.method_5022(this.field_5849), "connect.failed", "disconnect.genericReason", "Unknown host '" + this.field_5847 + "'"
                    )
                );
        } catch (ConnectException var3) {
            if (this.field_5849.method_4981()) {
                return;
            }

            this.field_5849
                .method_4979()
                .setScreen(new class_1484(class_1496.method_5022(this.field_5849), "connect.failed", "disconnect.genericReason", var3.getMessage()));
        } catch (Exception var4) {
            if (this.field_5849.method_4981()) {
                return;
            }

            var4.printStackTrace();
            this.field_5849
                .method_4979()
                .setScreen(new class_1484(class_1496.method_5022(this.field_5849), "connect.failed", "disconnect.genericReason", var4.toString()));
        }
    }
}

