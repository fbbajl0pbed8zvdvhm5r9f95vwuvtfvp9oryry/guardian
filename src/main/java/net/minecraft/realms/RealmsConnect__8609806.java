package net.minecraft.realms;

import java.net.InetAddress;
import java.net.UnknownHostException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.handler.ClientLoginNetworkHandler;
import net.minecraft.network.Connection;
import net.minecraft.network.NetworkProtocol;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.login.HelloC2SPacket;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
public class RealmsConnect__8609806 extends Thread {
    public RealmsConnect__8609806(RealmsConnect var1, String var2, String var3, int var4) {
        super(var2);
        this.f_2474510 = var1;
        this.f_5550380 = var3;
        this.f_5495839 = var4;
    }

    @Override
    public void run() {
        InetAddress var1 = null;

        try {
            var1 = InetAddress.getByName(this.f_5550380);
            if (RealmsConnect.access$000(this.f_2474510)) {
                return;
            }

            RealmsConnect.access$102(
                this.f_2474510, Connection.connect(var1, this.f_5495839, RealmsConnect.access$200(this.f_2474510).minecraft.options.shouldUseNativeTransport())
            );
            if (RealmsConnect.access$000(this.f_2474510)) {
                return;
            }

            RealmsConnect.access$100(this.f_2474510)
                .setListener(
                    new ClientLoginNetworkHandler(
                        RealmsConnect.access$100(this.f_2474510), Minecraft.getInstance(), RealmsConnect.access$200(this.f_2474510).getProxy()
                    )
                );
            if (RealmsConnect.access$000(this.f_2474510)) {
                return;
            }

            RealmsConnect.access$100(this.f_2474510).send(new HandshakeC2SPacket(47, this.f_5550380, this.f_5495839, NetworkProtocol.LOGIN));
            if (RealmsConnect.access$000(this.f_2474510)) {
                return;
            }

            RealmsConnect.access$100(this.f_2474510).send(new HelloC2SPacket(Minecraft.getInstance().getSession().getProfile()));
        } catch (UnknownHostException var5) {
            if (RealmsConnect.access$000(this.f_2474510)) {
                return;
            }

            RealmsConnect.access$300().error("Couldn't connect to world", var5);
            Realms.setScreen(
                new DisconnectedRealmsScreen(
                    RealmsConnect.access$200(this.f_2474510),
                    "connect.failed",
                    new TranslatableText("disconnect.genericReason", "Unknown host '" + this.f_5550380 + "'")
                )
            );
        } catch (Exception var6) {
            if (RealmsConnect.access$000(this.f_2474510)) {
                return;
            }

            RealmsConnect.access$300().error("Couldn't connect to world", var6);
            String var3 = var6.toString();
            if (var1 != null) {
                String var4 = var1.toString() + ":" + this.f_5495839;
                var3 = var3.replaceAll(var4, "");
            }

            Realms.setScreen(
                new DisconnectedRealmsScreen(RealmsConnect.access$200(this.f_2474510), "connect.failed", new TranslatableText("disconnect.genericReason", var3))
            );
        }
    }
}

