package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;

final class class_4608 implements Predicate {
    class_4608(String var1, boolean var2) {
        this.field_11862 = var1;
        this.field_11863 = var2;
    }

    public boolean apply(Entity var1) {
        return var1.getTranslationKey().equals(this.field_11862) != this.field_11863;
    }
}

