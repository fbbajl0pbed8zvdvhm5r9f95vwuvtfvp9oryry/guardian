import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bei extends bfc {
    private int a;
    private boolean f = false;

    @Override
    public void t_() {
        this.n.clear();
        if (this.k.f.O().t()) {
            if (this.k.F()) {
                this.n.add(new bdj(1, this.l / 2 - 100, this.m / 4 + 96, bxe.a("deathScreen.deleteWorld")));
            } else {
                this.n.add(new bdj(1, this.l / 2 - 100, this.m / 4 + 96, bxe.a("deathScreen.leaveServer")));
            }
        } else {
            this.n.add(new bdj(0, this.l / 2 - 100, this.m / 4 + 72, bxe.a("deathScreen.respawn")));
            this.n.add(new bdj(1, this.l / 2 - 100, this.m / 4 + 96, bxe.a("deathScreen.titleScreen")));
            if (this.k.M() == null) {
                ((bdj)this.n.get(1)).l = false;
            }
        }

        for (bdj var2 : this.n) {
            var2.l = false;
        }
    }

    @Override
    protected void a(char var1, int var2) {
    }

    @Override
    protected void a(bdj var1) {
        switch (var1.k) {
            case 0:
                this.k.h.bI();
                this.k.a((bfc)null);
                break;
            case 1:
                bec var2 = new bec(this, bxe.a("deathScreen.quit.confirm"), "", bxe.a("deathScreen.titleScreen"), bxe.a("deathScreen.respawn"), 0);
                this.k.a(var2);
                var2.a(20);
        }
    }

    @Override
    public void a(boolean var1, int var2) {
        if (var1) {
            this.k.f.G();
            this.k.a((bmw)null);
            this.k.a(new bfn());
        } else {
            this.k.h.bI();
            this.k.a((bfc)null);
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.a(0, 0, this.l, this.m, 1615855616, -1602211792);
        GL11.glPushMatrix();
        GL11.glScalef(2.0F, 2.0F, 2.0F);
        boolean var4 = this.k.f.O().t();
        String var5 = var4 ? bxe.a("deathScreen.title.hardcore") : bxe.a("deathScreen.title");
        this.a(this.q, var5, this.l / 2 / 2, 30, 16777215);
        GL11.glPopMatrix();
        if (var4) {
            this.a(this.q, bxe.a("deathScreen.hardcoreInfo"), this.l / 2, 144, 16777215);
        }

        this.a(this.q, bxe.a("deathScreen.score") + ": " + a.o + this.k.h.bE(), this.l / 2, 100, 16777215);
        super.a(var1, var2, var3);
    }

    @Override
    public boolean f() {
        return false;
    }

    @Override
    public void c() {
        super.c();
        this.a++;
        if (this.a == 20) {
            for (bdj var2 : this.n) {
                var2.l = true;
            }
        }
    }
}

