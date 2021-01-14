package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class GuiMessage<T> {
    private final int addedTime;
    private final T message;
    private final int id;

    public GuiMessage(int addedTime, T message, int id) {
        this.message = message;
        this.addedTime = addedTime;
        this.id = id;
    }

    public T getMessage() {
        return this.message;
    }

    public int getAddedTime() {
        return this.addedTime;
    }

    public int getId() {
        return this.id;
    }
}

