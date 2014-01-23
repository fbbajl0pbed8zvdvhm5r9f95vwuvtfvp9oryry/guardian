final class ae implements sf {
    ae(int var1, int var2) {
        this.a = var1;
        this.b = var2;
    }

    @Override
    public boolean a(ru var1) {
        if (!(var1 instanceof np)) {
            return false;
        }

        np var2 = (np)var1;
        return (this.a <= -1 || var2.bF >= this.a) && (this.b <= -1 || var2.bF <= this.b);
    }
}

