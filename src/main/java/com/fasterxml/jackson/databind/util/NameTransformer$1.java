package com.fasterxml.jackson.databind.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class NameTransformer$1 extends NameTransformer {
    @Override
    public String transform(String var1) {
        return var1;
    }

    @Override
    public String reverse(String var1) {
        return var1;
    }
}

