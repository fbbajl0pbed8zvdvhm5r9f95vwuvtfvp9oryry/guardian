package net.minecraft.client.gui.screen.multiplayer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
public enum ServerResourcePackMode {
    ENABLED("enabled"),
    DISABLED("disabled"),
    PROMPT("prompt");

    private final Text text;

    ServerResourcePackMode(String var3) {
        this.text = new TranslatableText("addServer.resourcePack." + var3);
    }

    public Text getText() {
        return this.text;
    }
}

