package net.minecraft.client;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

@Environment(EnvType.CLIENT)
public record GuiMessage(int addedTime, Component content, @Nullable GuiMessageTag tag) {
    public GuiMessage(int i, Component component, @Nullable GuiMessageTag guiMessageTag) {
        this.addedTime = i;
        this.content = component;
        this.tag = guiMessageTag;
    }

    public int addedTime() {
        return this.addedTime;
    }

    public Component content() {
        return this.content;
    }

    @Nullable
    public GuiMessageTag tag() {
        return this.tag;
    }

    @Environment(EnvType.CLIENT)
    public static record Line(int addedTime, FormattedCharSequence content, @Nullable GuiMessageTag tag, boolean endOfEntry) {
        public Line(int i, FormattedCharSequence formattedCharSequence, @Nullable GuiMessageTag guiMessageTag, boolean bl) {
            this.addedTime = i;
            this.content = formattedCharSequence;
            this.tag = guiMessageTag;
            this.endOfEntry = bl;
        }

        public int addedTime() {
            return this.addedTime;
        }

        public FormattedCharSequence content() {
            return this.content;
        }

        @Nullable
        public GuiMessageTag tag() {
            return this.tag;
        }

        public boolean endOfEntry() {
            return this.endOfEntry;
        }
    }
}

