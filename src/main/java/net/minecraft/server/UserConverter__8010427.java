package net.minecraft.server;

import com.google.common.base.Predicate;
import net.minecraft.text.StringUtils;

final class UserConverter__8010427 implements Predicate {
    public boolean apply(String var1) {
        return !StringUtils.isStringEmpty(var1);
    }
}

