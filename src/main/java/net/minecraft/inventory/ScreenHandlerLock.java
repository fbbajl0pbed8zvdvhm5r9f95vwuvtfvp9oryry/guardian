package net.minecraft.inventory;

import net.minecraft.nbt.NbtCompound;

public class ScreenHandlerLock {
    public static final ScreenHandlerLock NONE = new ScreenHandlerLock("");
    private final String key;

    public ScreenHandlerLock(String var1) {
        this.key = var1;
    }

    public boolean hasLock() {
        return this.key == null || this.key.isEmpty();
    }

    public String getKey() {
        return this.key;
    }

    /**
     * Inserts the key string of this lock into the {@code Lock} key of the compound tag.
     */
    public void toNbt(NbtCompound var1) {
        var1.putString("Lock", this.key);
    }

    /**
     * Creates a new {@code ScreenHandlerLock} from the {@code Lock} key of the compound tag.
     * <p>
     * If the {@code Lock} key is not present, returns an empty lock.
     */
    public static ScreenHandlerLock fromNbt(NbtCompound var0) {
        if (var0.contains("Lock", 8)) {
            String var1 = var0.getString("Lock");
            return new ScreenHandlerLock(var1);
        } else {
            return NONE;
        }
    }
}

