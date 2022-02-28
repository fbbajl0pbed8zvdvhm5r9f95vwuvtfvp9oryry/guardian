package net.minecraft.client.gui.components;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import java.util.Deque;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.ChatVisiblity;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class ChatComponent extends GuiComponent {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAX_CHAT_HISTORY = 100;
    private final Minecraft minecraft;
    /**
     * A list of messages previously sent through the chat GUI
     */
    private final List<String> recentChat = Lists.newArrayList();
    /**
     * Chat lines to be displayed in the chat box
     */
    private final List<GuiMessage<Component>> allMessages = Lists.newArrayList();
    /**
     * List of the ChatLines currently drawn
     */
    private final List<GuiMessage<FormattedCharSequence>> trimmedMessages = Lists.newArrayList();
    private final Deque<Component> chatQueue = Queues.newArrayDeque();
    private int chatScrollbarPos;
    private boolean newMessageSinceScroll;
    private long lastMessage;

    public ChatComponent(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void render(PoseStack poseStack, int tickCount) {
        if (!this.isChatHidden()) {
            this.processPendingMessages();
            int i = this.getLinesPerPage();
            int j = this.trimmedMessages.size();
            if (j > 0) {
                boolean bl = false;
                if (this.isChatFocused()) {
                    bl = true;
                }

                float f = (float)this.getScale();
                int k = Mth.ceil(this.getWidth() / f);
                poseStack.pushPose();
                poseStack.translate(4.0, 8.0, 0.0);
                poseStack.scale(f, f, 1.0F);
                double d = this.minecraft.options.chatOpacity * 0.9F + 0.1F;
                double e = this.minecraft.options.textBackgroundOpacity;
                double g = 9.0 * (this.minecraft.options.chatLineSpacing + 1.0);
                double h = -8.0 * (this.minecraft.options.chatLineSpacing + 1.0) + 4.0 * this.minecraft.options.chatLineSpacing;
                int l = 0;

                for (int m = 0; m + this.chatScrollbarPos < this.trimmedMessages.size() && m < i; m++) {
                    GuiMessage<FormattedCharSequence> guiMessage = this.trimmedMessages.get(m + this.chatScrollbarPos);
                    if (guiMessage != null) {
                        int n = tickCount - guiMessage.getAddedTime();
                        if (n < 200 || bl) {
                            double o = bl ? 1.0 : getTimeFactor(n);
                            int p = (int)(255.0 * o * d);
                            int q = (int)(255.0 * o * e);
                            l++;
                            if (p > 3) {
                                int r = 0;
                                double s = -m * g;
                                poseStack.pushPose();
                                poseStack.translate(0.0, 0.0, 50.0);
                                fill(poseStack, -4, (int)(s - g), 0 + k + 4, (int)s, q << 24);
                                RenderSystem.enableBlend();
                                poseStack.translate(0.0, 0.0, 50.0);
                                this.minecraft.font.drawShadow(poseStack, guiMessage.getMessage(), 0.0F, (int)(s + h), 16777215 + (p << 24));
                                RenderSystem.disableBlend();
                                poseStack.popPose();
                            }
                        }
                    }
                }

                if (!this.chatQueue.isEmpty()) {
                    int t = (int)(128.0 * d);
                    int u = (int)(255.0 * e);
                    poseStack.pushPose();
                    poseStack.translate(0.0, 0.0, 50.0);
                    fill(poseStack, -2, 0, k + 4, 9, u << 24);
                    RenderSystem.enableBlend();
                    poseStack.translate(0.0, 0.0, 50.0);
                    this.minecraft.font.drawShadow(poseStack, new TranslatableComponent("chat.queue", this.chatQueue.size()), 0.0F, 1.0F, 16777215 + (t << 24));
                    poseStack.popPose();
                    RenderSystem.disableBlend();
                }

                if (bl) {
                    int v = 9;
                    int w = j * v;
                    int x = l * v;
                    int y = this.chatScrollbarPos * x / j;
                    int z = x * x / w;
                    if (w != x) {
                        int ab = y > 0 ? 170 : 96;
                        int bb = this.newMessageSinceScroll ? 13382451 : 3355562;
                        poseStack.translate(-4.0, 0.0, 0.0);
                        fill(poseStack, 0, -y, 2, -y - z, bb + (ab << 24));
                        fill(poseStack, 2, -y, 1, -y - z, 13421772 + (ab << 24));
                    }
                }

                poseStack.popPose();
            }
        }
    }

    private boolean isChatHidden() {
        return this.minecraft.options.chatVisibility == ChatVisiblity.HIDDEN;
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
     * @param clearSentMsgHistory Whether or not to clear the user's sent message history
     */
    public void clearMessages(boolean clearSentMsgHistory) {
        this.chatQueue.clear();
        this.trimmedMessages.clear();
        this.allMessages.clear();
        if (clearSentMsgHistory) {
            this.recentChat.clear();
        }
    }

    public void addMessage(Component chatComponent) {
        this.addMessage(chatComponent, 0);
    }

    /**
     * prints the ChatComponent to Chat. If the ID is not 0, deletes an existing Chat Line of that ID from the GUI
     */
    private void addMessage(Component chatComponent, int chatLineId) {
        this.addMessage(chatComponent, chatLineId, this.minecraft.gui.getGuiTicks(), false);
        LOGGER.info("[CHAT] {}", chatComponent.getString().replaceAll("\r", "\\\\r").replaceAll("\n", "\\\\n"));
    }

    private void addMessage(Component message, int chatLineId, int i, boolean bl) {
        if (chatLineId != 0) {
            this.removeById(chatLineId);
        }

        int j = Mth.floor(this.getWidth() / this.getScale());
        List<FormattedCharSequence> list = ComponentRenderUtils.wrapComponents(message, j, this.minecraft.font);
        boolean bl2 = this.isChatFocused();

        for (FormattedCharSequence formattedCharSequence : list) {
            if (bl2 && this.chatScrollbarPos > 0) {
                this.newMessageSinceScroll = true;
                this.scrollChat(1);
            }

            this.trimmedMessages.add(0, new GuiMessage<>(i, formattedCharSequence, chatLineId));
        }

        while (this.trimmedMessages.size() > 100) {
            this.trimmedMessages.remove(this.trimmedMessages.size() - 1);
        }

        if (!bl) {
            this.allMessages.add(0, new GuiMessage<>(i, message, chatLineId));

            while (this.allMessages.size() > 100) {
                this.allMessages.remove(this.allMessages.size() - 1);
            }
        }
    }

    public void rescaleChat() {
        this.trimmedMessages.clear();
        this.resetChatScroll();

        for (int i = this.allMessages.size() - 1; i >= 0; i--) {
            GuiMessage<Component> guiMessage = this.allMessages.get(i);
            this.addMessage(guiMessage.getMessage(), guiMessage.getId(), guiMessage.getAddedTime(), true);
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
        if (this.isChatFocused() && !this.minecraft.options.hideGui && !this.isChatHidden() && !this.chatQueue.isEmpty()) {
            double d = mouseX - 2.0;
            double e = this.minecraft.getWindow().getGuiScaledHeight() - mouseY - 40.0;
            if (d <= Mth.floor(this.getWidth() / this.getScale()) && e < 0.0 && e > Mth.floor(-9.0 * this.getScale())) {
                this.addMessage(this.chatQueue.remove());
                this.lastMessage = System.currentTimeMillis();
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    @Nullable
    public Style getClickedComponentStyleAt(double mouseX, double mouseY) {
        if (this.isChatFocused() && !this.minecraft.options.hideGui && !this.isChatHidden()) {
            double d = mouseX - 2.0;
            double e = this.minecraft.getWindow().getGuiScaledHeight() - mouseY - 40.0;
            d = Mth.floor(d / this.getScale());
            e = Mth.floor(e / (this.getScale() * (this.minecraft.options.chatLineSpacing + 1.0)));
            if (!(d < 0.0) && !(e < 0.0)) {
                int i = Math.min(this.getLinesPerPage(), this.trimmedMessages.size());
                if (d <= Mth.floor(this.getWidth() / this.getScale()) && e < 9 * i + i) {
                    int j = (int)(e / 9.0 + this.chatScrollbarPos);
                    if (j >= 0 && j < this.trimmedMessages.size()) {
                        GuiMessage<FormattedCharSequence> guiMessage = this.trimmedMessages.get(j);
                        return this.minecraft.font.getSplitter().componentStyleAtWidth(guiMessage.getMessage(), (int)d);
                    }
                }

                return null;
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    /**
     * Returns true if the chat GUI is open
     */
    private boolean isChatFocused() {
        return this.minecraft.screen instanceof ChatScreen;
    }

    /**
     * finds and deletes a Chat line by ID
     */
    private void removeById(int id) {
        this.trimmedMessages.removeIf(guiMessage -> guiMessage.getId() == id);
        this.allMessages.removeIf(guiMessage -> guiMessage.getId() == id);
    }

    public int getWidth() {
        return getWidth(this.minecraft.options.chatWidth);
    }

    public int getHeight() {
        return getHeight(
            (this.isChatFocused() ? this.minecraft.options.chatHeightFocused : this.minecraft.options.chatHeightUnfocused)
                / (this.minecraft.options.chatLineSpacing + 1.0)
        );
    }

    public double getScale() {
        return this.minecraft.options.chatScale;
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

    public int getLinesPerPage() {
        return this.getHeight() / 9;
    }

    private long getChatRateMillis() {
        return (long)(this.minecraft.options.chatDelay * 1000.0);
    }

    private void processPendingMessages() {
        if (!this.chatQueue.isEmpty()) {
            long l = System.currentTimeMillis();
            if (l - this.lastMessage >= this.getChatRateMillis()) {
                this.addMessage(this.chatQueue.remove());
                this.lastMessage = l;
            }
        }
    }

    public void enqueueMessage(Component message) {
        if (this.minecraft.options.chatDelay <= 0.0) {
            this.addMessage(message);
        } else {
            long l = System.currentTimeMillis();
            if (l - this.lastMessage >= this.getChatRateMillis()) {
                this.addMessage(message);
                this.lastMessage = l;
            } else {
                this.chatQueue.add(message);
            }
        }
    }
}

