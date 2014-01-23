import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class bip extends bfc {
    private static final Logger a = LogManager.getLogger();
    private final bfc f;
    private bit g;
    private List h = Lists.newArrayList();
    private int i = -1;

    public bip(bfc var1) {
        this.f = var1;
    }

    @Override
    public void t_() {
        Keyboard.enableRepeatEvents(true);
        this.n.clear();
        this.g = new bit(this);
        bjf.a.submit(new biq(this));
        this.h();
    }

    private void h() {
        this.n.add(new bdj(1, this.l / 2 - 154, this.m - 52, 153, 20, bxe.a("mco.invites.button.accept")));
        this.n.add(new bdj(2, this.l / 2 + 6, this.m - 52, 153, 20, bxe.a("mco.invites.button.reject")));
        this.n.add(new bdj(0, this.l / 2 - 75, this.m - 28, 153, 20, bxe.a("gui.back")));
    }

    @Override
    public void c() {
        super.c();
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 1) {
                this.p();
            } else if (var1.k == 0) {
                this.k.a(new bik(this.f));
            } else if (var1.k == 2) {
                this.i();
            } else {
                this.g.a(var1);
            }
        }
    }

    private void i() {
        if (this.i >= 0 && this.i < this.h.size()) {
            bjf.a.submit(new bir(this));
        }
    }

    private void p() {
        if (this.i >= 0 && this.i < this.h.size()) {
            bjf.a.submit(new bis(this));
        }
    }

    private void q() {
        int var1 = this.i;
        if (this.h.size() - 1 == this.i) {
            this.i--;
        }

        this.h.remove(var1);
        if (this.h.size() == 0) {
            this.i = -1;
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.g.a(var1, var2, var3);
        this.a(this.q, bxe.a("mco.invites.title"), this.l / 2, 20, 16777215);
        super.a(var1, var2, var3);
    }
}

