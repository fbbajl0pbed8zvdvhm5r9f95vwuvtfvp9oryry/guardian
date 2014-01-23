public class afn {
    private Object[][] a = new Object[][]{
        {ajz.R, new ado(adp.k, 9)},
        {ajz.S, new ado(adp.j, 9)},
        {ajz.ah, new ado(adp.i, 9)},
        {ajz.bE, new ado(adp.bC, 9)},
        {ajz.y, new ado(adp.aR, 9, 4)},
        {ajz.bX, new ado(adp.ax, 9)},
        {ajz.ci, new ado(adp.h, 9, 0)},
        {ajz.cf, new ado(adp.O, 9)},
        {ajz.cm, new ado(adp.aH, 9)}
    };

    public void a(afo var1) {
        for (int var2 = 0; var2 < this.a.length; var2++) {
            aju var3 = (aju)this.a[var2][0];
            ado var4 = (ado)this.a[var2][1];
            var1.a(new ado(var3), "###", "###", "###", '#', var4);
            var1.a(var4, "#", '#', var3);
        }

        var1.a(new ado(adp.k), "###", "###", "###", '#', adp.bl);
        var1.a(new ado(adp.bl, 9), "#", '#', adp.k);
    }
}

