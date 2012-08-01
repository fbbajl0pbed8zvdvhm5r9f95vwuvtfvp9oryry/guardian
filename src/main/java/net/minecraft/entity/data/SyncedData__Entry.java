package net.minecraft.entity.data;

public class SyncedData__Entry {
    private final int type;
    private final int id;
    private Object value;
    private boolean dirty;

    public SyncedData__Entry(int var1, int var2, Object var3) {
        this.id = var2;
        this.value = var3;
        this.type = var1;
        this.dirty = true;
    }

    public int getId() {
        return this.id;
    }

    public void setValue(Object var1) {
        this.value = var1;
    }

    public Object getValue() {
        return this.value;
    }

    public int getType() {
        return this.type;
    }

    public boolean isDirty() {
        return this.dirty;
    }

    public void setDirty(boolean var1) {
        this.dirty = var1;
    }
}

