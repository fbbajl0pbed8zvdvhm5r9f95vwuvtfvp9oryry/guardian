package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.util.ChatUtil;

final class class_4960 implements Predicate {
    public boolean apply(String var1) {
        return !ChatUtil.isEmpty(var1);
    }
}

