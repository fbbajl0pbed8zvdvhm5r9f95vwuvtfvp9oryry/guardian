package net.minecraft.block.state.property;

import net.minecraft.util.StringSerializable;

public enum BellAttachment implements StringSerializable {
    f_6935532("floor"),
    f_3063648("ceiling"),
    f_7572337("single_wall"),
    f_4367352("double_wall");

    private final String name;

    BellAttachment(String string) {
        this.name = string;
    }

    @Override
    public String serializeToString() {
        return this.name;
    }
}

