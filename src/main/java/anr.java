import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class anr extends ajq {
    @Environment(EnvType.CLIENT)
    private qu b;

    protected anr() {
        super(false);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return var2 >= 6 ? this.b : this.L;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        super.a(var1);
        this.b = var1.a(this.N() + "_turned");
    }

    @Override
    protected void a(ahn var1, cw var2, int var3, int var4, aju var5) {
        if (var5.e() && new ajr(this, var1, var2).a() == 3) {
            this.a(var1, var2, false);
        }
    }
}

