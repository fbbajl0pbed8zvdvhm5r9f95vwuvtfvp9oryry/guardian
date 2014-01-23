public class bh extends v {
    @Override
    public String c() {
        return "kill";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.kill.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length == 1) {
            ru var3 = b(var1, var2[0]);
            var3.B();
            a(var1, "commands.kill.successful", var3.c_());
        } else {
            np var4 = b(var1);
            var4.B();
            a(var1, "commands.kill.successful", var4.c_());
        }
    }

    @Override
    public boolean b(String[] var1, int var2) {
        return var2 == 0;
    }
}

