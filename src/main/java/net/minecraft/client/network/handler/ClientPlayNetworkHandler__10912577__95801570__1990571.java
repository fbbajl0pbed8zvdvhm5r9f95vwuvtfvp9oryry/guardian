package net.minecraft.client.network.handler;

import com.google.common.util.concurrent.FutureCallback;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.c2s.play.ResourcePackC2SPacket;
import net.minecraft.network.packet.c2s.play.ResourcePackC2SPacket__Response;

@Environment(EnvType.CLIENT)
class ClientPlayNetworkHandler__10912577__95801570__1990571 implements FutureCallback {
    ClientPlayNetworkHandler__10912577__95801570__1990571(ClientPlayNetworkHandler__10912577__5205632 var1) {
        this.f_2665823 = var1;
    }

    @Override
    public void onSuccess(Object var1) {
        ClientPlayNetworkHandler.m_0762452(this.f_2665823.f_9127596.f_4534087)
            .send(new ResourcePackC2SPacket(this.f_2665823.f_9127596.f_6463613, ResourcePackC2SPacket__Response.SUCCESSFULLY_LOADED));
    }

    @Override
    public void onFailure(Throwable var1) {
        ClientPlayNetworkHandler.m_0762452(this.f_2665823.f_9127596.f_4534087)
            .send(new ResourcePackC2SPacket(this.f_2665823.f_9127596.f_6463613, ResourcePackC2SPacket__Response.FAILED_DOWNLOAD));
    }
}

