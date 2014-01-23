import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aoc extends alo {
    public static final String[] a = new String[]{"default", "red"};
    @Environment(EnvType.CLIENT)
    private static qu b;
    @Environment(EnvType.CLIENT)
    private static qu N;

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return var2 == 1 ? N : b;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        b = var1.a("sand");
        N = var1.a("red_sand");
    }

    @Override
    public int a(int var1) {
        return var1;
    }

    @Override
    public aye f(int var1) {
        return var1 == 1 ? aye.l : aye.d;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        var3.add(new ado(var1, 1, 0));
        var3.add(new ado(var1, 1, 1));
    }
}

