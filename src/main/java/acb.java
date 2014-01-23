import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class acb extends adm {
    @Environment(EnvType.CLIENT)
    private qu a;

    public acb() {
        this.a(true);
        this.f(0);
        this.a(ace.l);
    }

    @Override
    public String a(ado var1) {
        return var1.k() == 1 ? "item.charcoal" : "item.coal";
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        var3.add(new ado(var1, 1, 0));
        var3.add(new ado(var1, 1, 1));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu b_(int var1) {
        return var1 == 1 ? this.a : super.b_(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        super.a(var1);
        this.a = var1.a("charcoal");
    }
}

