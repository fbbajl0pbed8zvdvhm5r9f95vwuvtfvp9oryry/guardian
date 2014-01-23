import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class agy extends ArrayList {
    public agy() {
    }

    public agy(ea var1) {
        this.a(var1);
    }

    public agx a(ado var1, ado var2, int var3) {
        if (var3 > 0 && var3 < this.size()) {
            agx var6 = (agx)this.get(var3);
            return !ado.c(var1, var6.a())
                    || (var2 != null || var6.c()) && (!var6.c() || !ado.c(var2, var6.b()))
                    || var1.b < var6.a().b
                    || var6.c() && var2.b < var6.b().b
                ? null
                : var6;
        }

        for (int var4 = 0; var4 < this.size(); var4++) {
            agx var5 = (agx)this.get(var4);
            if (ado.c(var1, var5.a()) && var1.b >= var5.a().b && (!var5.c() && var2 == null || var5.c() && ado.c(var2, var5.b()) && var2.b >= var5.b().b)) {
                return var5;
            }
        }

        return null;
    }

    public void a(fk var1) {
        var1.writeByte((byte)(this.size() & 0xFF));

        for (int var2 = 0; var2 < this.size(); var2++) {
            agx var3 = (agx)this.get(var2);
            var1.a(var3.a());
            var1.a(var3.d());
            ado var4 = var3.b();
            var1.writeBoolean(var4 != null);
            if (var4 != null) {
                var1.a(var4);
            }

            var1.writeBoolean(var3.h());
            var1.writeInt(var3.e());
            var1.writeInt(var3.f());
        }
    }

    @Environment(EnvType.CLIENT)
    public static agy b(fk var0) {
        agy var1 = new agy();
        int var2 = var0.readByte() & 255;

        for (int var3 = 0; var3 < var2; var3++) {
            ado var4 = var0.e();
            ado var5 = var0.e();
            ado var6 = null;
            if (var0.readBoolean()) {
                var6 = var0.e();
            }

            boolean var7 = var0.readBoolean();
            int var8 = var0.readInt();
            int var9 = var0.readInt();
            agx var10 = new agx(var4, var6, var5, var8, var9);
            if (var7) {
                var10.i();
            }

            var1.add(var10);
        }

        return var1;
    }

    public void a(ea var1) {
        ei var2 = var1.c("Recipes", 10);

        for (int var3 = 0; var3 < var2.c(); var3++) {
            ea var4 = var2.b(var3);
            this.add(new agx(var4));
        }
    }

    public ea a() {
        ea var1 = new ea();
        ei var2 = new ei();

        for (int var3 = 0; var3 < this.size(); var3++) {
            agx var4 = (agx)this.get(var3);
            var2.a(var4.j());
        }

        var1.a("Recipes", var2);
        return var1;
    }
}

