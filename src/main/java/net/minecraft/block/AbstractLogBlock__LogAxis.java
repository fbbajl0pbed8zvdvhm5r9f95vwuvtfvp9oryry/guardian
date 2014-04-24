package net.minecraft.block;

public enum AbstractLogBlock__LogAxis {
    X("x"),
    Y("y"),
    Z("z"),
    NONE("none");

    private final String key;

    AbstractLogBlock__LogAxis(String var3) {
        this.key = var3;
    }

    @Override
    public String toString() {
        return this.key;
    }
}

