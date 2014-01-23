import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.File;
import java.io.FileFilter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bwu {
    protected static final FileFilter a = new bwv();
    private final File d;
    public final bws b;
    private final File e;
    public final bxl c;
    private bws f;
    private boolean g;
    private List h = Lists.newArrayList();
    private List i = Lists.newArrayList();

    public bwu(File var1, File var2, bws var3, bxl var4, bcr var5) {
        this.d = var1;
        this.e = var2;
        this.b = var3;
        this.c = var4;
        this.g();
        this.a();

        for (String var7 : var5.l) {
            for (bwx var9 : this.h) {
                if (var9.d().equals(var7)) {
                    this.i.add(var9);
                    break;
                }
            }
        }
    }

    private void g() {
        if (!this.d.isDirectory()) {
            this.d.delete();
            this.d.mkdirs();
        }
    }

    private List h() {
        return this.d.isDirectory() ? Arrays.asList(this.d.listFiles(a)) : Collections.emptyList();
    }

    public void a() {
        ArrayList var1 = Lists.newArrayList();

        for (File var3 : this.h()) {
            bwx var4 = new bwx(this, var3, null);
            if (!this.h.contains(var4)) {
                try {
                    var4.a();
                    var1.add(var4);
                } catch (Exception var6) {
                    var1.remove(var4);
                }
            } else {
                int var5 = this.h.indexOf(var4);
                if (var5 > -1 && var5 < this.h.size()) {
                    var1.add(this.h.get(var5));
                }
            }
        }

        this.h.removeAll(var1);

        for (bwx var8 : this.h) {
            var8.b();
        }

        this.h = var1;
    }

    public List b() {
        return ImmutableList.copyOf(this.h);
    }

    public List c() {
        return ImmutableList.copyOf(this.i);
    }

    public void a(List var1) {
        this.i.clear();
        this.i.addAll(var1);
    }

    public File d() {
        return this.d;
    }

    public void a(String var1) {
        String var2 = var1.substring(var1.lastIndexOf("/") + 1);
        if (var2.contains("?")) {
            var2 = var2.substring(0, var2.indexOf("?"));
        }

        if (var2.endsWith(".zip")) {
            File var3 = new File(this.e, var2.replaceAll("\\W", ""));
            this.f();
            this.a(var1, var3);
        }
    }

    private void a(String var1, File var2) {
        HashMap var3 = Maps.newHashMap();
        bez var4 = new bez();
        var3.put("X-Minecraft-Username", bby.B().M().c());
        var3.put("X-Minecraft-UUID", bby.B().M().b());
        var3.put("X-Minecraft-Version", "14w04a");
        this.g = true;
        bby.B().a(var4);
        pm.a(var2, var1, new bww(this), var3, 52428800, var4, bby.B().O());
    }

    public bws e() {
        return this.f;
    }

    public void f() {
        this.f = null;
        this.g = false;
    }
}

