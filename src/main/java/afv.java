public class afv {
    private String[][] a = new String[][]{{"X", "X", "#"}};
    private Object[][] b = new Object[][]{{ajz.f, ajz.e, adp.j, adp.i, adp.k}, {adp.m, adp.q, adp.l, adp.u, adp.B}};

    public void a(afo var1) {
        for (int var2 = 0; var2 < this.b[0].length; var2++) {
            Object var3 = this.b[0][var2];

            for (int var4 = 0; var4 < this.b.length - 1; var4++) {
                adm var5 = (adm)this.b[var4 + 1][var2];
                var1.a(new ado(var5), this.a[var4], '#', adp.y, 'X', var3);
            }
        }

        var1.a(new ado(adp.f, 1), " #X", "# X", " #X", 'X', adp.F, '#', adp.y);
        var1.a(new ado(adp.g, 4), "X", "#", "Y", 'Y', adp.G, 'X', adp.ak, '#', adp.y);
    }
}

