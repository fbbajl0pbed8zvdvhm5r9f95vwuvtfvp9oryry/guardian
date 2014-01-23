import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class akb extends aju {
    public akb() {
        super(ayc.d);
        this.a(ace.b);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return var1 != de.b && var1 != de.a ? super.a(var1, var2) : ajz.f.c(var1);
    }

    @Override
    public int a(Random var1) {
        return 3;
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return adp.aG;
    }
}

