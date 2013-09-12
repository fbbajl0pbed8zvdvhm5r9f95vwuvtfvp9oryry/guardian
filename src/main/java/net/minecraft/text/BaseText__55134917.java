package net.minecraft.text;

import com.google.common.base.Function;

final class BaseText__55134917 implements Function {
    public Text apply(Text var1) {
        Text var2 = var1.copy();
        var2.setStyle(var2.getStyle().copy());
        return var2;
    }
}

