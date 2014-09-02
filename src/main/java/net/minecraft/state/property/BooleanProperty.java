package net.minecraft.state.property;

import com.google.common.collect.ImmutableSet;
import java.util.Collection;

public class BooleanProperty extends AbstractProperty {
    private final ImmutableSet values = ImmutableSet.of(true, false);

    protected BooleanProperty(String var1) {
        super(var1, Boolean.class);
    }

    @Override
    public Collection getValues() {
        return this.values;
    }

    public static BooleanProperty of(String var0) {
        return new BooleanProperty(var0);
    }

    public String name(Boolean var1) {
        return var1.toString();
    }
}

