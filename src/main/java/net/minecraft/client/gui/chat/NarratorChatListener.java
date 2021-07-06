package net.minecraft.client.gui.chat;

import com.mojang.text2speech.Narrator;
import java.util.UUID;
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
    public static final Component NO_TITLE = TextComponent.EMPTY;
    private static final Logger LOGGER = LogManager.getLogger();
    public static final NarratorChatListener INSTANCE = new NarratorChatListener();
    private final Narrator narrator = Narrator.getNarrator();

    /**
     * Called whenever this listener receives a chat message, if this listener is registered to the given type in {@link net.minecraft.client.gui.GuiIngame#chatListeners chatListeners}
     */
    @Override
    public void handle(ChatType chatType, Component message, UUID sender) {
        NarratorStatus narratorStatus = getStatus();
        if (narratorStatus != NarratorStatus.OFF) {
            if (!this.narrator.active()) {
                this.logNarratedMessage(message.getString());
            } else {
                if (narratorStatus == NarratorStatus.ALL
                    || narratorStatus == NarratorStatus.CHAT && chatType == ChatType.CHAT
                    || narratorStatus == NarratorStatus.SYSTEM && chatType == ChatType.SYSTEM) {
                    Component component;
                    if (message instanceof TranslatableComponent && "chat.type.text".equals(((TranslatableComponent)message).getKey())) {
                        component = new TranslatableComponent("chat.type.text.narrate", ((TranslatableComponent)message).getArgs());
                    } else {
                        component = message;
                    }

                    String string = component.getString();
                    this.logNarratedMessage(string);
                    this.narrator.say(string, chatType.shouldInterrupt());
                }
            }
        }
    }

    public void sayNow(Component message) {
        this.sayNow(message.getString());
    }

    public void sayNow(String message) {
        NarratorStatus narratorStatus = getStatus();
        if (narratorStatus != NarratorStatus.OFF && narratorStatus != NarratorStatus.CHAT && !message.isEmpty()) {
            this.logNarratedMessage(message);
            if (this.narrator.active()) {
                this.narrator.clear();
                this.narrator.say(message, true);
            }
        }
    }

    private static NarratorStatus getStatus() {
        return Minecraft.getInstance().options.narratorStatus;
    }

    private void logNarratedMessage(String message) {
        if (SharedConstants.IS_RUNNING_IN_IDE) {
            LOGGER.debug("Narrating: {}", message.replaceAll("\n", "\\\\n"));
        }
    }

    public void updateNarratorStatus(NarratorStatus status) {
        this.clear();
        this.narrator.say(new TranslatableComponent("options.narrator").append(" : ").append(status.getName()).getString(), true);
        ToastComponent toastComponent = Minecraft.getInstance().getToasts();
        if (this.narrator.active()) {
            if (status == NarratorStatus.OFF) {
                SystemToast.addOrUpdate(toastComponent, SystemToast.SystemToastIds.NARRATOR_TOGGLE, new TranslatableComponent("narrator.toast.disabled"), null);
            } else {
                SystemToast.addOrUpdate(
                    toastComponent, SystemToast.SystemToastIds.NARRATOR_TOGGLE, new TranslatableComponent("narrator.toast.enabled"), status.getName()
                );
            }
        } else {
            SystemToast.addOrUpdate(
                toastComponent,
                SystemToast.SystemToastIds.NARRATOR_TOGGLE,
                new TranslatableComponent("narrator.toast.disabled"),
                new TranslatableComponent("options.narrator.notavailable")
            );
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

