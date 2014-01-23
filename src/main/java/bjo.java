import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bjo implements bds {
    private final bby a = bby.B();

    @Override
    public void a(int var1, int var2, int var3, int var4, int var5, bpw var6, int var7, int var8, boolean var9) {
        int var10 = var3 + var5 / 2 - this.a.l.a / 2;
        this.a.l.b(bxe.a("lanServer.scanning"), this.a.n.l / 2 - this.a.l.a(bxe.a("lanServer.scanning")) / 2, var10, 16777215);
        String var11;
        switch ((int)(bby.K() / 300L % 4L)) {
            case 0:
            default:
                var11 = "O o o";
                break;
            case 1:
            case 3:
                var11 = "o O o";
                break;
            case 2:
                var11 = "o o O";
        }

        this.a.l.b(var11, this.a.n.l / 2 - this.a.l.a(var11) / 2, var10 + this.a.l.a, 8421504);
    }

    @Override
    public boolean a(int var1, int var2, int var3, int var4, int var5, int var6) {
        return false;
    }

    @Override
    public void b(int var1, int var2, int var3, int var4, int var5, int var6) {
    }
}

