import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class alw extends amb {
    public alw(ayc var1, boolean var2) {
        super("glass", var1, var2);
        this.a(ace.b);
    }

    @Override
    public int a(Random var1) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ahf i() {
        return ahf.c;
    }

    @Override
    public boolean d() {
        return false;
    }

    @Override
    protected boolean E() {
        return true;
    }
}

