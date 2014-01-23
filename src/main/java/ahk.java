import java.util.TreeMap;

public class ahk {
    private TreeMap a = new TreeMap();

    public ahk() {
        this.a("doFireTick", "true");
        this.a("mobGriefing", "true");
        this.a("keepInventory", "false");
        this.a("doMobSpawning", "true");
        this.a("doMobLoot", "true");
        this.a("doTileDrops", "true");
        this.a("commandBlockOutput", "true");
        this.a("naturalRegeneration", "true");
        this.a("doDaylightCycle", "true");
        this.a("logAdminCommands", "true");
    }

    public void a(String var1, String var2) {
        this.a.put(var1, new ahl(var2));
    }

    public void b(String var1, String var2) {
        ahl var3 = (ahl)this.a.get(var1);
        if (var3 != null) {
            var3.a(var2);
        } else {
            this.a(var1, var2);
        }
    }

    public String a(String var1) {
        ahl var2 = (ahl)this.a.get(var1);
        return var2 != null ? var2.a() : "";
    }

    public boolean b(String var1) {
        ahl var2 = (ahl)this.a.get(var1);
        return var2 != null ? var2.b() : false;
    }

    public ea a() {
        ea var1 = new ea();

        for (String var3 : this.a.keySet()) {
            ahl var4 = (ahl)this.a.get(var3);
            var1.a(var3, var4.a());
        }

        return var1;
    }

    public void a(ea var1) {
        for (String var4 : var1.c()) {
            String var5 = var4;
            String var6 = var1.j(var4);
            this.b(var5, var6);
        }
    }

    public String[] b() {
        return this.a.keySet().toArray(new String[0]);
    }

    public boolean e(String var1) {
        return this.a.containsKey(var1);
    }
}

