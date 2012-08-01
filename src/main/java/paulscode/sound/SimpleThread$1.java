package paulscode.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class SimpleThread$1 extends Thread {
    SimpleThread$1(SimpleThread var1) {
        this.this$0 = var1;
    }

    @Override
    public void run() {
        SimpleThread.access$000(this.this$0);
    }
}

