package net.minecraft;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.BlockStateMap;
import net.minecraft.state.property.Property;

@Environment(EnvType.CLIENT)
public class class_2469 {
    private Property field_11006;
    private String field_11007;
    private final List field_11008 = Lists.newArrayList();

    public class_2469 method_10093(Property var1) {
        this.field_11006 = var1;
        return this;
    }

    public class_2469 method_10094(String var1) {
        this.field_11007 = var1;
        return this;
    }

    public class_2469 method_10095(Property... var1) {
        Collections.addAll(this.field_11008, var1);
        return this;
    }

    public BlockStateMap method_10092() {
        return new BlockStateMap(this.field_11006, this.field_11007, this.field_11008, null);
    }
}

