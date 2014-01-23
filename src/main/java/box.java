import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class box extends bow {
    private bcr e;

    public box(bcr var1) {
        this.e = var1;
    }

    @Override
    public void a() {
        this.a = 0.0F;
        this.b = 0.0F;
        if (this.e.U.d()) {
            this.b++;
        }

        if (this.e.W.d()) {
            this.b--;
        }

        if (this.e.V.d()) {
            this.a++;
        }

        if (this.e.X.d()) {
            this.a--;
        }

        this.c = this.e.Y.d();
        this.d = this.e.Z.d();
        if (this.d) {
            this.a = (float)(this.a * 0.3);
            this.b = (float)(this.b * 0.3);
        }
    }
}

