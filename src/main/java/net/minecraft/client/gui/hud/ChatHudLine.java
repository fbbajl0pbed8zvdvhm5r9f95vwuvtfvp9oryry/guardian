package net.minecraft.client.gui.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ChatHudLine {
    private final int creationTick;
    private final String message;
    private final int id;

    public ChatHudLine(int var1, String var2, int var3) {
        this.message = var2;
        this.creationTick = var1;
        this.id = var3;
    }

    public String getMessage() {
        return this.message;
    }

    public int getCreationTick() {
        return this.creationTick;
    }

    public int getId() {
        return this.id;
    }
}

