package net.minecraft.block;

enum BedBlock__Part {
    HEAD("head"),
    FOOT("foot");

    private final String key;

    BedBlock__Part(String var3) {
        this.key = var3;
    }

    @Override
    public String toString() {
        return this.key;
    }
}

