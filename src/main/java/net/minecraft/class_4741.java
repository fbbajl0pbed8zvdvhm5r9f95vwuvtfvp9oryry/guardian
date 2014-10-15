package net.minecraft;

import com.google.common.base.Predicate;
import java.net.IDN;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.AddServerScreen;

@Environment(EnvType.CLIENT)
class class_4741 implements Predicate {
    class_4741(AddServerScreen var1) {
        this.field_10456 = var1;
    }

    public boolean apply(String var1) {
        if (var1.length() == 0) {
            return true;
        }

        String[] var2 = var1.split(":");
        if (var2.length == 0) {
            return true;
        }

        try {
            String var3 = IDN.toASCII(var2[0]);
            return true;
        } catch (IllegalArgumentException var4) {
            return false;
        }
    }
}

