package net.minecraft.world;

import net.minecraft.text.Text;

public interface Nameable {
    Text getName();

    boolean hasCustomName();

    default Text getDisplayName() {
        return this.getName();
    }
}

