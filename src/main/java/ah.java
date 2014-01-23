import java.util.Map;
import java.util.Map.Entry;

final class ah implements sf {
    ah(Map var1) {
        this.a = var1;
    }

    @Override
    public boolean a(ru var1) {
        if (!(var1 instanceof np)) {
            return false;
        }

        np var2 = (np)var1;

        for (Entry var4 : this.a.entrySet()) {
            String var5 = (String)var4.getKey();
            boolean var6 = false;
            if (var5.endsWith("_min") && var5.length() > 4) {
                var6 = true;
                var5 = var5.substring(0, var5.length() - 4);
            }

            bbm var7 = var2.bW();
            bbh var8 = var7.b(var5);
            if (var8 == null) {
                return false;
            }

            bbj var9 = var2.bW().a(var2.b_(), var8);
            int var10 = var9.c();
            if (var10 < (Integer)var4.getValue() && var6) {
                return false;
            }

            if (var10 > (Integer)var4.getValue() && !var6) {
                return false;
            }
        }

        return true;
    }
}

