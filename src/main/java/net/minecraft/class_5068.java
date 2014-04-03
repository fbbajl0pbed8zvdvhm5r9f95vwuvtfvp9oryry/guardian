package net.minecraft;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class class_5068 implements Comparator {
    public int compare(String var1, String var2) {
        return var1.toLowerCase().compareTo(var2.toLowerCase());
    }
}

