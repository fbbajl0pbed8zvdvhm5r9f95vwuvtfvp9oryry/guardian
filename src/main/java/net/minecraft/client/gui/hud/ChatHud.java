package net.minecraft.client.gui.hud;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_373;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Window;
import net.minecraft.util.ChatUtil;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ChatHud extends DrawableHelper {
    private final MinecraftClient client;
    private final List messageHistory = new ArrayList();
    private final List messages = new ArrayList();
    private final List visibleMessages = new ArrayList();
    private int scrolledLines;
    private boolean hasUnreadNewMessages;

    public ChatHud(MinecraftClient var1) {
        this.client = var1;
    }

    public void render(int var1) {
        if (this.client.options.chatVisibility != 2) {
            int var2 = this.getVisibleLineCount();
            boolean var3 = false;
            int var4 = 0;
            int var5 = this.visibleMessages.size();
            float var6 = this.client.options.chatOpacity * 0.9F + 0.1F;
            if (var5 > 0) {
                if (this.isChatFocused()) {
                    var3 = true;
                }

                float var7 = this.getChatScale();
                int var8 = MathHelper.ceil(this.getWidth() / var7);
                GL11.glPushMatrix();
                GL11.glTranslatef(2.0F, 20.0F, 0.0F);
                GL11.glScalef(var7, var7, 1.0F);

                for (int var9 = 0; var9 + this.scrolledLines < this.visibleMessages.size() && var9 < var2; var9++) {
                    ChatHudLine var10 = (ChatHudLine)this.visibleMessages.get(var9 + this.scrolledLines);
                    if (var10 != null) {
                        int var11 = var1 - var10.getCreationTick();
                        if (var11 < 200 || var3) {
                            double var12 = var11 / 200.0;
                            var12 = 1.0 - var12;
                            var12 *= 10.0;
                            if (var12 < 0.0) {
                                var12 = 0.0;
                            }

                            if (var12 > 1.0) {
                                var12 = 1.0;
                            }

                            var12 *= var12;
                            int var14 = (int)(255.0 * var12);
                            if (var3) {
                                var14 = 255;
                            }

                            var14 = (int)(var14 * var6);
                            var4++;
                            if (var14 > 3) {
                                byte var15 = 0;
                                int var16 = -var9 * 9;
                                fill(var15, var16 - 9, var15 + var8 + 4, var16, var14 / 2 << 24);
                                GL11.glEnable(3042);
                                String var17 = var10.getMessage();
                                if (!this.client.options.chatColor) {
                                    var17 = ChatUtil.stripTextFormat(var17);
                                }

                                this.client.textRenderer.method_956(var17, var15, var16 - 8, 16777215 + (var14 << 24));
                            }
                        }
                    }
                }

                if (var3) {
                    int var18 = this.client.textRenderer.fontHeight;
                    GL11.glTranslatef(-3.0F, 0.0F, 0.0F);
                    int var19 = var5 * var18 + var5;
                    int var20 = var4 * var18 + var4;
                    int var24 = this.scrolledLines * var20 / var5;
                    int var13 = var20 * var20 / var19;
                    if (var19 != var20) {
                        int var26 = var24 > 0 ? 170 : 96;
                        int var27 = this.hasUnreadNewMessages ? 13382451 : 3355562;
                        fill(0, -var24, 2, -var24 - var13, var27 + (var26 << 24));
                        fill(2, -var24, 1, -var24 - var13, 13421772 + (var26 << 24));
                    }
                }

                GL11.glPopMatrix();
            }
        }
    }

    public void clear() {
        this.visibleMessages.clear();
        this.messages.clear();
        this.messageHistory.clear();
    }

    /**
     * Simply adds a message using {@link ChatHud#addMessage(String, int)}
     */
    public void addMessage(String var1) {
        this.addMessage(var1, 0);
    }

    /**
     * Adds and/or replaces a message.
     * It will replace a message if {@param messageIndex} isn't {@code 0}.
     * @see net.minecraft.client.gui.screen.ChatScreen#showSuggestion (uses addOrReplaceString for showing multiple suggestions)
     * 
     * @param message the message to add to {@link ChatHud#messages}
     * @param messageIndex if this is {@code 0}, the message at this index will be removed
     */
    public void addMessage(String var1, int var2) {
        this.method_4933(var1, var2, this.client.inGameHud.getTicks(), false);
        this.client.getLogManager().info("[CHAT] " + Formatting.strip(var1));
    }

    private void method_4933(String var1, int var2, int var3, boolean var4) {
        boolean var5 = this.isChatFocused();
        boolean var6 = true;
        if (var2 != 0) {
            this.removeMessage(var2);
        }

        for (String var8 : this.client.textRenderer.wrapLines(var1, MathHelper.floor(this.getWidth() / this.getChatScale()))) {
            if (var5 && this.scrolledLines > 0) {
                this.hasUnreadNewMessages = true;
                this.scroll(1);
            }

            if (!var6) {
                var8 = " " + var8;
            }

            var6 = false;
            this.visibleMessages.add(0, new ChatHudLine(var3, var8, var2));
        }

        while (this.visibleMessages.size() > 100) {
            this.visibleMessages.remove(this.visibleMessages.size() - 1);
        }

        if (!var4) {
            this.messages.add(0, new ChatHudLine(var3, var1.trim(), var2));

            while (this.messages.size() > 100) {
                this.messages.remove(this.messages.size() - 1);
            }
        }
    }

    public void reset() {
        this.visibleMessages.clear();
        this.resetScroll();

        for (int var1 = this.messages.size() - 1; var1 >= 0; var1--) {
            ChatHudLine var2 = (ChatHudLine)this.messages.get(var1);
            this.method_4933(var2.getMessage(), var2.getId(), var2.getCreationTick(), true);
        }
    }

    public List getMessageHistory() {
        return this.messageHistory;
    }

    public void addToMessageHistory(String var1) {
        if (this.messageHistory.isEmpty() || !((String)this.messageHistory.get(this.messageHistory.size() - 1)).equals(var1)) {
            this.messageHistory.add(var1);
        }
    }

    public void resetScroll() {
        this.scrolledLines = 0;
        this.hasUnreadNewMessages = false;
    }

    public void scroll(int var1) {
        this.scrolledLines += var1;
        int var2 = this.visibleMessages.size();
        if (this.scrolledLines > var2 - this.getVisibleLineCount()) {
            this.scrolledLines = var2 - this.getVisibleLineCount();
        }

        if (this.scrolledLines <= 0) {
            this.scrolledLines = 0;
            this.hasUnreadNewMessages = false;
        }
    }

    public class_373 method_897(int var1, int var2) {
        if (!this.isChatFocused()) {
            return null;
        }

        Window var3 = new Window(this.client.options, this.client.width, this.client.height);
        int var4 = var3.getScaleFactor();
        float var5 = this.getChatScale();
        int var6 = var1 / var4 - 3;
        int var7 = var2 / var4 - 25;
        var6 = MathHelper.floor(var6 / var5);
        var7 = MathHelper.floor(var7 / var5);
        if (var6 >= 0 && var7 >= 0) {
            int var8 = Math.min(this.getVisibleLineCount(), this.visibleMessages.size());
            if (var6 <= MathHelper.floor(this.getWidth() / this.getChatScale()) && var7 < this.client.textRenderer.fontHeight * var8 + var8) {
                int var9 = var7 / (this.client.textRenderer.fontHeight + 1) + this.scrolledLines;
                return new class_373(
                    this.client.textRenderer,
                    (ChatHudLine)this.visibleMessages.get(var9),
                    var6,
                    var7 - (var9 - this.scrolledLines) * this.client.textRenderer.fontHeight + var9
                );
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    public void method_900(String var1, Object... var2) {
        this.addMessage(I18n.translate(var1, var2));
    }

    public boolean isChatFocused() {
        return this.client.currentScreen instanceof ChatScreen;
    }

    public void removeMessage(int var1) {
        Iterator var2 = this.visibleMessages.iterator();

        while (var2.hasNext()) {
            ChatHudLine var3 = (ChatHudLine)var2.next();
            if (var3.getId() == var1) {
                var2.remove();
                return;
            }
        }

        var2 = this.messages.iterator();

        while (var2.hasNext()) {
            ChatHudLine var5 = (ChatHudLine)var2.next();
            if (var5.getId() == var1) {
                var2.remove();
                return;
            }
        }
    }

    public int getWidth() {
        return getWidth(this.client.options.chatWidth);
    }

    public int getHeight() {
        return getHeight(this.isChatFocused() ? this.client.options.chatHeightFocused : this.client.options.chatHeightUnfocused);
    }

    public float getChatScale() {
        return this.client.options.chatScale;
    }

    public static final int getWidth(float var0) {
        short var1 = 320;
        byte var2 = 40;
        return MathHelper.floor(var0 * (var1 - var2) + var2);
    }

    public static final int getHeight(float var0) {
        short var1 = 180;
        byte var2 = 20;
        return MathHelper.floor(var0 * (var1 - var2) + var2);
    }

    public int getVisibleLineCount() {
        return this.getHeight() / 9;
    }
}

