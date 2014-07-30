package net.minecraft.entity.ai.pathing;

import com.google.common.util.concurrent.FutureCallback;

class PathNavigation__23690931 implements FutureCallback {
    PathNavigation__23690931(PathNavigation var1, double var2) {
        this.f_97992897 = var1;
        this.f_47683986 = var2;
    }

    public void onSuccess(Path var1) {
        this.f_97992897.moveAlong(var1, this.f_47683986);
    }

    @Override
    public void onFailure(Throwable var1) {
    }
}

