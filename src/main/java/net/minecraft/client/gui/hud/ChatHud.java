package net.minecraft.client.gui.hud;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.util.Window;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ChatHud extends DrawableHelper {
    private static final Logger LOGGER = LogManager.getLogger();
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
        if (this.client.options.field_7671 != ChatVisibility.HIDDEN) {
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
                                method_21878(var15, var16 - 9, var15 + var8 + 4, var16, var14 / 2 << 24);
                                String var17 = var10.getText().asFormattedString();
                                this.client.textRenderer.method_956(var17, var15, var16 - 8, 16777215 + (var14 << 24));
                                GL11.glDisable(3008);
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
                        method_21878(0, -var24, 2, -var24 - var13, var27 + (var26 << 24));
                        method_21878(2, -var24, 1, -var24 - var13, 13421772 + (var26 << 24));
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

    public void addMessage(Text var1) {
        this.addMessage(var1, 0);
    }

    public void addMessage(Text var1, int var2) {
        this.addMessage(var1, var2, this.client.inGameHud.getTicks(), false);
        LOGGER.info("[CHAT] " + var1.asUnformattedString());
    }

    private String method_6693(String var1) {
        return MinecraftClient.getInstance().options.chatColor ? var1 : Formatting.strip(var1);
    }

    private void addMessage(Text var1, int var2, int var3, boolean var4) {
        if (var2 != 0) {
            this.removeMessage(var2);
        }

        int var5 = MathHelper.floor(this.getWidth() / this.getChatScale());
        int var6 = 0;
        LiteralText var7 = new LiteralText("");
        ArrayList var8 = Lists.newArrayList();
        ArrayList var9 = Lists.newArrayList(var1);

        for (int var10 = 0; var10 < var9.size(); var10++) {
            Text var11 = (Text)var9.get(var10);
            String var12 = this.method_6693(var11.getStyle().asString() + var11.computeValue());
            int var13 = this.client.textRenderer.getStringWidth(var12);
            LiteralText var14 = new LiteralText(var12);
            var14.setStyle(var11.getStyle().deepCopy());
            boolean var15 = false;
            if (var6 + var13 > var5) {
                String var16 = this.client.textRenderer.trimToWidth(var12, var5 - var6, false);
                String var17 = var16.length() < var12.length() ? var12.substring(var16.length()) : null;
                if (var17 != null && var17.length() > 0) {
                    int var18 = var16.lastIndexOf(" ");
                    if (var18 >= 0 && this.client.textRenderer.getStringWidth(var12.substring(0, var18)) > 0) {
                        var16 = var12.substring(0, var18);
                        var17 = var12.substring(var18);
                    }

                    LiteralText var19 = new LiteralText(var17);
                    var19.setStyle(var11.getStyle().deepCopy());
                    var9.add(var10 + 1, var19);
                }

                var12 = var16;
                var13 = this.client.textRenderer.getStringWidth(var12);
                var14 = new LiteralText(var12);
                var14.setStyle(var11.getStyle().deepCopy());
                var15 = true;
            }

            if (var6 + var13 <= var5) {
                var6 += var13;
                var7.append(var14);
            } else {
                var15 = true;
            }

            if (var15) {
                var8.add(var7);
                var6 = 0;
                var7 = new LiteralText("");
            }
        }

        var8.add(var7);
        boolean var20 = this.isChatFocused();

        for (Text var23 : var8) {
            if (var20 && this.scrolledLines > 0) {
                this.hasUnreadNewMessages = true;
                this.scroll(1);
            }

            this.visibleMessages.add(0, new ChatHudLine(var3, var23, var2));
        }

        while (this.visibleMessages.size() > 100) {
            this.visibleMessages.remove(this.visibleMessages.size() - 1);
        }

        if (!var4) {
            this.messages.add(0, new ChatHudLine(var3, var1, var2));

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
            this.addMessage(var2.getText(), var2.getId(), var2.getCreationTick(), true);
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

    public Text getTextAt(int var1, int var2) {
        if (!this.isChatFocused()) {
            return null;
        }

        Window var3 = new Window(this.client.options, this.client.width, this.client.height);
        int var4 = var3.getScaleFactor();
        float var5 = this.getChatScale();
        int var6 = var1 / var4 - 3;
        int var7 = var2 / var4 - 27;
        var6 = MathHelper.floor(var6 / var5);
        var7 = MathHelper.floor(var7 / var5);
        if (var6 >= 0 && var7 >= 0) {
            int var8 = Math.min(this.getVisibleLineCount(), this.visibleMessages.size());
            if (var6 <= MathHelper.floor(this.getWidth() / this.getChatScale()) && var7 < this.client.textRenderer.fontHeight * var8 + var8) {
                int var9 = var7 / this.client.textRenderer.fontHeight + this.scrolledLines;
                if (var9 >= 0 && var9 < this.visibleMessages.size()) {
                    ChatHudLine var10 = (ChatHudLine)this.visibleMessages.get(var9);
                    int var11 = 0;

                    for (Text var13 : var10.getText()) {
                        if (var13 instanceof LiteralText) {
                            var11 += this.client.textRenderer.getStringWidth(this.method_6693(((LiteralText)var13).getRawString()));
                            if (var11 > var6) {
                                return var13;
                            }
                        }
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

    public static int getWidth(float var0) {
        short var1 = 320;
        byte var2 = 40;
        return MathHelper.floor(var0 * (var1 - var2) + var2);
    }

    public static int getHeight(float var0) {
        short var1 = 180;
        byte var2 = 20;
        return MathHelper.floor(var0 * (var1 - var2) + var2);
    }

    public int getVisibleLineCount() {
        return this.getHeight() / 9;
    }
}

