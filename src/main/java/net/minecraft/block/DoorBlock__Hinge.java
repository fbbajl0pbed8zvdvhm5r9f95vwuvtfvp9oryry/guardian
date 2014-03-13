package net.minecraft.block;

enum DoorBlock__Hinge {
    LEFT,
    RIGHT;

    @Override
    public String toString() {
        return this == LEFT ? "left" : "right";
    }
}

