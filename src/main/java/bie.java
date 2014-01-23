import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class bie extends bfc {
    private static final Logger a = LogManager.getLogger();
    private final bjl f;
    private cba g;
    private List h = Collections.emptyList();
    private big i;
    private int r = -1;
    private bdj s;

    public bie(bjl var1, cba var2) {
        this.f = var1;
        this.g = var2;
    }

    @Override
    public void t_() {
        Keyboard.enableRepeatEvents(true);
        this.n.clear();
        this.i = new big(this);
        bjf.a.submit(new bif(this));
        this.h();
    }

    private void h() {
        this.n.add(new bdj(0, this.l / 2 + 6, this.m - 52, 153, 20, bxe.a("gui.cancel")));
        this.n.add(this.s = new bdj(1, this.l / 2 - 154, this.m - 52, 153, 20, bxe.a("mco.template.button.select")));
    }

    @Override
    public void c() {
        super.c();
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 1) {
                this.i();
            } else if (var1.k == 0) {
                this.f.a(null);
                this.k.a(this.f);
            } else {
                this.i.a(var1);
            }
        }
    }

    private void i() {
        if (this.r >= 0 && this.r < this.h.size()) {
            this.f.a(this.h.get(this.r));
            this.k.a(this.f);
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.i.a(var1, var2, var3);
        this.a(this.q, bxe.a("mco.template.title"), this.l / 2, 20, 16777215);
        super.a(var1, var2, var3);
    }
}

