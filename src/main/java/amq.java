import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class amq extends aju {
    @Environment(EnvType.CLIENT)
    private qu a;

    protected amq() {
        super(ayc.C);
        this.a(ace.b);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return var1 != de.b && var1 != de.a ? this.L : this.a;
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return adp.ba;
    }

    @Override
    public int a(Random var1) {
        return 3 + var1.nextInt(5);
    }

    @Override
    public int a(int var1, Random var2) {
        int var3 = this.a(var2) + var2.nextInt(1 + var1);
        if (var3 > 9) {
            var3 = 9;
        }

        return var3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a(this.N() + "_side");
        this.a = var1.a(this.N() + "_top");
    }
}

