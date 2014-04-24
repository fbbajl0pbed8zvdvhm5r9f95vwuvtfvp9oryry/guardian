package net.minecraft.client.gui.screen.world;

import com.google.common.base.Predicate;
import com.google.common.primitives.Floats;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class CustomizeWorldScreen__7695480 implements Predicate {
    CustomizeWorldScreen__7695480(CustomizeWorldScreen var1) {
        this.f_0705321 = var1;
    }

    public boolean apply(String var1) {
        Float var2 = Floats.tryParse(var1);
        return var1.length() == 0 || var2 != null && Floats.isFinite(var2) && var2 >= 0.0F;
    }
}

