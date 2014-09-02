package net.minecraft;

import com.google.common.base.Predicate;
import com.google.common.primitives.Floats;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.CustomizeWorldScreen;

@Environment(EnvType.CLIENT)
class class_4740 implements Predicate {
    class_4740(CustomizeWorldScreen var1) {
        this.field_10453 = var1;
    }

    public boolean apply(String var1) {
        Float var2 = Floats.tryParse(var1);
        return var1.length() == 0 || var2 != null && Floats.isFinite(var2) && var2 >= 0.0F;
    }
}

