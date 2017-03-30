package net.minecraft.client.gui.chat;

import com.mojang.text2speech.Narrator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.GameOptions;
import net.minecraft.text.MessageType;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
public class NarratorChatListener implements ChatListener {
    private final Narrator narrator = Narrator.getNarrator();

    @Override
    public void handle(MessageType messageType, Text text) {
        if (Minecraft.getInstance().options.f_41612789) {
            this.narrator.say(text.getContent());
        }
    }

    public static void m_10635342(Text text) {
        (new NarratorChatListener()).narrator.say(text.getContent());
    }

    public static void m_87292345() {
        GameOptions gameOptions = Minecraft.getInstance().options;
        if (gameOptions != null) {
            if (gameOptions.f_41612789) {
                m_10635342(new TranslatableText("options.narrator.inactive"));
                gameOptions.f_41612789 = false;
            } else {
                gameOptions.f_41612789 = true;
                m_10635342(new TranslatableText("options.narrator.active"));
            }

            gameOptions.save();
        }
    }
}

