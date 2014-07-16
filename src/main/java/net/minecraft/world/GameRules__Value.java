package net.minecraft.world;

class GameRules__Value {
    private String value;
    private boolean booleanValue;
    private int intValue;
    private double doubleValue;

    public GameRules__Value(String var1) {
        this.set(var1);
    }

    public void set(String var1) {
        this.value = var1;
        this.booleanValue = Boolean.parseBoolean(var1);
        this.intValue = this.booleanValue ? 1 : 0;

        try {
            this.intValue = Integer.parseInt(var1);
        } catch (NumberFormatException var4) {
        }

        try {
            this.doubleValue = Double.parseDouble(var1);
        } catch (NumberFormatException var3) {
        }
    }

    public String get() {
        return this.value;
    }

    public boolean getBoolean() {
        return this.booleanValue;
    }

    public int getInt() {
        return this.intValue;
    }
}

