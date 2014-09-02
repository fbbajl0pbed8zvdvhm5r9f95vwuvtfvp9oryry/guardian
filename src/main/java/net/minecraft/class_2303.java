package net.minecraft;

import com.google.common.base.Objects;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_2303 extends class_2306 {
    private final Predicate field_10388;

    public class_2303(int var1, String var2, boolean var3, Predicate var4) {
        super(var1, var2, var3);
        this.field_10388 = (Predicate)Objects.firstNonNull(var4, Predicates.alwaysTrue());
    }

    public Predicate method_9497() {
        return this.field_10388;
    }
}

