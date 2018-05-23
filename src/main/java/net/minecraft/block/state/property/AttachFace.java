package net.minecraft.block.state.property;

import net.minecraft.util.StringSerializable;

public enum AttachFace implements StringSerializable {
    FLOOR("floor"),
    WALL("wall"),
    CEILING("ceiling");

    private final String name;

    AttachFace(String string) {
        this.name = string;
    }

    @Override
    public String serializeToString() {
        return this.name;
    }
}

