import java.io.File;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bww implements po {
    bww(bwu var1) {
        this.a = var1;
    }

    @Override
    public void a(File var1) {
        if (bwu.a(this.a)) {
            bwu.a(this.a, false);
            bwu.a(this.a, new bwj(var1));
            bby.B().C();
        }
    }
}

