import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class act extends adw {
    public act(aju var1, alf var2, String[] var3) {
        super(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu b_(int var1) {
        return alf.d(var1) == 0 ? ((alf)this.b).b[0] : ((alf)this.b).a(true, var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int a(ado var1, int var2) {
        int var3 = alf.d(var1.k());
        return var3 != 2 && var3 != 3 ? super.a(var1, var2) : ahm.a(0.5, 1.0);
    }
}

