import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bvp {
    private final int a;
    private final int b;
    private final int c;
    private final int d;
    private List e;
    private bvo f;

    public bvp(int var1, int var2, int var3, int var4) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
        this.d = var4;
    }

    public bvo a() {
        return this.f;
    }

    public int b() {
        return this.a;
    }

    public int c() {
        return this.b;
    }

    public boolean a(bvo var1) {
        if (this.f != null) {
            return false;
        }

        int var2 = var1.b();
        int var3 = var1.c();
        if (var2 <= this.c && var3 <= this.d) {
            if (var2 == this.c && var3 == this.d) {
                this.f = var1;
                return true;
            }

            if (this.e == null) {
                this.e = Lists.newArrayListWithCapacity(1);
                this.e.add(new bvp(this.a, this.b, var2, var3));
                int var4 = this.c - var2;
                int var5 = this.d - var3;
                if (var5 > 0 && var4 > 0) {
                    int var6 = Math.max(this.d, var4);
                    int var7 = Math.max(this.c, var5);
                    if (var6 >= var7) {
                        this.e.add(new bvp(this.a, this.b + var3, var2, var5));
                        this.e.add(new bvp(this.a + var2, this.b, var4, this.d));
                    } else {
                        this.e.add(new bvp(this.a + var2, this.b, var4, var3));
                        this.e.add(new bvp(this.a, this.b + var3, this.c, var5));
                    }
                } else if (var4 == 0) {
                    this.e.add(new bvp(this.a, this.b + var3, var2, var5));
                } else if (var5 == 0) {
                    this.e.add(new bvp(this.a + var2, this.b, var4, var3));
                }
            }

            for (bvp var9 : this.e) {
                if (var9.a(var1)) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    public void a(List var1) {
        if (this.f != null) {
            var1.add(this);
        } else if (this.e != null) {
            for (bvp var3 : this.e) {
                var3.a(var1);
            }
        }
    }

    @Override
    public String toString() {
        return "Slot{originX="
            + this.a
            + ", originY="
            + this.b
            + ", width="
            + this.c
            + ", height="
            + this.d
            + ", texture="
            + this.f
            + ", subSlots="
            + this.e
            + '}';
    }
}

