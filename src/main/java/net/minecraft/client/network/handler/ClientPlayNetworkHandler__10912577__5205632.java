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
class ClientPlayNetworkHandler__10912577__5205632 implements ConfirmationListener {
    ClientPlayNetworkHandler__10912577__5205632(ClientPlayNetworkHandler__5500616 var1) {
        this.f_9127596 = var1;
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        ClientPlayNetworkHandler.m_5546705(this.f_9127596.f_4534087, Minecraft.getInstance());
        if (var1) {
            if (ClientPlayNetworkHandler.m_9975823(this.f_9127596.f_4534087).getCurrentServerEntry() != null) {
                ClientPlayNetworkHandler.m_9975823(this.f_9127596.f_4534087)
                    .getCurrentServerEntry()
                    .setResourcePackStatus(ServerListEntry__ResourcePackStatus.ENABLED);
            }

            ClientPlayNetworkHandler.m_0762452(this.f_9127596.f_4534087)
                .send(new ResourcePackC2SPacket(this.f_9127596.f_6463613, ResourcePackC2SPacket__Response.ACCEPTED));
            Futures.addCallback(
                ClientPlayNetworkHandler.m_9975823(this.f_9127596.f_4534087)
                    .getResourcePacks()
                    .downloadServerPack(this.f_9127596.f_8176466, this.f_9127596.f_6463613),
                new ClientPlayNetworkHandler__10912577__95801570__1990571(this)
            );
        } else {
            if (ClientPlayNetworkHandler.m_9975823(this.f_9127596.f_4534087).getCurrentServerEntry() != null) {
                ClientPlayNetworkHandler.m_9975823(this.f_9127596.f_4534087)
                    .getCurrentServerEntry()
                    .setResourcePackStatus(ServerListEntry__ResourcePackStatus.DISABLED);
            }

            ClientPlayNetworkHandler.m_0762452(this.f_9127596.f_4534087)
                .send(new ResourcePackC2SPacket(this.f_9127596.f_6463613, ResourcePackC2SPacket__Response.DECLINED));
        }

        ServerList.update(ClientPlayNetworkHandler.m_9975823(this.f_9127596.f_4534087).getCurrentServerEntry());
        ClientPlayNetworkHandler.m_9975823(this.f_9127596.f_4534087).openScreen(null);
    }
}

