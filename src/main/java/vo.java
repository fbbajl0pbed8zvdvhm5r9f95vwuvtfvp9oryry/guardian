class vo implements sf {
    vo(vn var1, sf var2) {
        this.b = var1;
        this.a = var2;
    }

    @Override
    public boolean a(ru var1) {
        if (!(var1 instanceof sr)) {
            return false;
        }

        if (this.a != null && !this.a.a(var1)) {
            return false;
        }

        if (var1 instanceof zh) {
            double var2 = this.b.f();
            if (var1.ao()) {
                var2 *= 0.8F;
            }

            if (var1.aq()) {
                float var4 = ((zh)var1).bF();
                if (var4 < 0.1F) {
                    var4 = 0.1F;
                }

                var2 *= 0.7F * var4;
            }

            if (var1.e(this.b.c) > var2) {
                return false;
            }
        }

        return this.b.a((sr)var1, false);
    }
}

