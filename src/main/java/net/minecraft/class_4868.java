package net.minecraft;

import java.net.InetAddress;
import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientLoginNetworkHandler;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkState;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.login.LoginHelloC2SPacket;
import net.minecraft.realms.DisconnectedRealmsScreen;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsConnect;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
public class class_4868 extends Thread {
    public class_4868(RealmsConnect var1, String var2, String var3, int var4) {
        super(var2);
        this.field_8364 = var1;
        this.field_8362 = var3;
        this.field_8363 = var4;
    }

    @Override
    public void run() {
        InetAddress var1 = null;

        try {
            var1 = InetAddress.getByName(this.field_8362);
            if (RealmsConnect.access$000(this.field_8364)) {
                return;
            }

            RealmsConnect.access$102(
                this.field_8364,
                ClientConnection.connect(var1, this.field_8363, RealmsConnect.access$200(this.field_8364).minecraft.options.shouldUseNativeTransport())
            );
            if (RealmsConnect.access$000(this.field_8364)) {
                return;
            }

            RealmsConnect.access$100(this.field_8364)
                .setPacketListener(
                    new ClientLoginNetworkHandler(
                        RealmsConnect.access$100(this.field_8364), MinecraftClient.getInstance(), RealmsConnect.access$200(this.field_8364).getProxy()
                    )
                );
            if (RealmsConnect.access$000(this.field_8364)) {
                return;
            }

            RealmsConnect.access$100(this.field_8364).send(new HandshakeC2SPacket(47, this.field_8362, this.field_8363, NetworkState.LOGIN));
            if (RealmsConnect.access$000(this.field_8364)) {
                return;
            }

            RealmsConnect.access$100(this.field_8364).send(new LoginHelloC2SPacket(MinecraftClient.getInstance().getSession().getProfile()));
        } catch (UnknownHostException var5) {
            if (RealmsConnect.access$000(this.field_8364)) {
                return;
            }

            RealmsConnect.access$300().error("Couldn't connect to world", var5);
            Realms.setScreen(
                new DisconnectedRealmsScreen(
                    RealmsConnect.access$200(this.field_8364),
                    "connect.failed",
                    new TranslatableText("disconnect.genericReason", "Unknown host '" + this.field_8362 + "'")
                )
            );
        } catch (Exception var6) {
            if (RealmsConnect.access$000(this.field_8364)) {
                return;
            }

            RealmsConnect.access$300().error("Couldn't connect to world", var6);
            String var3 = var6.toString();
            if (var1 != null) {
                String var4 = var1.toString() + ":" + this.field_8363;
                var3 = var3.replaceAll(var4, "");
            }

            Realms.setScreen(
                new DisconnectedRealmsScreen(
                    RealmsConnect.access$200(this.field_8364), "connect.failed", new TranslatableText("disconnect.genericReason", var3)
                )
            );
        }
    }
}

