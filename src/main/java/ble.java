import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ble extends bkv {
    public ble() {
        this.a = new bmo(this, 0, 0).b(128, 64);
        this.a.a(0.0F, -5.0F, -14.0F, 30, 5, 14, 0.0F);
        this.a.c = 1.0F;
        this.a.d = 7.0F;
        this.a.e = 15.0F;
        this.c = new bmo(this, 0, 0).b(128, 64);
        this.c.a(-1.0F, -2.0F, -15.0F, 2, 4, 1, 0.0F);
        this.c.c = 16.0F;
        this.c.d = 7.0F;
        this.c.e = 15.0F;
        this.b = new bmo(this, 0, 19).b(128, 64);
        this.b.a(0.0F, 0.0F, 0.0F, 30, 10, 14, 0.0F);
        this.b.c = 1.0F;
        this.b.d = 6.0F;
        this.b.e = 1.0F;
    }
}

