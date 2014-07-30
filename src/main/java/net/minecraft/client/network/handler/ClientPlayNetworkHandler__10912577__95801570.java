package net.minecraft.client.network.handler;

import com.google.common.util.concurrent.Futures;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ConfirmationListener;
import net.minecraft.client.options.ServerList;
import net.minecraft.client.options.ServerListEntry__ResourcePackStatus;
import net.minecraft.network.packet.c2s.play.ResourcePackC2SPacket;
import net.minecraft.network.packet.c2s.play.ResourcePackC2SPacket__Response;

@Environment(EnvType.CLIENT)
class ClientPlayNetworkHandler__10912577__95801570 implements ConfirmationListener {
    ClientPlayNetworkHandler__10912577__95801570(ClientPlayNetworkHandler__10912577 var1) {
        this.f_37453701 = var1;
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        ClientPlayNetworkHandler.m_25152050(this.f_37453701.f_65203392, Minecraft.getInstance());
        if (var1) {
            if (ClientPlayNetworkHandler.m_68124937(this.f_37453701.f_65203392).getCurrentServerEntry() != null) {
                ClientPlayNetworkHandler.m_68124937(this.f_37453701.f_65203392)
                    .getCurrentServerEntry()
                    .setResourcePackStatus(ServerListEntry__ResourcePackStatus.ENABLED);
            }

            ClientPlayNetworkHandler.m_98176138(this.f_37453701.f_65203392)
                .send(new ResourcePackC2SPacket(this.f_37453701.f_82810248, ResourcePackC2SPacket__Response.ACCEPTED));
            Futures.addCallback(
                ClientPlayNetworkHandler.m_68124937(this.f_37453701.f_65203392)
                    .getResourcePacks()
                    .downloadServerPack(this.f_37453701.f_61943186, this.f_37453701.f_82810248),
                new ClientPlayNetworkHandler__10912577__95801570__70204262(this)
            );
        } else {
            if (ClientPlayNetworkHandler.m_68124937(this.f_37453701.f_65203392).getCurrentServerEntry() != null) {
                ClientPlayNetworkHandler.m_68124937(this.f_37453701.f_65203392)
                    .getCurrentServerEntry()
                    .setResourcePackStatus(ServerListEntry__ResourcePackStatus.DISABLED);
            }

            ClientPlayNetworkHandler.m_98176138(this.f_37453701.f_65203392)
                .send(new ResourcePackC2SPacket(this.f_37453701.f_82810248, ResourcePackC2SPacket__Response.DECLINED));
        }

        ServerList.update(ClientPlayNetworkHandler.m_68124937(this.f_37453701.f_65203392).getCurrentServerEntry());
        ClientPlayNetworkHandler.m_68124937(this.f_37453701.f_65203392).openScreen(null);
    }
}

