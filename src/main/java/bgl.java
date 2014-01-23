import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bgl extends bgn {
    public bgl(bgj var1, int var2, int var3, int var4) {
        super(var2, var3, var4, bgj.g(), 90, 220);
        this.o = var1;
    }

    @Override
    public void b(int var1, int var2) {
        bgj.b(this.o, bxe.a("gui.done"), var1, var2);
    }
}

