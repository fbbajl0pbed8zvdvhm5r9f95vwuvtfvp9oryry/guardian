import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class lb {
    private static final Logger b = LogManager.getLogger();
    public static final SimpleDateFormat a = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");
    private final String c;
    private Date d = new Date();
    private String e = "(Unknown)";
    private Date f;
    private String g = "Banned by an operator.";

    public lb(String var1) {
        this.c = var1;
    }

    public String a() {
        return this.c;
    }

    public Date b() {
        return this.d;
    }

    @Environment(EnvType.SERVER)
    public void a(Date var1) {
        this.d = var1 != null ? var1 : new Date();
    }

    public void a(String var1) {
        this.e = var1;
    }

    public String c() {
        return this.e;
    }

    public boolean e() {
        return this.f == null ? false : this.f.before(new Date());
    }

    public Date d() {
        return this.f;
    }

    @Environment(EnvType.SERVER)
    public void b(Date var1) {
        this.f = var1;
    }

    public void b(String var1) {
        this.g = var1;
    }

    public String f() {
        return this.g;
    }

    public String g() {
        StringBuilder var1 = new StringBuilder();
        var1.append(this.a());
        var1.append("|");
        var1.append(a.format(this.b()));
        var1.append("|");
        var1.append(this.c());
        var1.append("|");
        var1.append(this.d() == null ? "Forever" : a.format(this.d()));
        var1.append("|");
        var1.append(this.f());
        return var1.toString();
    }

    @Environment(EnvType.SERVER)
    public static lb c(String var0) {
        if (var0.trim().length() < 2) {
            return null;
        }

        String[] var1 = var0.trim().split(Pattern.quote("|"), 5);
        lb var2 = new lb(var1[0].trim());
        int var3 = 0;
        if (var1.length <= ++var3) {
            return var2;
        }

        try {
            var2.a(a.parse(var1[var3].trim()));
        } catch (ParseException var6) {
            b.warn("Could not read creation date format for ban entry '" + var2.a() + "' (was: '" + var1[var3] + "')", var6);
        }

        if (var1.length <= ++var3) {
            return var2;
        }

        var2.a(var1[var3].trim());
        if (var1.length <= ++var3) {
            return var2;
        }

        try {
            String var4 = var1[var3].trim();
            if (!var4.equalsIgnoreCase("Forever") && var4.length() > 0) {
                var2.b(a.parse(var4));
            }
        } catch (ParseException var5) {
            b.warn("Could not read expiry date format for ban entry '" + var2.a() + "' (was: '" + var1[var3] + "')", var5);
        }

        if (var1.length <= ++var3) {
            return var2;
        }

        var2.b(var1[var3].trim());
        return var2;
    }
}

