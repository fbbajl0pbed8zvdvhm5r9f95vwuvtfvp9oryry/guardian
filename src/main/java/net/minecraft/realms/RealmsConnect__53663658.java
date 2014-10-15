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
public class RealmsConnect__53663658 extends Thread {
    public RealmsConnect__53663658(RealmsConnect var1, String var2, String var3, int var4) {
        super(var2);
        this.f_44474693 = var1;
        this.f_51659804 = var3;
        this.f_50769266 = var4;
    }

    @Override
    public void run() {
        InetAddress var1 = null;

        try {
            var1 = InetAddress.getByName(this.f_51659804);
            if (RealmsConnect.m_54684347(this.f_44474693)) {
                return;
            }

            RealmsConnect.m_87014588(
                this.f_44474693,
                Connection.connect(var1, this.f_50769266, RealmsConnect.m_84186703(this.f_44474693).f_17113912.options.shouldUseNativeTransport())
            );
            if (RealmsConnect.m_54684347(this.f_44474693)) {
                return;
            }

            RealmsConnect.m_74265887(this.f_44474693)
                .setListener(
                    new ClientLoginNetworkHandler(
                        RealmsConnect.m_74265887(this.f_44474693), Minecraft.getInstance(), RealmsConnect.m_84186703(this.f_44474693).getWrapped()
                    )
                );
            if (RealmsConnect.m_54684347(this.f_44474693)) {
                return;
            }

            RealmsConnect.m_74265887(this.f_44474693).send(new HandshakeC2SPacket(47, this.f_51659804, this.f_50769266, NetworkProtocol.LOGIN));
            if (RealmsConnect.m_54684347(this.f_44474693)) {
                return;
            }

            RealmsConnect.m_74265887(this.f_44474693).send(new HelloC2SPacket(Minecraft.getInstance().getSession().getProfile()));
        } catch (UnknownHostException var5) {
            if (RealmsConnect.m_54684347(this.f_44474693)) {
                return;
            }

            RealmsConnect.m_32320874().error("Couldn't connect to world", var5);
            Realms.setScreen(
                new DisconnectedRealmsScreen(
                    RealmsConnect.m_84186703(this.f_44474693),
                    "connect.failed",
                    new TranslatableText("disconnect.genericReason", "Unknown host '" + this.f_51659804 + "'")
                )
            );
        } catch (Exception var6) {
            if (RealmsConnect.m_54684347(this.f_44474693)) {
                return;
            }

            RealmsConnect.m_32320874().error("Couldn't connect to world", var6);
            String var3 = var6.toString();
            if (var1 != null) {
                String var4 = var1.toString() + ":" + this.f_50769266;
                var3 = var3.replaceAll(var4, "");
            }

            Realms.setScreen(
                new DisconnectedRealmsScreen(
                    RealmsConnect.m_84186703(this.f_44474693), "connect.failed", new TranslatableText("disconnect.genericReason", var3)
                )
            );
        }
    }
}

