import java.util.Random;

class awe extends awt {
    private awe() {
    }

    @Override
    public void a(Random var1, int var2, int var3, int var4, boolean var5) {
        if (var5) {
            this.a = ajz.aV;
            float var6 = var1.nextFloat();
            if (var6 < 0.2F) {
                this.b = 2;
            } else if (var6 < 0.5F) {
                this.b = 1;
            } else if (var6 < 0.55F) {
                this.a = ajz.aU;
                this.b = 2;
            } else {
                this.b = 0;
            }
        } else {
            this.a = ajz.a;
            this.b = 0;
        }
    }
}

