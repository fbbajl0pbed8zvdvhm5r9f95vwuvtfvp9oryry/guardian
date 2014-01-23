import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bza implements Runnable {
    bza(byz var1) {
        this.a = var1;
    }

    @Override
    public void run() {
        byz.a(this.a, new bzd(this.a, null));
        byz.a(this.a, true);
        byz.b(this.a).setMasterVolume(byz.a(this.a).a(bye.a));
        byz.h().info(byz.g(), "Sound engine started");
    }
}

