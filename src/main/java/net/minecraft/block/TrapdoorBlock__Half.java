package net.minecraft.block;

public enum TrapdoorBlock__Half {
    TOP("top"),
    BOTTOM("bottom");

    private final String key;

    TrapdoorBlock__Half(String var3) {
        this.key = var3;
    }

    @Override
    public String toString() {
        return this.key;
    }
}

