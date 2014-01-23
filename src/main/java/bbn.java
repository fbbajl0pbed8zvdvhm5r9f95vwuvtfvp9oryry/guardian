import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class bbn extends azu {
    private static final Logger a = LogManager.getLogger();
    private bbm b;
    private ea c;

    public bbn() {
        this("scoreboard");
    }

    public bbn(String var1) {
        super(var1);
    }

    public void a(bbm var1) {
        this.b = var1;
        if (this.c != null) {
            this.a(this.c);
        }
    }

    @Override
    public void a(ea var1) {
        if (this.b == null) {
            this.c = var1;
        } else {
            this.b(var1.c("Objectives", 10));
            this.c(var1.c("PlayerScores", 10));
            if (var1.b("DisplaySlots", 10)) {
                this.c(var1.m("DisplaySlots"));
            }

            if (var1.b("Teams", 9)) {
                this.a(var1.c("Teams", 10));
            }
        }
    }

    protected void a(ei var1) {
        for (int var2 = 0; var2 < var1.c(); var2++) {
            ea var3 = var1.b(var2);
            bbi var4 = this.b.f(var3.j("Name"));
            var4.a(var3.j("DisplayName"));
            var4.b(var3.j("Prefix"));
            var4.c(var3.j("Suffix"));
            if (var3.b("AllowFriendlyFire", 99)) {
                var4.a(var3.n("AllowFriendlyFire"));
            }

            if (var3.b("SeeFriendlyInvisibles", 99)) {
                var4.b(var3.n("SeeFriendlyInvisibles"));
            }

            this.a(var4, var3.c("Players", 8));
        }
    }

    protected void a(bbi var1, ei var2) {
        for (int var3 = 0; var3 < var2.c(); var3++) {
            this.b.a(var2.f(var3), var1.b());
        }
    }

    protected void c(ea var1) {
        for (int var2 = 0; var2 < 3; var2++) {
            if (var1.b("slot_" + var2, 8)) {
                String var3 = var1.j("slot_" + var2);
                bbh var4 = this.b.b(var3);
                this.b.a(var2, var4);
            }
        }
    }

    protected void b(ei var1) {
        for (int var2 = 0; var2 < var1.c(); var2++) {
            ea var3 = var1.b(var2);
            bbr var4 = (bbr)bbr.a.get(var3.j("CriteriaName"));
            bbh var5 = this.b.a(var3.j("Name"), var4);
            var5.a(var3.j("DisplayName"));
        }
    }

    protected void c(ei var1) {
        for (int var2 = 0; var2 < var1.c(); var2++) {
            ea var3 = var1.b(var2);
            bbh var4 = this.b.b(var3.j("Objective"));
            bbj var5 = this.b.a(var3.j("Name"), var4);
            var5.c(var3.f("Score"));
        }
    }

    @Override
    public void b(ea var1) {
        if (this.b == null) {
            a.warn("Tried to save scoreboard without having a scoreboard...");
        } else {
            var1.a("Objectives", this.b());
            var1.a("PlayerScores", this.e());
            var1.a("Teams", this.a());
            this.d(var1);
        }
    }

    protected ei a() {
        ei var1 = new ei();

        for (bbi var4 : this.b.g()) {
            ea var5 = new ea();
            var5.a("Name", var4.b());
            var5.a("DisplayName", var4.c());
            var5.a("Prefix", var4.e());
            var5.a("Suffix", var4.f());
            var5.a("AllowFriendlyFire", var4.g());
            var5.a("SeeFriendlyInvisibles", var4.h());
            ei var6 = new ei();

            for (String var8 : var4.d()) {
                var6.a(new eo(var8));
            }

            var5.a("Players", var6);
            var1.a(var5);
        }

        return var1;
    }

    protected void d(ea var1) {
        ea var2 = new ea();
        boolean var3 = false;

        for (int var4 = 0; var4 < 3; var4++) {
            bbh var5 = this.b.a(var4);
            if (var5 != null) {
                var2.a("slot_" + var4, var5.b());
                var3 = true;
            }
        }

        if (var3) {
            var1.a("DisplaySlots", var2);
        }
    }

    protected ei b() {
        ei var1 = new ei();

        for (bbh var4 : this.b.c()) {
            ea var5 = new ea();
            var5.a("Name", var4.b());
            var5.a("CriteriaName", var4.c().a());
            var5.a("DisplayName", var4.d());
            var1.a(var5);
        }

        return var1;
    }

    protected ei e() {
        ei var1 = new ei();

        for (bbj var4 : this.b.e()) {
            ea var5 = new ea();
            var5.a("Name", var4.e());
            var5.a("Objective", var4.d().b());
            var5.a("Score", var4.c());
            var1.a(var5);
        }

        return var1;
    }
}

