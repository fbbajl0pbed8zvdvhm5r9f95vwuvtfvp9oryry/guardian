package net.minecraft.client.network.handler;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ConfirmationListener;
import net.minecraft.client.options.ServerList;
import net.minecraft.client.options.ServerListEntry__ResourcePackStatus;

@Environment(EnvType.CLIENT)
class ClientPlayNetworkHandler__42536472 implements ConfirmationListener {
    ClientPlayNetworkHandler__42536472(ClientPlayNetworkHandler var1, String var2) {
        this.f_68590807 = var1;
        this.f_95810938 = var2;
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        ClientPlayNetworkHandler.m_25152050(this.f_68590807, Minecraft.getInstance());
        if (ClientPlayNetworkHandler.m_68124937(this.f_68590807).getCurrentServerEntry() != null) {
            ClientPlayNetworkHandler.m_68124937(this.f_68590807).getCurrentServerEntry().setResourcePackStatus(ServerListEntry__ResourcePackStatus.ENABLED);
            ServerList.update(ClientPlayNetworkHandler.m_68124937(this.f_68590807).getCurrentServerEntry());
        }

        if (var1) {
            ClientPlayNetworkHandler.m_68124937(this.f_68590807).getResourcePacks().downloadServerPack(this.f_95810938);
        }

        ClientPlayNetworkHandler.m_68124937(this.f_68590807).openScreen(null);
    }
}

