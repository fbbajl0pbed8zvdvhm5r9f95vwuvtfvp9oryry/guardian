package net.minecraft.util.crash;

class CrashReportCategory__Entry {
    private final String key;
    private final String value;

    public CrashReportCategory__Entry(String var1, Object var2) {
        this.key = var1;
        if (var2 == null) {
            this.value = "~~NULL~~";
        } else if (var2 instanceof Throwable) {
            Throwable var3 = (Throwable)var2;
            this.value = "~~ERROR~~ " + var3.getClass().getSimpleName() + ": " + var3.getMessage();
        } else {
            this.value = var2.toString();
        }
    }

    public String getKey() {
        return this.key;
    }

    public String getValue() {
        return this.value;
    }
}

