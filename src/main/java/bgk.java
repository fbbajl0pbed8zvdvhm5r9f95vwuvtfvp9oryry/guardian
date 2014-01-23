import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bgk extends bgn {
    public bgk(bgj var1, int var2, int var3, int var4) {
        super(var2, var3, var4, bgj.g(), 112, 220);
        this.o = var1;
    }

    @Override
    public void b(int var1, int var2) {
        bgj.c(this.o, bxe.a("gui.cancel"), var1, var2);
    }
}

