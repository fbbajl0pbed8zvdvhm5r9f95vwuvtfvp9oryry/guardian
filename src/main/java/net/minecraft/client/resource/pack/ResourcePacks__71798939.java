package net.minecraft.client.resource.pack;

import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.SettableFuture;
import java.io.File;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class ResourcePacks__71798939 implements FutureCallback {
    ResourcePacks__71798939(ResourcePacks var1, File var2, SettableFuture var3) {
        this.f_92202111 = var1;
        this.f_67363065 = var2;
        this.f_25698159 = var3;
    }

    @Override
    public void onSuccess(Object var1) {
        this.f_92202111.applyServerPack(this.f_67363065);
        this.f_25698159.set(null);
    }

    @Override
    public void onFailure(Throwable var1) {
        this.f_25698159.setException(var1);
    }
}

