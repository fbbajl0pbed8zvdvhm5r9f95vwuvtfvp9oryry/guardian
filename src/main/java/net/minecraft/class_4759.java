package net.minecraft;

import com.google.common.util.concurrent.FutureCallback;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.c2s.play.ResourcePackStatusC2SPacket;

@Environment(EnvType.CLIENT)
class class_4759 implements FutureCallback {
    class_4759(class_4758 var1) {
        this.field_10590 = var1;
    }

    @Override
    public void onSuccess(Object var1) {
        ClientPlayNetworkHandler.method_9652(this.field_10590.field_10589.field_10588)
            .send(new ResourcePackStatusC2SPacket(this.field_10590.field_10589.field_10586, class_2592.SUCCESSFULLY_LOADED));
    }

    @Override
    public void onFailure(Throwable var1) {
        ClientPlayNetworkHandler.method_9652(this.field_10590.field_10589.field_10588)
            .send(new ResourcePackStatusC2SPacket(this.field_10590.field_10589.field_10586, class_2592.FAILED_DOWNLOAD));
    }
}

