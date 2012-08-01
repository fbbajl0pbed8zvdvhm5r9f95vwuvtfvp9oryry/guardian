package net.minecraft.client.gui.hud;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.class_373;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.util.Window;
import net.minecraft.util.ChatUtil;
import net.minecraft.util.Language;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ChatHud extends DrawableHelper {
    private final Minecraft mc;
    private final List messageHistory = new ArrayList();
    private final List messages = new ArrayList();
    private int scrolledLines = 0;
    private boolean hasUnreadNewMessages = false;

    public ChatHud(Minecraft var1) {
        this.mc = var1;
    }

    public void render(int var1) {
        if (this.mc.options.chatVisibility != 2) {
            byte var2 = 10;
            boolean var3 = false;
            int var4 = 0;
            int var5 = this.messages.size();
            float var6 = this.mc.options.chatOpacity * 0.9F + 0.1F;
            if (var5 > 0) {
                if (this.isChatFocused()) {
                    var2 = 20;
                    var3 = true;
                }

                for (int var7 = 0; var7 + this.scrolledLines < this.messages.size() && var7 < var2; var7++) {
                    ChatHudLine var8 = (ChatHudLine)this.messages.get(var7 + this.scrolledLines);
                    if (var8 != null) {
                        int var9 = var1 - var8.getCreationTick();
                        if (var9 < 200 || var3) {
                            double var10 = var9 / 200.0;
                            var10 = 1.0 - var10;
                            var10 *= 10.0;
                            if (var10 < 0.0) {
                                var10 = 0.0;
                            }

                            if (var10 > 1.0) {
                                var10 = 1.0;
                            }

                            var10 *= var10;
                            int var12 = (int)(255.0 * var10);
                            if (var3) {
                                var12 = 255;
                            }

                            var12 = (int)(var12 * var6);
                            var4++;
                            if (var12 > 3) {
                                byte var13 = 3;
                                int var14 = -var7 * 9;
                                fill(var13, var14 - 1, var13 + 320 + 4, var14 + 8, var12 / 2 << 24);
                                GL11.glEnable(3042);
                                String var15 = var8.getMessage();
                                if (!this.mc.options.chatColor) {
                                    var15 = ChatUtil.stripTextFormat(var15);
                                }

                                this.mc.textRenderer.method_956(var15, var13, var14, 16777215 + (var12 << 24));
                            }
                        }
                    }
                }

                if (var3) {
                    int var16 = this.mc.textRenderer.fontHeight;
                    GL11.glTranslatef(0.0F, var16, 0.0F);
                    int var17 = var5 * var16 + var5;
                    int var18 = var4 * var16 + var4;
                    int var22 = this.scrolledLines * var18 / var5;
                    int var11 = var18 * var18 / var17;
                    if (var17 != var18) {
                        int var24 = var22 > 0 ? 170 : 96;
                        int var25 = this.hasUnreadNewMessages ? 13382451 : 3355562;
                        fill(0, -var22, 2, -var22 - var11, var25 + (var24 << 24));
                        fill(2, -var22, 1, -var22 - var11, 13421772 + (var24 << 24));
                    }
                }
            }
        }
    }

    public void clear() {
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
        boolean var3 = this.isChatFocused();
        boolean var4 = true;
        if (var2 != 0) {
            this.removeMessage(var2);
        }

        for (String var6 : this.mc.textRenderer.wrapLines(var1, 320)) {
            if (var3 && this.scrolledLines > 0) {
                this.hasUnreadNewMessages = true;
                this.scroll(1);
            }

            if (!var4) {
                var6 = " " + var6;
            }

            var4 = false;
            this.messages.add(0, new ChatHudLine(this.mc.inGameHud.getTicks(), var6, var2));
        }

        while (this.messages.size() > 100) {
            this.messages.remove(this.messages.size() - 1);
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
        int var2 = this.messages.size();
        if (this.scrolledLines > var2 - 20) {
            this.scrolledLines = var2 - 20;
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

        Window var3 = new Window(this.mc.options, this.mc.width, this.mc.height);
        int var4 = var3.getScaleFactor();
        int var5 = var1 / var4 - 3;
        int var6 = var2 / var4 - 40;
        if (var5 >= 0 && var6 >= 0) {
            int var7 = Math.min(20, this.messages.size());
            if (var5 <= 320 && var6 < this.mc.textRenderer.fontHeight * var7 + var7) {
                int var8 = var6 / (this.mc.textRenderer.fontHeight + 1) + this.scrolledLines;
                return new class_373(
                    this.mc.textRenderer,
                    (ChatHudLine)this.messages.get(var8),
                    var5,
                    var6 - (var8 - this.scrolledLines) * this.mc.textRenderer.fontHeight + var8
                );
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    public void method_900(String var1, Object... var2) {
        this.addMessage(Language.getInstance().translate(var1, var2));
    }

    public boolean isChatFocused() {
        return this.mc.currentScreen instanceof ChatScreen;
    }

    public void removeMessage(int var1) {
        Iterator var2 = this.messages.iterator();

        while (var2.hasNext()) {
            ChatHudLine var3 = (ChatHudLine)var2.next();
            if (var3.getId() == var1) {
                var2.remove();
                return;
            }
        }
    }
}

