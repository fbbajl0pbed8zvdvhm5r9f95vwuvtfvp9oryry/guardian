public class aff {
    private String[][] a = new String[][]{{"XXX", "X X"}, {"X X", "XXX", "XXX"}, {"XXX", "X X", "X X"}, {"X X", "X X"}};
    private Object[][] b = new Object[][]{
        {adp.aA, ajz.ab, adp.j, adp.i, adp.k},
        {adp.Q, adp.U, adp.Y, adp.ac, adp.ag},
        {adp.R, adp.V, adp.Z, adp.ad, adp.ah},
        {adp.S, adp.W, adp.aa, adp.ae, adp.ai},
        {adp.T, adp.X, adp.ab, adp.af, adp.aj}
    };

    public void a(afo var1) {
        for (int var2 = 0; var2 < this.b[0].length; var2++) {
            Object var3 = this.b[0][var2];

            for (int var4 = 0; var4 < this.b.length - 1; var4++) {
                adm var5 = (adm)this.b[var4 + 1][var2];
                var1.a(new ado(var5), this.a[var4], 'X', var3);
            }
        }
    }
}

