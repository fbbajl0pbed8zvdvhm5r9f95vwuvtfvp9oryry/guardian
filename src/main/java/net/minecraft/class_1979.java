package net.minecraft;

import com.google.common.base.Function;
import net.minecraft.text.Text;

final class class_1979 implements Function {
    public Text apply(Text var1) {
        Text var2 = var1.copy();
        var2.setStyle(var2.getStyle().copy());
        return var2;
    }
}

