package net.minecraft.entity.ai.pathing;

import com.google.common.util.concurrent.FutureCallback;

class PathNavigation__8688216 implements FutureCallback {
    PathNavigation__8688216(PathNavigation var1, double var2) {
        this.f_4210578 = var1;
        this.f_7479816 = var2;
    }

    public void onSuccess(Path var1) {
        this.f_4210578.moveAlong(var1, this.f_7479816);
    }

    @Override
    public void onFailure(Throwable var1) {
    }
}

