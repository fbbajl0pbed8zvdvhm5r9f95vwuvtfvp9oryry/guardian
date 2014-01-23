import java.io.File;

public class azv extends azz {
    public azv(File var1, String var2, boolean var3) {
        super(var1, var2, var3);
    }

    @Override
    public arf a(arr var1) {
        File var2 = this.b();
        if (var1 instanceof ars) {
            File var4 = new File(var2, "DIM-1");
            var4.mkdirs();
            return new arn(var4);
        } else if (var1 instanceof aru) {
            File var3 = new File(var2, "DIM1");
            var3.mkdirs();
            return new arn(var3);
        } else {
            return new arn(var2);
        }
    }

    @Override
    public void a(bab var1, ea var2) {
        var1.e(19133);
        super.a(var1, var2);
    }

    @Override
    public void a() {
        try {
            bbb.a.a();
        } catch (InterruptedException var2) {
            var2.printStackTrace();
        }

        arm.a();
    }
}

