package net.minecraft.client.resource.pack;

import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.SettableFuture;
import java.io.File;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class ResourcePacks__9073908 implements FutureCallback {
    ResourcePacks__9073908(ResourcePacks var1, File var2, SettableFuture var3) {
        this.f_7751110 = var1;
        this.f_6467736 = var2;
        this.f_5862370 = var3;
    }

    @Override
    public void onSuccess(Object var1) {
        this.f_7751110.applyServerPack(this.f_6467736);
        this.f_5862370.set(null);
    }

    @Override
    public void onFailure(Throwable var1) {
        this.f_5862370.setException(var1);
    }
}

