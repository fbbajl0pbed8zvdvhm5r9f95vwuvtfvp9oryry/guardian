package net.minecraft.client.gui.chat;

import com.mojang.text2speech.Narrator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.toast.SystemToast;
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
        if (i != 0 && this.narrator.active()) {
            if (i == 1 || i == 2 && messageType == MessageType.CHAT || i == 3 && messageType == MessageType.SYSTEM) {
                if (text instanceof TranslatableText && "chat.type.text".equals(((TranslatableText)text).getKey())) {
                    this.narrator.say(new TranslatableText("chat.type.text.narrate", ((TranslatableText)text).getArgs()).getString());
                } else {
                    this.narrator.say(text.getString());
                }
            }
        }
    }

    public void updateStatus(int i) {
        this.narrator.clear();
        this.narrator.say(new TranslatableText("options.narrator").getString() + " : " + new TranslatableText(GameOptions.NARRATOR_SETTINGS[i]).getString());
        ToastGui toastGui = Minecraft.getInstance().getToasts();
        if (this.narrator.active()) {
            if (i == 0) {
                SystemToast.addOrUpdate(toastGui, SystemToast.Type.NARRATOR_TOGGLE, new TranslatableText("narrator.toast.disabled"), null);
            } else {
                SystemToast.addOrUpdate(
                    toastGui,
                    SystemToast.Type.NARRATOR_TOGGLE,
                    new TranslatableText("narrator.toast.enabled"),
                    new TranslatableText(GameOptions.NARRATOR_SETTINGS[i])
                );
            }
        } else {
            SystemToast.addOrUpdate(
                toastGui,
                SystemToast.Type.NARRATOR_TOGGLE,
                new TranslatableText("narrator.toast.disabled"),
                new TranslatableText("options.narrator.notavailable")
            );
        }
    }

    public boolean isActive() {
        return this.narrator.active();
    }

    public void clear() {
        this.narrator.clear();
    }
}

