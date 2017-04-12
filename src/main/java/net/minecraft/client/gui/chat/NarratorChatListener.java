package net.minecraft.client.gui.chat;

import com.mojang.text2speech.Narrator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.toast.ToastGui;
import net.minecraft.client.options.GameOptions;
import net.minecraft.text.MessageType;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
public class NarratorChatListener implements ChatListener {
    public static final NarratorChatListener INSTANCE = new NarratorChatListener();
    private final Narrator narrator = Narrator.getNarrator();

    @Override
    public void handle(MessageType messageType, Text text) {
        int i = Minecraft.getInstance().options.narrator;
        if (i != 0) {
            if (i == 1 || i == 2 && messageType == MessageType.CHAT || i == 3 && messageType == MessageType.SYSTEM) {
                this.narrator.say(text.getContent());
            }
        }
    }

    public void updateStatus(int i) {
        GameOptions gameOptions = Minecraft.getInstance().options;
        if (gameOptions != null) {
            gameOptions.narrator = i % GameOptions.NARRATOR_SETTINGS.length;
            this.narrator.clear();
            String string = new TranslatableText("options.narrator").getContent();
            this.narrator.say(string + " : " + new TranslatableText(GameOptions.NARRATOR_SETTINGS[gameOptions.narrator]).getString());
            ToastGui toastGui = Minecraft.getInstance().getToasts();
            if (gameOptions.narrator == 0) {
                toastGui.m_13129244(ToastGui.Type.NARRATOR_TOGGLE, new TranslatableText("narrator.toast.disabled"), null);
            } else {
                toastGui.m_13129244(
                    ToastGui.Type.NARRATOR_TOGGLE,
                    new TranslatableText("narrator.toast.enabled"),
                    new TranslatableText(GameOptions.NARRATOR_SETTINGS[gameOptions.narrator])
                );
            }

            gameOptions.save();
        }
    }

    public void m_20859481() {
        GameOptions gameOptions = Minecraft.getInstance().options;
        if (gameOptions != null) {
            this.updateStatus((gameOptions.narrator + 1) % GameOptions.NARRATOR_SETTINGS.length);
        }
    }
}

