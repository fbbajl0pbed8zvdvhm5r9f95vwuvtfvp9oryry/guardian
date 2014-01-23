public class agq extends agd {
    protected agq(int var1, int var2, age var3) {
        super(var1, var2, var3);
        if (var3 == age.h) {
            this.b("lootBonusDigger");
        } else if (var3 == age.i) {
            this.b("lootBonusFishing");
        } else {
            this.b("lootBonus");
        }
    }

    @Override
    public int a(int var1) {
        return 15 + (var1 - 1) * 9;
    }

    @Override
    public int b(int var1) {
        return super.a(var1) + 50;
    }

    @Override
    public int b() {
        return 3;
    }

    @Override
    public boolean a(agd var1) {
        return super.a(var1) && var1.A != r.A;
    }
}

