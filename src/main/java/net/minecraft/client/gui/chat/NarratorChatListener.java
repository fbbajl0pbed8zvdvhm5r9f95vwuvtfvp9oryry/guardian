package net.minecraft.client.gui.chat;

import com.mojang.text2speech.Narrator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.NarratorStatus;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class NarratorChatListener implements ChatListener {
    public static final Component NO_TITLE = new TextComponent("");
    private static final Logger LOGGER = LogManager.getLogger();
    public static final NarratorChatListener INSTANCE = new NarratorChatListener();
    private final Narrator narrator = Narrator.getNarrator();

    public void handle(ChatType chatType, Component component) {
        NarratorStatus narratorStatus = getStatus();
        if (narratorStatus != NarratorStatus.OFF && this.narrator.active()) {
            if (narratorStatus == NarratorStatus.ALL || narratorStatus == NarratorStatus.CHAT && chatType == ChatType.CHAT || narratorStatus == NarratorStatus.SYSTEM && chatType == ChatType.SYSTEM) {
                Object component3;
                if (component instanceof TranslatableComponent && "chat.type.text".equals(((TranslatableComponent)component).getKey())) {
                    component3 = new TranslatableComponent("chat.type.text.narrate", ((TranslatableComponent)component).getArgs());
                } else {
                    component3 = component;
                }

                this.doSay(chatType.shouldInterrupt(), ((Component)component3).getString());
            }

        }
    }

    public void sayNow(String string) {
        NarratorStatus narratorStatus = getStatus();
        if (this.narrator.active() && narratorStatus != NarratorStatus.OFF && narratorStatus != NarratorStatus.CHAT && !string.isEmpty()) {
            this.narrator.clear();
            this.doSay(true, string);
        }

    }

    private static NarratorStatus getStatus() {
        return Minecraft.getInstance().options.narratorStatus;
    }

    private void doSay(boolean bl, String string) {
        if (SharedConstants.IS_RUNNING_IN_IDE) {
            LOGGER.debug((String)"Narrating: {}", (Object)string);
        }

        this.narrator.say(string, bl);
    }

    public void updateNarratorStatus(NarratorStatus narratorStatus) {
        this.clear();
        this.narrator.say((new TranslatableComponent("options.narrator", new Object[0])).getString() + " : " + (new TranslatableComponent(narratorStatus.getKey(), new Object[0])).getString(), true);
        ToastComponent toastComponent = Minecraft.getInstance().getToasts();
        if (this.narrator.active()) {
            if (narratorStatus == NarratorStatus.OFF) {
                SystemToast.addOrUpdate(toastComponent, SystemToast.SystemToastIds.NARRATOR_TOGGLE, new TranslatableComponent("narrator.toast.disabled", new Object[0]), (Component)null);
            } else {
                SystemToast.addOrUpdate(toastComponent, SystemToast.SystemToastIds.NARRATOR_TOGGLE, new TranslatableComponent("narrator.toast.enabled", new Object[0]), new TranslatableComponent(narratorStatus.getKey(), new Object[0]));
            }
        } else {
            SystemToast.addOrUpdate(toastComponent, SystemToast.SystemToastIds.NARRATOR_TOGGLE, new TranslatableComponent("narrator.toast.disabled", new Object[0]), new TranslatableComponent("options.narrator.notavailable", new Object[0]));
        }

    }

    public boolean isActive() {
        return this.narrator.active();
    }

    public void clear() {
        if (getStatus() != NarratorStatus.OFF && this.narrator.active()) {
            this.narrator.clear();
        }
    }

    public void destroy() {
        this.narrator.destroy();
    }
}

