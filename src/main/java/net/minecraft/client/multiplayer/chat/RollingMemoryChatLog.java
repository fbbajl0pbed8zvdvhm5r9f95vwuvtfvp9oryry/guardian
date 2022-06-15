package net.minecraft.client.multiplayer.chat;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class RollingMemoryChatLog implements ChatLog {
    private final LoggedChat[] buffer;
    private int newestId = -1;
    private int oldestId = -1;

    public RollingMemoryChatLog(int i) {
        this.buffer = new LoggedChat[i];
    }

    public void push(LoggedChat loggedChat) {
        int i = this.nextId();
        this.buffer[this.index(i)] = loggedChat;
    }

    private int nextId() {
        int i = ++this.newestId;
        if (i >= this.buffer.length) {
            ++this.oldestId;
        } else {
            this.oldestId = 0;
        }

        return i;
    }

    @Nullable
    public LoggedChat lookup(int i) {
        return this.contains(i) ? this.buffer[this.index(i)] : null;
    }

    private int index(int i) {
        return i % this.buffer.length;
    }

    public boolean contains(int i) {
        return i >= this.oldestId && i <= this.newestId;
    }

    public int offset(int i, int j) {
        int k = i + j;
        return this.contains(k) ? k : -1;
    }

    public int offsetClamped(int i, int j) {
        return Mth.clamp(i + j, this.oldestId, this.newestId);
    }

    public int newest() {
        return this.newestId;
    }

    public int oldest() {
        return this.oldestId;
    }
}

