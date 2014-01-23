import java.util.Random;

public class alz extends alo {
    @Override
    public adm a(int var1, Random var2, int var3) {
        if (var3 > 3) {
            var3 = 3;
        }

        return var2.nextInt(10 - var3 * 3) == 0 ? adp.ak : adm.a(this);
    }
}

