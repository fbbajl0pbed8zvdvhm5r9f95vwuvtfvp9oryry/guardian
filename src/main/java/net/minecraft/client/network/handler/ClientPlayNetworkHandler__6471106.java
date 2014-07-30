package net.minecraft.client.network.handler;

import com.google.common.util.concurrent.FutureCallback;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.c2s.play.ResourcePackC2SPacket;
import net.minecraft.network.packet.c2s.play.ResourcePackC2SPacket__Response;

@Environment(EnvType.CLIENT)
class ClientPlayNetworkHandler__6471106 implements FutureCallback {
    ClientPlayNetworkHandler__6471106(ClientPlayNetworkHandler var1, String var2) {
        this.f_2098683 = var1;
        this.f_0000202 = var2;
    }

    @Override
    public void onSuccess(Object var1) {
        ClientPlayNetworkHandler.m_0762452(this.f_2098683).send(new ResourcePackC2SPacket(this.f_0000202, ResourcePackC2SPacket__Response.SUCCESSFULLY_LOADED));
    }

    @Override
    public void onFailure(Throwable var1) {
        ClientPlayNetworkHandler.m_0762452(this.f_2098683).send(new ResourcePackC2SPacket(this.f_0000202, ResourcePackC2SPacket__Response.FAILED_DOWNLOAD));
    }
}

