import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ie extends gf {
    private int[] a;

    public ie() {
    }

    public ie(int... var1) {
        this.a = var1;
    }

    @Override
    public void a(fk var1) {
        this.a = new int[var1.b()];

        for (int var2 = 0; var2 < this.a.length; var2++) {
            this.a[var2] = var1.b();
        }
    }

    @Override
    public void b(fk var1) {
        var1.b(this.a.length);

        for (int var2 = 0; var2 < this.a.length; var2++) {
            var1.b(this.a[var2]);
        }
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Override
    public String b() {
        StringBuilder var1 = new StringBuilder();

        for (int var2 = 0; var2 < this.a.length; var2++) {
            if (var2 > 0) {
                var1.append(", ");
            }

            var1.append(this.a[var2]);
        }

        return String.format("entities=%d[%s]", this.a.length, var1);
    }

    @Environment(EnvType.CLIENT)
    public int[] c() {
        return this.a;
    }
}

