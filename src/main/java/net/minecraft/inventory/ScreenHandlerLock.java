package net.minecraft.inventory;

import javax.annotation.concurrent.Immutable;
import net.minecraft.nbt.NbtCompound;

@Immutable
public class ScreenHandlerLock {
    public static final ScreenHandlerLock NONE = new ScreenHandlerLock("");
    private final String key;

    public ScreenHandlerLock(String string) {
        this.key = string;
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
    public void toNbt(NbtCompound nbt) {
        nbt.putString("Lock", this.key);
    }

    /**
     * Creates a new {@code ScreenHandlerLock} from the {@code Lock} key of the compound tag.
     * <p>
     * If the {@code Lock} key is not present, returns an empty lock.
     */
    public static ScreenHandlerLock fromNbt(NbtCompound nbt) {
        if (nbt.contains("Lock", 8)) {
            String string = nbt.getString("Lock");
            return new ScreenHandlerLock(string);
        } else {
            return NONE;
        }
    }
}

