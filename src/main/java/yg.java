import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class yg extends yn {
    public yg(ahn var1) {
        super(var1);
        this.ae = true;
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.d).a(0.2F);
    }

    @Override
    public boolean bz() {
        return this.o.aa() != qs.a && this.o.b(this.C) && this.o.a(this, this.C).isEmpty() && !this.o.d(this.C);
    }

    @Override
    public int aY() {
        return this.bY() * 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int b(float var1) {
        return 15728880;
    }

    @Override
    public float c(float var1) {
        return 1.0F;
    }

    @Override
    protected String bQ() {
        return "flame";
    }

    @Override
    protected yn bR() {
        return new yg(this.o);
    }

    @Override
    protected adm w() {
        return adp.bs;
    }

    @Override
    protected void b(boolean var1, int var2) {
        adm var3 = this.w();
        if (var3 != null && this.bY() > 1) {
            int var4 = this.Z.nextInt(4) - 2;
            if (var2 > 0) {
                var4 += this.Z.nextInt(var2 + 1);
            }

            for (int var5 = 0; var5 < var4; var5++) {
                this.a(var3, 1);
            }
        }
    }

    @Override
    public boolean am() {
        return false;
    }

    @Override
    protected int bS() {
        return super.bS() * 4;
    }

    @Override
    protected void bT() {
        this.a *= 0.9F;
    }

    @Override
    protected void bm() {
        this.w = 0.42F + this.bY() * 0.1F;
        this.al = true;
    }

    @Override
    public void e(float var1, float var2) {
    }

    @Override
    protected boolean bU() {
        return true;
    }

    @Override
    protected int bV() {
        return super.bV() + 2;
    }

    @Override
    protected String bW() {
        return this.bY() > 1 ? "mob.magmacube.big" : "mob.magmacube.small";
    }

    @Override
    public boolean S() {
        return false;
    }

    @Override
    protected boolean bX() {
        return true;
    }
}

