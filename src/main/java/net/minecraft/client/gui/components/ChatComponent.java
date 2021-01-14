package net.minecraft.client.gui.components;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ChatComponent extends GuiComponent {
    private static final Logger LOGGER = LogManager.getLogger();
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
    private long lastMessage = 0L;

    public ChatComponent(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void render(PoseStack poseStack, int i) {
        if (!this.isChatHidden()) {
            this.processPendingMessages();
            int j = this.getLinesPerPage();
            int k = this.trimmedMessages.size();
            if (k > 0) {
                boolean bl = false;
                if (this.isChatFocused()) {
                    bl = true;
                }

                double d = this.getScale();
                int l = Mth.ceil(this.getWidth() / d);
                RenderSystem.pushMatrix();
                RenderSystem.translatef(2.0F, 8.0F, 0.0F);
                RenderSystem.scaled(d, d, 1.0);
                double e = this.minecraft.options.chatOpacity * 0.9F + 0.1F;
                double f = this.minecraft.options.textBackgroundOpacity;
                double g = 9.0 * (this.minecraft.options.chatLineSpacing + 1.0);
                double h = -8.0 * (this.minecraft.options.chatLineSpacing + 1.0) + 4.0 * this.minecraft.options.chatLineSpacing;
                int m = 0;

                for (int n = 0; n + this.chatScrollbarPos < this.trimmedMessages.size() && n < j; n++) {
                    GuiMessage<FormattedCharSequence> guiMessage = this.trimmedMessages.get(n + this.chatScrollbarPos);
                    if (guiMessage != null) {
                        int o = i - guiMessage.getAddedTime();
                        if (o < 200 || bl) {
                            double p = bl ? 1.0 : getTimeFactor(o);
                            int q = (int)(255.0 * p * e);
                            int r = (int)(255.0 * p * f);
                            m++;
                            if (q > 3) {
                                int s = 0;
                                double t = -n * g;
                                poseStack.pushPose();
                                poseStack.translate(0.0, 0.0, 50.0);
                                fill(poseStack, -2, (int)(t - g), 0 + l + 4, (int)t, r << 24);
                                RenderSystem.enableBlend();
                                poseStack.translate(0.0, 0.0, 50.0);
                                this.minecraft.font.drawShadow(poseStack, guiMessage.getMessage(), 0.0F, (int)(t + h), 16777215 + (q << 24));
                                RenderSystem.disableAlphaTest();
                                RenderSystem.disableBlend();
                                poseStack.popPose();
                            }
                        }
                    }
                }

                if (!this.chatQueue.isEmpty()) {
                    int u = (int)(128.0 * e);
                    int v = (int)(255.0 * f);
                    poseStack.pushPose();
                    poseStack.translate(0.0, 0.0, 50.0);
                    fill(poseStack, -2, 0, l + 4, 9, v << 24);
                    RenderSystem.enableBlend();
                    poseStack.translate(0.0, 0.0, 50.0);
                    this.minecraft.font.drawShadow(poseStack, new TranslatableComponent("chat.queue", this.chatQueue.size()), 0.0F, 1.0F, 16777215 + (u << 24));
                    poseStack.popPose();
                    RenderSystem.disableAlphaTest();
                    RenderSystem.disableBlend();
                }

                if (bl) {
                    int w = 9;
                    RenderSystem.translatef(-3.0F, 0.0F, 0.0F);
                    int x = k * w + k;
                    int y = m * w + m;
                    int z = this.chatScrollbarPos * y / k;
                    int ab = y * y / x;
                    if (x != y) {
                        int bb = z > 0 ? 170 : 96;
                        int cb = this.newMessageSinceScroll ? 13382451 : 3355562;
                        fill(poseStack, 0, -z, 2, -z - ab, cb + (bb << 24));
                        fill(poseStack, 2, -z, 1, -z - ab, 13421772 + (bb << 24));
                    }
                }

                RenderSystem.popMatrix();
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

    private void addMessage(Component message, int i, int j, boolean bl) {
        if (i != 0) {
            this.removeById(i);
        }

        int k = Mth.floor(this.getWidth() / this.getScale());
        List<FormattedCharSequence> list = ComponentRenderUtils.wrapComponents(message, k, this.minecraft.font);
        boolean bl2 = this.isChatFocused();

        for (FormattedCharSequence formattedCharSequence : list) {
            if (bl2 && this.chatScrollbarPos > 0) {
                this.newMessageSinceScroll = true;
                this.scrollChat(1.0);
            }

            this.trimmedMessages.add(0, new GuiMessage<>(j, formattedCharSequence, i));
        }

        while (this.trimmedMessages.size() > 100) {
            this.trimmedMessages.remove(this.trimmedMessages.size() - 1);
        }

        if (!bl) {
            this.allMessages.add(0, new GuiMessage<>(j, message, i));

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

    public void scrollChat(double posInc) {
        this.chatScrollbarPos = (int)(this.chatScrollbarPos + posInc);
        int i = this.trimmedMessages.size();
        if (this.chatScrollbarPos > i - this.getLinesPerPage()) {
            this.chatScrollbarPos = i - this.getLinesPerPage();
        }

        if (this.chatScrollbarPos <= 0) {
            this.chatScrollbarPos = 0;
            this.newMessageSinceScroll = false;
        }
    }

    public boolean handleChatQueueClicked(double d, double e) {
        if (this.isChatFocused() && !this.minecraft.options.hideGui && !this.isChatHidden() && !this.chatQueue.isEmpty()) {
            double f = d - 2.0;
            double g = this.minecraft.getWindow().getGuiScaledHeight() - e - 40.0;
            if (f <= Mth.floor(this.getWidth() / this.getScale()) && g < 0.0 && g > Mth.floor(-9.0 * this.getScale())) {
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
    public Style getClickedComponentStyleAt(double d, double e) {
        if (this.isChatFocused() && !this.minecraft.options.hideGui && !this.isChatHidden()) {
            double f = d - 2.0;
            double g = this.minecraft.getWindow().getGuiScaledHeight() - e - 40.0;
            f = Mth.floor(f / this.getScale());
            g = Mth.floor(g / (this.getScale() * (this.minecraft.options.chatLineSpacing + 1.0)));
            if (!(f < 0.0) && !(g < 0.0)) {
                int i = Math.min(this.getLinesPerPage(), this.trimmedMessages.size());
                if (f <= Mth.floor(this.getWidth() / this.getScale()) && g < 9 * i + i) {
                    int j = (int)(g / 9.0 + this.chatScrollbarPos);
                    if (j >= 0 && j < this.trimmedMessages.size()) {
                        GuiMessage<FormattedCharSequence> guiMessage = this.trimmedMessages.get(j);
                        return this.minecraft.font.getSplitter().componentStyleAtWidth(guiMessage.getMessage(), (int)f);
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

    public static int getWidth(double d) {
        int i = 320;
        int j = 40;
        return Mth.floor(d * 280.0 + 40.0);
    }

    public static int getHeight(double d) {
        int i = 180;
        int j = 20;
        return Mth.floor(d * 160.0 + 20.0);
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

