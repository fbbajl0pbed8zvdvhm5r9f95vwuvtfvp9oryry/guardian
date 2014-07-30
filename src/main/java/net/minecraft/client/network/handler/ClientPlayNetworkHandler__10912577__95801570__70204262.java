package net.minecraft.client.network.handler;

import com.google.common.util.concurrent.FutureCallback;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.c2s.play.ResourcePackC2SPacket;
import net.minecraft.network.packet.c2s.play.ResourcePackC2SPacket__Response;

@Environment(EnvType.CLIENT)
class ClientPlayNetworkHandler__10912577__95801570__70204262 implements FutureCallback {
    ClientPlayNetworkHandler__10912577__95801570__70204262(ClientPlayNetworkHandler__10912577__95801570 var1) {
        this.f_21635489 = var1;
    }

    @Override
    public void onSuccess(Object var1) {
        ClientPlayNetworkHandler.m_98176138(this.f_21635489.f_37453701.f_65203392)
            .send(new ResourcePackC2SPacket(this.f_21635489.f_37453701.f_82810248, ResourcePackC2SPacket__Response.SUCCESSFULLY_LOADED));
    }

    @Override
    public void onFailure(Throwable var1) {
        ClientPlayNetworkHandler.m_98176138(this.f_21635489.f_37453701.f_65203392)
            .send(new ResourcePackC2SPacket(this.f_21635489.f_37453701.f_82810248, ResourcePackC2SPacket__Response.FAILED_DOWNLOAD));
    }
}

