package net.minecraft.client.gui.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class ChatHudLine {
    private final int creationTick;
    private final Text text;
    private final int id;

    public ChatHudLine(int var1, Text var2, int var3) {
        this.text = var2;
        this.creationTick = var1;
        this.id = var3;
    }

    public Text getText() {
        return this.text;
    }

    public int getCreationTick() {
        return this.creationTick;
    }

    public int getId() {
        return this.id;
    }
}

