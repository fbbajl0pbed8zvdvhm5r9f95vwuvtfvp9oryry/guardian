package net.minecraft.client.gui.chat;

import com.mojang.text2speech.Narrator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.toast.SystemToast;
import net.minecraft.client.gui.toast.ToastGui;
import net.minecraft.client.options.NarratorMode;
import net.minecraft.text.LiteralText;
import net.minecraft.text.MessageType;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class NarratorChatListener implements ChatListener {
    public static final Text f_24725610 = new LiteralText("");
    private static final Logger f_26448857 = LogManager.getLogger();
    public static final NarratorChatListener INSTANCE = new NarratorChatListener();
    private final Narrator narrator = Narrator.getNarrator();

    @Override
    public void handle(MessageType messageType, Text text) {
        NarratorMode narratorMode = m_88688296();
        if (narratorMode != NarratorMode.OFF && this.narrator.active()) {
            if (narratorMode == NarratorMode.ALL
                || narratorMode == NarratorMode.CHAT && messageType == MessageType.CHAT
                || narratorMode == NarratorMode.SYSTEM && messageType == MessageType.SYSTEM) {
                Text text2;
                if (text instanceof TranslatableText && "chat.type.text".equals(((TranslatableText)text).getKey())) {
                    text2 = new TranslatableText("chat.type.text.narrate", ((TranslatableText)text).getArgs());
                } else {
                    text2 = text;
                }

                this.m_44343934(messageType.m_58142419(), text2.getString());
            }
        }
    }

    public void m_23498058(String string) {
        NarratorMode narratorMode = m_88688296();
        if (this.narrator.active() && narratorMode != NarratorMode.OFF && narratorMode != NarratorMode.CHAT && !string.isEmpty()) {
            this.narrator.clear();
            this.m_44343934(true, string);
        }
    }

    private static NarratorMode m_88688296() {
        return Minecraft.getInstance().options.narrator;
    }

    private void m_44343934(boolean bl, String string) {
        if (SharedConstants.isDevelopment) {
            f_26448857.debug("Narrating: {}", string);
        }

        this.narrator.say(string, bl);
    }

    public void updateStatus(NarratorMode narratorMode) {
        this.clear();
        this.narrator.say(new TranslatableText("options.narrator").getString() + " : " + new TranslatableText(narratorMode.getKey()).getString(), true);
        ToastGui toastGui = Minecraft.getInstance().getToasts();
        if (this.narrator.active()) {
            if (narratorMode == NarratorMode.OFF) {
                SystemToast.addOrUpdate(toastGui, SystemToast.Type.NARRATOR_TOGGLE, new TranslatableText("narrator.toast.disabled"), null);
            } else {
                SystemToast.addOrUpdate(
                    toastGui, SystemToast.Type.NARRATOR_TOGGLE, new TranslatableText("narrator.toast.enabled"), new TranslatableText(narratorMode.getKey())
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
        if (m_88688296() != NarratorMode.OFF && this.narrator.active()) {
            this.narrator.clear();
        }
    }

    public void m_03366544() {
        this.narrator.destroy();
    }
}

