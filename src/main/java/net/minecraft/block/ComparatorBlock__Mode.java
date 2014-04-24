package net.minecraft.block;

public enum ComparatorBlock__Mode {
    COMPARE("compare"),
    SUBTRACT("subtract");

    private final String key;

    ComparatorBlock__Mode(String var3) {
        this.key = var3;
    }

    @Override
    public String toString() {
        return this.key;
    }
}

