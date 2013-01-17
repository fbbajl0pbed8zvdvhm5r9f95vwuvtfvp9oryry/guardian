package com.fasterxml.jackson.databind.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class NameTransformer$Chained extends NameTransformer {
    protected final NameTransformer _t1;
    protected final NameTransformer _t2;

    public NameTransformer$Chained(NameTransformer var1, NameTransformer var2) {
        this._t1 = var1;
        this._t2 = var2;
    }

    @Override
    public String transform(String var1) {
        return this._t1.transform(this._t2.transform(var1));
    }

    @Override
    public String reverse(String var1) {
        var1 = this._t1.reverse(var1);
        if (var1 != null) {
            var1 = this._t2.reverse(var1);
        }

        return var1;
    }

    @Override
    public String toString() {
        return "[ChainedTransformer(" + this._t1 + ", " + this._t2 + ")]";
    }
}

