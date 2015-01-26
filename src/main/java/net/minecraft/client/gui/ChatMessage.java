package net.minecraft.client.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class ChatMessage {
    private final int timeOfCreation;
    private final Text text;
    private final int id;

    public ChatMessage(int i, Text text, int j) {
        this.text = text;
        this.timeOfCreation = i;
        this.id = j;
    }

    public Text getText() {
        return this.text;
    }

    public int getTimeOfCreation() {
        return this.timeOfCreation;
    }

    public int getId() {
        return this.id;
    }
}

