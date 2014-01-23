import java.util.List;
import java.util.Random;

public class axo extends axm {
    public axo() {
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public axo(axj var1, int var2, Random var3, int var4, int var5) {
        super(var1, var2);
        this.g = de.b(var3.nextInt(4));
        switch (this.g) {
            case c:
            case d:
                this.f = new atz(var4, 64, var5, var4 + 6 - 1, 78, var5 + 6 - 1);
                break;
            default:
                this.f = new atz(var4, 64, var5, var4 + 6 - 1, 78, var5 + 6 - 1);
        }
    }

    @Override
    public void a(awr var1, List var2, Random var3) {
        awx.b((axj)var1, var2, var3, this.f.a - 1, this.f.e - 4, this.f.c + 1, de.e, this.d());
        awx.b((axj)var1, var2, var3, this.f.d + 1, this.f.e - 4, this.f.c + 1, de.f, this.d());
        awx.b((axj)var1, var2, var3, this.f.a + 1, this.f.e - 4, this.f.c - 1, de.c, this.d());
        awx.b((axj)var1, var2, var3, this.f.a + 1, this.f.e - 4, this.f.f + 1, de.d, this.d());
    }

    @Override
    public boolean a(ahn var1, Random var2, atz var3) {
        if (this.k < 0) {
            this.k = this.b(var1, var3);
            if (this.k < 0) {
                return true;
            }

            this.f.a(0, this.k - this.f.e + 3, 0);
        }

        this.a(var1, var3, 1, 0, 1, 4, 12, 4, ajz.e, ajz.i, false);
        this.a(var1, ajz.a, 0, 2, 12, 2, var3);
        this.a(var1, ajz.a, 0, 3, 12, 2, var3);
        this.a(var1, ajz.a, 0, 2, 12, 3, var3);
        this.a(var1, ajz.a, 0, 3, 12, 3, var3);
        this.a(var1, ajz.aJ, 0, 1, 13, 1, var3);
        this.a(var1, ajz.aJ, 0, 1, 14, 1, var3);
        this.a(var1, ajz.aJ, 0, 4, 13, 1, var3);
        this.a(var1, ajz.aJ, 0, 4, 14, 1, var3);
        this.a(var1, ajz.aJ, 0, 1, 13, 4, var3);
        this.a(var1, ajz.aJ, 0, 1, 14, 4, var3);
        this.a(var1, ajz.aJ, 0, 4, 13, 4, var3);
        this.a(var1, ajz.aJ, 0, 4, 14, 4, var3);
        this.a(var1, var3, 1, 15, 1, 4, 15, 4, ajz.e, ajz.e, false);

        for (int var4 = 0; var4 <= 5; var4++) {
            for (int var5 = 0; var5 <= 5; var5++) {
                if (var5 == 0 || var5 == 5 || var4 == 0 || var4 == 5) {
                    this.a(var1, ajz.n, 0, var5, 11, var4, var3);
                    this.b(var1, var5, 12, var4, var3);
                }
            }
        }

        return true;
    }
}

