package com.fasterxml.jackson.databind.util;

import java.lang.reflect.Array;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Comparators {
    public static Object getArrayComparator(Object var0) {
        int var1 = Array.getLength(var0);
        return new Comparators$1(var0, var1);
    }
}

