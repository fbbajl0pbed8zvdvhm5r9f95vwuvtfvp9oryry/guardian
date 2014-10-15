package net.minecraft.client.gui.screen.menu;

import com.google.common.base.Predicate;
import java.net.IDN;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class AddServerScreen__7330295 implements Predicate {
    AddServerScreen__7330295(AddServerScreen var1) {
        this.f_1342151 = var1;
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

