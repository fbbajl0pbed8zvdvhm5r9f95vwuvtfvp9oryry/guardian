import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class cag extends Thread {
    cag(caf var1, String var2) {
        super(var2);
        this.a = var1;
    }

    @Override
    public void run() {
        this.a.b.i();
    }
}

