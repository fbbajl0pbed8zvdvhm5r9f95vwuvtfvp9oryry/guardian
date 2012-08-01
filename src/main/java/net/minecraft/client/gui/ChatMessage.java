package net.minecraft.client.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ChatMessage {
    private final int timeOfCreation;
    private final String text;
    private final int id;

    public ChatMessage(int var1, String var2, int var3) {
        this.text = var2;
        this.timeOfCreation = var1;
        this.id = var3;
    }

    public String getText() {
        return this.text;
    }

    public int getTimeOfCreation() {
        return this.timeOfCreation;
    }

    public int getId() {
        return this.id;
    }
}

