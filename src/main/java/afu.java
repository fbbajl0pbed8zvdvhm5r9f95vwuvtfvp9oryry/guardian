public class afu {
    private String[][] a = new String[][]{{"XXX", " # ", " # "}, {"X", "#", "#"}, {"XX", "X#", " #"}, {"XX", " #", " #"}};
    private Object[][] b = new Object[][]{
        {ajz.f, ajz.e, adp.j, adp.i, adp.k},
        {adp.o, adp.s, adp.b, adp.w, adp.D},
        {adp.n, adp.r, adp.a, adp.v, adp.C},
        {adp.p, adp.t, adp.c, adp.x, adp.E},
        {adp.I, adp.J, adp.K, adp.L, adp.M}
    };

    public void a(afo var1) {
        for (int var2 = 0; var2 < this.b[0].length; var2++) {
            Object var3 = this.b[0][var2];

            for (int var4 = 0; var4 < this.b.length - 1; var4++) {
                adm var5 = (adm)this.b[var4 + 1][var2];
                var1.a(new ado(var5), this.a[var4], '#', adp.y, 'X', var3);
            }
        }

        var1.a(new ado(adp.aZ), " #", "# ", '#', adp.j);
    }
}

