import com.google.common.base.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bwz implements Function {
    bwz(bwy var1) {
        this.a = var1;
    }

    public String a(bws var1) {
        return var1.b();
    }
}

