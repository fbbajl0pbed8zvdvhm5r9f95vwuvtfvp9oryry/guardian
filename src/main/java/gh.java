import java.util.EnumSet;
import java.util.Set;

public enum gh {
    a(0),
    b(1),
    c(2),
    d(3),
    e(4);

    private int f;

    gh(int var3) {
        this.f = var3;
    }

    private int a() {
        return 1 << this.f;
    }

    private boolean b(int var1) {
        return (var1 & this.a()) == this.a();
    }

    public static Set a(int var0) {
        EnumSet var1 = EnumSet.noneOf(gh.class);

        for (gh var5 : values()) {
            if (var5.b(var0)) {
                var1.add(var5);
            }
        }

        return var1;
    }

    public static int a(Set var0) {
        int var1 = 0;

        for (gh var3 : var0) {
            var1 |= var3.a();
        }

        return var1;
    }
}

