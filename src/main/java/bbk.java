import java.util.Comparator;

final class bbk implements Comparator {
    public int a(bbj var1, bbj var2) {
        if (var1.c() > var2.c()) {
            return 1;
        } else {
            return var1.c() < var2.c() ? -1 : 0;
        }
    }
}

