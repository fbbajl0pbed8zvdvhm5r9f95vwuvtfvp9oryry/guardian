package net.minecraft.client.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
public enum ServerListEntry__ResourcePackStatus {
    ENABLED("enabled"),
    DISABLED("disabled"),
    PROMPT("prompt");

    private final Text message;

    ServerListEntry__ResourcePackStatus(String var3) {
        this.message = new TranslatableText("addServer.resourcePack." + var3);
    }

    public Text getMessage() {
        return this.message;
    }
}

