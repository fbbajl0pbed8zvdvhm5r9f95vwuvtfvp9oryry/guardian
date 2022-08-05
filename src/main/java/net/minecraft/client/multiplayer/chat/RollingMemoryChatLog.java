package net.minecraft.client.multiplayer.chat;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RollingMemoryChatLog implements ChatLog {
    private final LoggedChatEvent[] buffer;
    private int newestId = -1;
    private int oldestId = -1;

    public RollingMemoryChatLog(int size) {
        this.buffer = new LoggedChatEvent[size];
    }

    @Override
    public void push(LoggedChatEvent event) {
        int i = this.nextId();
        this.buffer[this.index(i)] = event;
    }

    private int nextId() {
        int i = ++this.newestId;
        if (i >= this.buffer.length) {
            this.oldestId++;
        } else {
            this.oldestId = 0;
        }

        return i;
    }

    @Nullable
    @Override
    public LoggedChatEvent lookup(int id) {
        return this.contains(id) ? this.buffer[this.index(id)] : null;
    }

    private int index(int id) {
        return id % this.buffer.length;
    }

    @Override
    public boolean contains(int id) {
        return id >= this.oldestId && id <= this.newestId;
    }

    @Override
    public int offset(int id, int offset) {
        int i = id + offset;
        return this.contains(i) ? i : -1;
    }

    @Override
    public int newest() {
        return this.newestId;
    }

    @Override
    public int oldest() {
        return this.oldestId;
    }
}

