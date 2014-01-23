import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class byw implements mk {
    private final Random a = new Random();
    private final bby b;
    private byj c;
    private int d = 100;

    public byw(bby var1) {
        this.b = var1;
    }

    @Override
    public void a() {
        byx var1 = this.b.Y();
        if (this.c != null) {
            if (!var1.a().equals(this.c.b())) {
                this.b.X().b(this.c);
                this.d = py.a(this.a, 0, var1.b() / 2);
            }

            if (!this.b.X().c(this.c)) {
                this.c = null;
                this.d = Math.min(py.a(this.a, var1.b(), var1.c()), this.d);
            }
        }

        if (this.c == null && this.d-- <= 0) {
            this.c = byd.a(var1.a());
            this.b.X().a(this.c);
            this.d = Integer.MAX_VALUE;
        }
    }
}

