package net.minecraft;

import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.SettableFuture;
import java.io.File;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.ResourcePackLoader;

@Environment(EnvType.CLIENT)
class class_4838 implements FutureCallback {
    class_4838(ResourcePackLoader var1, File var2, SettableFuture var3) {
        this.field_11269 = var1;
        this.field_11267 = var2;
        this.field_11268 = var3;
    }

    @Override
    public void onSuccess(Object var1) {
        this.field_11269.loadServerPack(this.field_11267);
        this.field_11268.set(null);
    }

    @Override
    public void onFailure(Throwable var1) {
        this.field_11268.setException(var1);
    }
}

