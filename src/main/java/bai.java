import java.util.concurrent.Callable;

class bai implements Callable {
    bai(bab var1) {
        this.a = var1;
    }

    public String a() {
        String var1 = "Unknown?";

        try {
            switch (bab.j(this.a)) {
                case 19132:
                    var1 = "McRegion";
                    break;
                case 19133:
                    var1 = "Anvil";
            }
        } catch (Throwable var3) {
        }

        return String.format("0x%05X - %s", bab.j(this.a), var1);
    }
}

