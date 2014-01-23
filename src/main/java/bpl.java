import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bpl implements Callable {
    bpl(bpi var1, bdi var2) {
        this.b = var1;
        this.a = var2;
    }

    public String a() {
        return String.format("Scaled: (%d, %d). Absolute: (%d, %d). Scale factor of %d", this.a.a(), this.a.b(), bpi.a(this.b).d, bpi.a(this.b).e, this.a.e());
    }
}

