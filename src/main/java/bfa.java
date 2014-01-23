import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bfa extends bfc {
    private bms a;
    private int f;

    public bfa(bms var1) {
        this.a = var1;
    }

    @Override
    protected void a(char var1, int var2) {
    }

    @Override
    public void t_() {
        this.n.clear();
    }

    @Override
    public void c() {
        this.f++;
        if (this.f % 20 == 0) {
            this.a.a(new jp());
        }

        if (this.a != null) {
            this.a.a();
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.c(0);
        this.a(this.q, bxe.a("multiplayer.downloadingTerrain"), this.l / 2, this.m / 2 - 50, 16777215);
        super.a(var1, var2, var3);
    }

    @Override
    public boolean f() {
        return false;
    }
}

