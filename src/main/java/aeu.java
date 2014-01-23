import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aeu extends abs {
    public aeu(aju var1) {
        super(var1);
        this.f(0);
        this.a(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu b_(int var1) {
        return this.a.b(de.c, ako.b(var1));
    }

    @Override
    public int a(int var1) {
        return var1;
    }

    @Override
    public String a(ado var1) {
        return super.a() + "." + acu.a[ako.b(var1.k())];
    }
}

