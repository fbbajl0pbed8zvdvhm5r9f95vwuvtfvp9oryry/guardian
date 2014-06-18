package net.minecraft.block;

public enum PistonHeadBlock__Type {
    DEFAULT("default"),
    STICKY("sticky");

    private final String key;

    PistonHeadBlock__Type(String var3) {
        this.key = var3;
    }

    @Override
    public String toString() {
        return this.key;
    }
}

