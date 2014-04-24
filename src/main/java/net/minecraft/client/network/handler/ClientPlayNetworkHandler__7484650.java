package net.minecraft.client.network.handler;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ConfirmationListener;
import net.minecraft.client.options.ServerList;
import net.minecraft.client.options.ServerListEntry__ResourcePackStatus;

@Environment(EnvType.CLIENT)
class ClientPlayNetworkHandler__7484650 implements ConfirmationListener {
    ClientPlayNetworkHandler__7484650(ClientPlayNetworkHandler var1, String var2) {
        this.f_5967342 = var1;
        this.f_2481949 = var2;
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        ClientPlayNetworkHandler.m_5546705(this.f_5967342, Minecraft.getInstance());
        if (ClientPlayNetworkHandler.m_9975823(this.f_5967342).getCurrentServerEntry() != null) {
            ClientPlayNetworkHandler.m_9975823(this.f_5967342).getCurrentServerEntry().setResourcePackStatus(ServerListEntry__ResourcePackStatus.ENABLED);
            ServerList.update(ClientPlayNetworkHandler.m_9975823(this.f_5967342).getCurrentServerEntry());
        }

        if (var1) {
            ClientPlayNetworkHandler.m_9975823(this.f_5967342).getResourcePacks().downloadServerPack(this.f_2481949);
        }

        ClientPlayNetworkHandler.m_9975823(this.f_5967342).openScreen(null);
    }
}

