import java.util.Collection;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class yk {
    private static final Logger f = LogManager.getLogger();
    public static final td a = new tk("generic.maxHealth", 20.0, 0.0, Double.MAX_VALUE).a("Max Health").a(true);
    public static final td b = new tk("generic.followRange", 32.0, 0.0, 2048.0).a("Follow Range");
    public static final td c = new tk("generic.knockbackResistance", 0.0, 0.0, 1.0).a("Knockback Resistance");
    public static final td d = new tk("generic.movementSpeed", 0.7F, 0.0, Double.MAX_VALUE).a("Movement Speed").a(true);
    public static final td e = new tk("generic.attackDamage", 2.0, 0.0, Double.MAX_VALUE);

    public static ei a(th var0) {
        ei var1 = new ei();

        for (te var3 : var0.a()) {
            var1.a(a(var3));
        }

        return var1;
    }

    private static ea a(te var0) {
        ea var1 = new ea();
        td var2 = var0.a();
        var1.a("Name", var2.a());
        var1.a("Base", var0.b());
        Collection var3 = var0.c();
        if (var3 != null && !var3.isEmpty()) {
            ei var4 = new ei();

            for (tf var6 : var3) {
                if (var6.e()) {
                    var4.a(a(var6));
                }
            }

            var1.a("Modifiers", var4);
        }

        return var1;
    }

    private static ea a(tf var0) {
        ea var1 = new ea();
        var1.a("Name", var0.b());
        var1.a("Amount", var0.d());
        var1.a("Operation", var0.c());
        var1.a("UUIDMost", var0.a().getMostSignificantBits());
        var1.a("UUIDLeast", var0.a().getLeastSignificantBits());
        return var1;
    }

    public static void a(th var0, ei var1) {
        for (int var2 = 0; var2 < var1.c(); var2++) {
            ea var3 = var1.b(var2);
            te var4 = var0.a(var3.j("Name"));
            if (var4 != null) {
                a(var4, var3);
            } else {
                f.warn("Ignoring unknown attribute '" + var3.j("Name") + "'");
            }
        }
    }

    private static void a(te var0, ea var1) {
        var0.a(var1.i("Base"));
        if (var1.b("Modifiers", 9)) {
            ei var2 = var1.c("Modifiers", 10);

            for (int var3 = 0; var3 < var2.c(); var3++) {
                tf var4 = a(var2.b(var3));
                if (var4 != null) {
                    tf var5 = var0.a(var4.a());
                    if (var5 != null) {
                        var0.b(var5);
                    }

                    var0.a(var4);
                }
            }
        }
    }

    public static tf a(ea var0) {
        UUID var1 = new UUID(var0.g("UUIDMost"), var0.g("UUIDLeast"));

        try {
            return new tf(var1, var0.j("Name"), var0.i("Amount"), var0.f("Operation"));
        } catch (Exception var3) {
            System.err.println("Unable to create attribute: " + var3.getMessage());
            return null;
        }
    }
}

