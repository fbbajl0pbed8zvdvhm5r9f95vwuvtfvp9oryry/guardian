import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
class bpk implements Callable {
    bpk(bpi var1, int var2, int var3) {
        this.c = var1;
        this.a = var2;
        this.b = var3;
    }

    public String a() {
        return String.format("Scaled: (%d, %d). Absolute: (%d, %d)", this.a, this.b, Mouse.getX(), Mouse.getY());
    }
}

