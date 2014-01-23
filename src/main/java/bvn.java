import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bvn {
    private final int a;
    private final Set b = Sets.newHashSetWithExpectedSize(256);
    private final List c = Lists.newArrayListWithCapacity(256);
    private int d;
    private int e;
    private final int f;
    private final int g;
    private final boolean h;
    private final int i;

    public bvn(int var1, int var2, boolean var3, int var4, int var5) {
        this.a = var5;
        this.f = var1;
        this.g = var2;
        this.h = var3;
        this.i = var4;
    }

    public int a() {
        return this.d;
    }

    public int b() {
        return this.e;
    }

    public void a(bvv var1) {
        bvo var2 = new bvo(var1, this.a);
        if (this.i > 0) {
            var2.a(this.i);
        }

        this.b.add(var2);
    }

    public void c() {
        bvo[] var1 = this.b.toArray(new bvo[this.b.size()]);
        Arrays.sort(var1);

        for (bvo var5 : var1) {
            if (!this.a(var5)) {
                String var6 = String.format(
                    "Unable to fit: %s - size: %dx%d - Maybe try a lowerresolution resourcepack?", var5.a().g(), var5.a().a(), var5.a().b()
                );
                throw new bvq(var5, var6);
            }
        }

        if (this.h) {
            this.d = py.b(this.d);
            this.e = py.b(this.e);
        }
    }

    public List d() {
        ArrayList var1 = Lists.newArrayList();

        for (bvp var3 : this.c) {
            var3.a(var1);
        }

        ArrayList var7 = Lists.newArrayList();

        for (bvp var4 : var1) {
            bvo var5 = var4.a();
            bvv var6 = var5.a();
            var6.a(this.d, this.e, var4.b(), var4.c(), var5.e());
            var7.add(var6);
        }

        return var7;
    }

    private static int b(int var0, int var1) {
        return (var0 >> var1) + ((var0 & (1 << var1) - 1) == 0 ? 0 : 1) << var1;
    }

    private boolean a(bvo var1) {
        for (int var2 = 0; var2 < this.c.size(); var2++) {
            if (((bvp)this.c.get(var2)).a(var1)) {
                return true;
            }

            var1.d();
            if (((bvp)this.c.get(var2)).a(var1)) {
                return true;
            }

            var1.d();
        }

        return this.b(var1);
    }

    private boolean b(bvo var1) {
        int var2 = Math.min(var1.b(), var1.c());
        boolean var3 = this.d == 0 && this.e == 0;
        boolean var4;
        if (this.h) {
            int var5 = py.b(this.d);
            int var6 = py.b(this.e);
            int var7 = py.b(this.d + var2);
            int var8 = py.b(this.e + var2);
            boolean var9 = var7 <= this.f;
            boolean var10 = var8 <= this.g;
            if (!var9 && !var10) {
                return false;
            }

            boolean var11 = var5 != var7;
            boolean var12 = var6 != var8;
            if (var11 ^ var12) {
                var4 = !var11;
            } else {
                var4 = var9 && var5 <= var6;
            }
        } else {
            boolean var13 = this.d + var2 <= this.f;
            boolean var15 = this.e + var2 <= this.g;
            if (!var13 && !var15) {
                return false;
            }

            var4 = var13 && (var3 || this.d <= this.e);
        }

        int var14 = Math.max(var1.b(), var1.c());
        if (py.b((var4 ? this.e : this.d) + var14) > (var4 ? this.g : this.f)) {
            return false;
        }

        bvp var16;
        if (var4) {
            if (var1.b() > var1.c()) {
                var1.d();
            }

            if (this.e == 0) {
                this.e = var1.c();
            }

            var16 = new bvp(this.d, 0, var1.b(), this.e);
            this.d = this.d + var1.b();
        } else {
            var16 = new bvp(0, this.e, this.d, var1.c());
            this.e = this.e + var1.c();
        }

        var16.a(var1);
        this.c.add(var16);
        return true;
    }
}

