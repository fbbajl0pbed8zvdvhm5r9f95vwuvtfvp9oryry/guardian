package net.minecraft.client;

import java.net.InetAddress;
import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientLoginNetworkHandler;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkState;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.login.LoginHelloC2SPacket;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
class class_1937 extends Thread {
    class_1937(class_5028 var1, String var2, String var3, int var4) {
        super(var2);
        this.field_8364 = var1;
        this.field_8362 = var3;
        this.field_8363 = var4;
    }

    @Override
    public void run() {
        try {
            if (this.field_8364.method_22054()) {
                return;
            }

            class_5028.method_22111(this.field_8364, ClientConnection.connect(InetAddress.getByName(this.field_8362), this.field_8363));
            if (this.field_8364.method_22054()) {
                return;
            }

            class_5028.method_22110(this.field_8364)
                .setPacketListener(
                    new ClientLoginNetworkHandler(
                        class_5028.method_22110(this.field_8364), this.field_8364.method_22052(), class_5028.method_22113(this.field_8364)
                    )
                );
            if (this.field_8364.method_22054()) {
                return;
            }

            class_5028.method_22110(this.field_8364).send(new HandshakeC2SPacket(4, this.field_8362, this.field_8363, NetworkState.LOGIN));
            if (this.field_8364.method_22054()) {
                return;
            }

            class_5028.method_22110(this.field_8364).send(new LoginHelloC2SPacket(this.field_8364.method_22052().getSession().getProfile()));
            this.field_8364.method_22053(I18n.translate("mco.connect.authorizing"));
        } catch (UnknownHostException var2) {
            if (this.field_8364.method_22054()) {
                return;
            }

            class_5028.method_22114().error("Couldn't connect to world", var2);
            this.field_8364
                .method_22052()
                .setScreen(
                    new class_5014(
                        class_5028.method_22113(this.field_8364),
                        "connect.failed",
                        new TranslatableText("disconnect.genericReason", "Unknown host '" + this.field_8362 + "'")
                    )
                );
        } catch (Exception var3) {
            if (this.field_8364.method_22054()) {
                return;
            }

            class_5028.method_22114().error("Couldn't connect to world", var3);
            this.field_8364
                .method_22052()
                .setScreen(
                    new class_5014(
                        class_5028.method_22113(this.field_8364), "connect.failed", new TranslatableText("disconnect.genericReason", var3.toString())
                    )
                );
        }
    }
}

