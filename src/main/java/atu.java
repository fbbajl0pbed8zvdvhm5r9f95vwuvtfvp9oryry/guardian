import java.util.Random;

public class atu extends asr {
    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        while (var3.o() < 128) {
            if (var1.d(var3)) {
                for (int var4 = de.c.a(); var4 <= de.f.a(); var4++) {
                    de var5 = de.a(var4);
                    if (ajz.bd.a(var1, var3, var5)) {
                        var1.d(var3, ajz.bd, 1 << var5.c().b(), 2);
                        break;
                    }
                }
            } else {
                var3 = var3.a(var2.nextInt(4) - var2.nextInt(4), 0, var2.nextInt(4) - var2.nextInt(4));
            }

            var3 = var3.a();
        }

        return true;
    }
}

