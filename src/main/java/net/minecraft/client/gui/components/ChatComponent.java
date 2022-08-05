package net.minecraft.client.gui.components;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.ChatVisiblity;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class ChatComponent extends GuiComponent {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAX_CHAT_HISTORY = 100;
    private static final int MESSAGE_NOT_FOUND = -1;
    private static final int MESSAGE_INDENT = 4;
    private static final int MESSAGE_TAG_MARGIN_LEFT = 4;
    private final Minecraft minecraft;
    /**
     * A list of messages previously sent through the chat GUI
     */
    private final List<String> recentChat = Lists.newArrayList();
    /**
     * Chat lines to be displayed in the chat box
     */
    private final List<GuiMessage> allMessages = Lists.newArrayList();
    /**
     * List of the ChatLines currently drawn
     */
    private final List<GuiMessage.Line> trimmedMessages = Lists.newArrayList();
    private int chatScrollbarPos;
    private boolean newMessageSinceScroll;

    public ChatComponent(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void render(PoseStack poseStack, int tickCount) {
        if (!this.isChatHidden()) {
            int i = this.getLinesPerPage();
            int j = this.trimmedMessages.size();
            if (j > 0) {
                boolean bl = this.isChatFocused();
                float f = (float)this.getScale();
                int k = Mth.ceil(this.getWidth() / f);
                poseStack.pushPose();
                poseStack.translate(4.0, 8.0, 0.0);
                poseStack.scale(f, f, 1.0F);
                double d = this.minecraft.options.chatOpacity().get() * 0.9F + 0.1F;
                double e = this.minecraft.options.textBackgroundOpacity().get();
                double g = this.minecraft.options.chatLineSpacing().get();
                int l = this.getLineHeight();
                double h = -8.0 * (g + 1.0) + 4.0 * g;
                int m = 0;

                for (int n = 0; n + this.chatScrollbarPos < this.trimmedMessages.size() && n < i; n++) {
                    GuiMessage.Line line = this.trimmedMessages.get(n + this.chatScrollbarPos);
                    if (line != null) {
                        int o = tickCount - line.addedTime();
                        if (o < 200 || bl) {
                            double p = bl ? 1.0 : getTimeFactor(o);
                            int q = (int)(255.0 * p * d);
                            int r = (int)(255.0 * p * e);
                            m++;
                            if (q > 3) {
                                int s = 0;
                                int t = -n * l;
                                int u = (int)(t + h);
                                poseStack.pushPose();
                                poseStack.translate(0.0, 0.0, 50.0);
                                fill(poseStack, -4, t - l, 0 + k + 4 + 4, t, r << 24);
                                GuiMessageTag guiMessageTag = line.tag();
                                if (guiMessageTag != null) {
                                    int v = guiMessageTag.indicatorColor() | q << 24;
                                    fill(poseStack, -4, t - l, -2, t, v);
                                    if (bl && line.endOfEntry() && guiMessageTag.icon() != null) {
                                        int w = this.getTagIconLeft(line);
                                        int x = u + 9;
                                        this.drawTagIcon(poseStack, w, x, guiMessageTag.icon());
                                    }
                                }

                                RenderSystem.enableBlend();
                                poseStack.translate(0.0, 0.0, 50.0);
                                this.minecraft.font.drawShadow(poseStack, line.content(), 0.0F, u, 16777215 + (q << 24));
                                RenderSystem.disableBlend();
                                poseStack.popPose();
                            }
                        }
                    }
                }

                long y = this.minecraft.getChatListener().queueSize();
                if (y > 0L) {
                    int z = (int)(128.0 * d);
                    int ab = (int)(255.0 * e);
                    poseStack.pushPose();
                    poseStack.translate(0.0, 0.0, 50.0);
                    fill(poseStack, -2, 0, k + 4, 9, ab << 24);
                    RenderSystem.enableBlend();
                    poseStack.translate(0.0, 0.0, 50.0);
                    this.minecraft.font.drawShadow(poseStack, Component.translatable("chat.queue", y), 0.0F, 1.0F, 16777215 + (z << 24));
                    poseStack.popPose();
                    RenderSystem.disableBlend();
                }

                if (bl) {
                    int bb = this.getLineHeight();
                    int cb = j * bb;
                    int db = m * bb;
                    int eb = this.chatScrollbarPos * db / j;
                    int fb = db * db / cb;
                    if (cb != db) {
                        int gb = eb > 0 ? 170 : 96;
                        int hb = this.newMessageSinceScroll ? 13382451 : 3355562;
                        int ib = k + 4;
                        fill(poseStack, ib, -eb, ib + 2, -eb - fb, hb + (gb << 24));
                        fill(poseStack, ib + 2, -eb, ib + 1, -eb - fb, 13421772 + (gb << 24));
                    }
                }

                poseStack.popPose();
            }
        }
    }

    private void drawTagIcon(PoseStack poseStack, int left, int bottom, GuiMessageTag.Icon tagIcon) {
        int i = bottom - tagIcon.height - 1;
        tagIcon.draw(poseStack, left, i);
    }

    private int getTagIconLeft(GuiMessage.Line line) {
        return this.minecraft.font.width(line.content()) + 4;
    }

    private boolean isChatHidden() {
        return this.minecraft.options.chatVisibility().get() == ChatVisiblity.HIDDEN;
    }

    private static double getTimeFactor(int counter) {
        double d = counter / 200.0;
        d = 1.0 - d;
        d *= 10.0;
        d = Mth.clamp(d, 0.0, 1.0);
        return d * d;
    }

    /**
     * Clears the chat.
     * 
     * @param clearSentMsgHistory Whether to clear the user's sent message history
     */
    public void clearMessages(boolean clearSentMsgHistory) {
        this.minecraft.getChatListener().clearQueue();
        this.trimmedMessages.clear();
        this.allMessages.clear();
        if (clearSentMsgHistory) {
            this.recentChat.clear();
        }
    }

    public void addMessage(Component chatComponent) {
        this.addMessage(chatComponent, null, GuiMessageTag.system());
    }

    public void addMessage(Component chatComponent, @Nullable MessageSignature headerSignature, @Nullable GuiMessageTag tag) {
        this.addMessage(chatComponent, headerSignature, this.minecraft.gui.getGuiTicks(), tag, false);
    }

    private void logChatMessage(Component chatComponent, @Nullable GuiMessageTag tag) {
        String string = chatComponent.getString().replaceAll("\r", "\\\\r").replaceAll("\n", "\\\\n");
        String string2 = Util.mapNullable(tag, GuiMessageTag::logTag);
        if (string2 != null) {
            LOGGER.info("[{}] [CHAT] {}", string2, string);
        } else {
            LOGGER.info("[CHAT] {}", string);
        }
    }

    private void addMessage(Component chatComponent, @Nullable MessageSignature headerSignature, int addedTime, @Nullable GuiMessageTag tag, boolean onlyTrim) {
        this.logChatMessage(chatComponent, tag);
        int i = Mth.floor(this.getWidth() / this.getScale());
        if (tag != null && tag.icon() != null) {
            i -= tag.icon().width + 4 + 2;
        }

        List<FormattedCharSequence> list = ComponentRenderUtils.wrapComponents(chatComponent, i, this.minecraft.font);
        boolean bl = this.isChatFocused();

        for (int j = 0; j < list.size(); j++) {
            FormattedCharSequence formattedCharSequence = list.get(j);
            if (bl && this.chatScrollbarPos > 0) {
                this.newMessageSinceScroll = true;
                this.scrollChat(1);
            }

            boolean bl2 = j == list.size() - 1;
            this.trimmedMessages.add(0, new GuiMessage.Line(addedTime, formattedCharSequence, tag, bl2));
        }

        while (this.trimmedMessages.size() > 100) {
            this.trimmedMessages.remove(this.trimmedMessages.size() - 1);
        }

        if (!onlyTrim) {
            this.allMessages.add(0, new GuiMessage(addedTime, chatComponent, headerSignature, tag));

            while (this.allMessages.size() > 100) {
                this.allMessages.remove(this.allMessages.size() - 1);
            }
        }
    }

    public void deleteMessage(MessageSignature messageSignature) {
        Iterator<GuiMessage> iterator = this.allMessages.iterator();

        while (iterator.hasNext()) {
            MessageSignature messageSignature2 = iterator.next().headerSignature();
            if (messageSignature2 != null && messageSignature2.equals(messageSignature)) {
                iterator.remove();
                break;
            }
        }

        this.refreshTrimmedMessage();
    }

    public void rescaleChat() {
        this.resetChatScroll();
        this.refreshTrimmedMessage();
    }

    private void refreshTrimmedMessage() {
        this.trimmedMessages.clear();

        for (int i = this.allMessages.size() - 1; i >= 0; i--) {
            GuiMessage guiMessage = this.allMessages.get(i);
            this.addMessage(guiMessage.content(), guiMessage.headerSignature(), guiMessage.addedTime(), guiMessage.tag(), true);
        }
    }

    /**
     * Gets the list of messages previously sent through the chat GUI
     */
    public List<String> getRecentChat() {
        return this.recentChat;
    }

    /**
     * Adds this string to the list of sent messages, for recall using the up/down arrow keys
     */
    public void addRecentChat(String message) {
        if (this.recentChat.isEmpty() || !this.recentChat.get(this.recentChat.size() - 1).equals(message)) {
            this.recentChat.add(message);
        }
    }

    /**
     * Resets the chat scroll (executed when the GUI is closed, among others)
     */
    public void resetChatScroll() {
        this.chatScrollbarPos = 0;
        this.newMessageSinceScroll = false;
    }

    public void scrollChat(int posInc) {
        this.chatScrollbarPos += posInc;
        int i = this.trimmedMessages.size();
        if (this.chatScrollbarPos > i - this.getLinesPerPage()) {
            this.chatScrollbarPos = i - this.getLinesPerPage();
        }

        if (this.chatScrollbarPos <= 0) {
            this.chatScrollbarPos = 0;
            this.newMessageSinceScroll = false;
        }
    }

    public boolean handleChatQueueClicked(double mouseX, double mouseY) {
        if (this.isChatFocused() && !this.minecraft.options.hideGui && !this.isChatHidden()) {
            ChatListener chatListener = this.minecraft.getChatListener();
            if (chatListener.queueSize() == 0L) {
                return false;
            } else {
                double d = mouseX - 2.0;
                double e = this.minecraft.getWindow().getGuiScaledHeight() - mouseY - 40.0;
                if (d <= Mth.floor(this.getWidth() / this.getScale()) && e < 0.0 && e > Mth.floor(-9.0 * this.getScale())) {
                    chatListener.acceptNextDelayedMessage();
                    return true;
                } else {
                    return false;
                }
            }
        } else {
            return false;
        }
    }

    @Nullable
    public Style getClickedComponentStyleAt(double mouseX, double mouseY) {
        double d = this.screenToChatX(mouseX);
        if (!(d < 0.0) && !(d > Mth.floor(this.getWidth() / this.getScale()))) {
            double e = this.screenToChatY(mouseY);
            int i = this.getMessageIndexAt(e);
            if (i >= 0 && i < this.trimmedMessages.size()) {
                GuiMessage.Line line = this.trimmedMessages.get(i);
                return this.minecraft.font.getSplitter().componentStyleAtWidth(line.content(), Mth.floor(d));
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    @Nullable
    public GuiMessageTag getMessageTagAt(double mouseX, double mouseY) {
        double d = this.screenToChatX(mouseX);
        double e = this.screenToChatY(mouseY);
        int i = this.getMessageIndexAt(e);
        if (i >= 0 && i < this.trimmedMessages.size()) {
            GuiMessage.Line line = this.trimmedMessages.get(i);
            GuiMessageTag guiMessageTag = line.tag();
            if (guiMessageTag != null && this.hasSelectedMessageTag(d, line, guiMessageTag)) {
                return guiMessageTag;
            }
        }

        return null;
    }

    private boolean hasSelectedMessageTag(double d, GuiMessage.Line line, GuiMessageTag guiMessageTag) {
        if (d < 0.0) {
            return true;
        }

        GuiMessageTag.Icon icon = guiMessageTag.icon();
        if (icon == null) {
            return false;
        }

        int i = this.getTagIconLeft(line);
        int j = i + icon.width;
        return d >= i && d <= j;
    }

    private double screenToChatX(double x) {
        return (x - 4.0) / this.getScale();
    }

    private double screenToChatY(double y) {
        double d = this.minecraft.getWindow().getGuiScaledHeight() - y - 40.0;
        return d / (this.getScale() * (this.minecraft.options.chatLineSpacing().get() + 1.0));
    }

    private int getMessageIndexAt(double chatY) {
        if (this.isChatFocused() && !this.minecraft.options.hideGui && !this.isChatHidden()) {
            int i = Math.min(this.getLinesPerPage(), this.trimmedMessages.size());
            if (chatY >= 0.0 && chatY < 9 * i + i) {
                int j = Mth.floor(chatY / 9.0 + this.chatScrollbarPos);
                if (j >= 0 && j < this.trimmedMessages.size()) {
                    return j;
                }
            }

            return -1;
        } else {
            return -1;
        }
    }

    @Nullable
    public ChatScreen getFocusedChat() {
        return this.minecraft.screen instanceof ChatScreen chatScreen ? chatScreen : null;
    }

    /**
     * Returns {@code true} if the chat GUI is open
     */
    private boolean isChatFocused() {
        return this.getFocusedChat() != null;
    }

    public int getWidth() {
        return getWidth(this.minecraft.options.chatWidth().get());
    }

    public int getHeight() {
        return getHeight(this.isChatFocused() ? this.minecraft.options.chatHeightFocused().get() : this.minecraft.options.chatHeightUnfocused().get());
    }

    public double getScale() {
        return this.minecraft.options.chatScale().get();
    }

    public static int getWidth(double width) {
        int i = 320;
        int j = 40;
        return Mth.floor(width * 280.0 + 40.0);
    }

    public static int getHeight(double height) {
        int i = 180;
        int j = 20;
        return Mth.floor(height * 160.0 + 20.0);
    }

    public static double defaultUnfocusedPct() {
        int i = 180;
        int j = 20;
        return 70.0 / (getHeight(1.0) - 20);
    }

    public int getLinesPerPage() {
        return this.getHeight() / this.getLineHeight();
    }

    private int getLineHeight() {
        return (int)(9.0 * (this.minecraft.options.chatLineSpacing().get() + 1.0));
    }
}

