package net.minecraft.client.gui.hud;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.options.ChatVisibility;
import net.minecraft.client.util.TextComponentUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ChatHud extends DrawableHelper {
    private static final Logger LOGGER = LogManager.getLogger();
    private final MinecraftClient client;
    private final List<String> field_2063 = Lists.newArrayList();
    private final List<ChatHudLine> messages = Lists.newArrayList();
    private final List<ChatHudLine> visibleMessages = Lists.newArrayList();
    private int field_2066;
    private boolean field_2067;

    public ChatHud(MinecraftClient minecraftClient) {
        this.client = minecraftClient;
    }

    public void draw(int i) {
        if (this.client.options.chatVisibility != ChatVisibility.HIDDEN) {
            int j = this.getVisibleLineCount();
            int k = this.visibleMessages.size();
            if (k > 0) {
                boolean bl = false;
                if (this.isChatFocused()) {
                    bl = true;
                }

                double d = this.getScale();
                int l = MathHelper.ceil(this.getWidth() / d);
                GlStateManager.pushMatrix();
                GlStateManager.translatef(2.0F, 8.0F, 0.0F);
                GlStateManager.scaled(d, d, 1.0);
                double e = this.client.options.chatOpacity * 0.9F + 0.1F;
                double f = this.client.options.textBackgroundOpacity;
                int m = 0;

                for (int n = 0; n + this.field_2066 < this.visibleMessages.size() && n < j; n++) {
                    ChatHudLine chatHudLine = this.visibleMessages.get(n + this.field_2066);
                    if (chatHudLine != null) {
                        int o = i - chatHudLine.getTickCreated();
                        if (o < 200 || bl) {
                            double g = bl ? 1.0 : method_19348(o);
                            int p = (int)(255.0 * g * e);
                            int q = (int)(255.0 * g * f);
                            m++;
                            if (p > 3) {
                                int r = 0;
                                int s = -n * 9;
                                fill(-2, s - 9, 0 + l + 4, s, q << 24);
                                String string = chatHudLine.getContents().getFormattedText();
                                GlStateManager.enableBlend();
                                this.client.textRenderer.drawWithShadow(string, 0.0F, s - 8, 16777215 + (p << 24));
                                GlStateManager.disableAlphaTest();
                                GlStateManager.disableBlend();
                            }
                        }
                    }
                }

                if (bl) {
                    int t = 9;
                    GlStateManager.translatef(-3.0F, 0.0F, 0.0F);
                    int u = k * t + k;
                    int v = m * t + m;
                    int w = this.field_2066 * v / k;
                    int x = v * v / u;
                    if (u != v) {
                        int y = w > 0 ? 170 : 96;
                        int z = this.field_2067 ? 13382451 : 3355562;
                        fill(0, -w, 2, -w - x, z + (y << 24));
                        fill(2, -w, 1, -w - x, 13421772 + (y << 24));
                    }
                }

                GlStateManager.popMatrix();
            }
        }
    }

    private static double method_19348(int i) {
        double d = i / 200.0;
        d = 1.0 - d;
        d *= 10.0;
        d = MathHelper.clamp(d, 0.0, 1.0);
        return d * d;
    }

    public void clear(boolean bl) {
        this.visibleMessages.clear();
        this.messages.clear();
        if (bl) {
            this.field_2063.clear();
        }
    }

    public void addMessage(Component component) {
        this.addMessage(component, 0);
    }

    public void addMessage(Component component, int i) {
        this.addMessage(component, i, this.client.inGameHud.getTicks(), false);
        LOGGER.info("[CHAT] {}", component.getString().replaceAll("\r", "\\\\r").replaceAll("\n", "\\\\n"));
    }

    private void addMessage(Component component, int i, int j, boolean bl) {
        if (i != 0) {
            this.removeMessage(i);
        }

        int k = MathHelper.floor(this.getWidth() / this.getScale());
        List<Component> list = TextComponentUtil.wrapLines(component, k, this.client.textRenderer, false, false);
        boolean bl2 = this.isChatFocused();

        for (Component component2 : list) {
            if (bl2 && this.field_2066 > 0) {
                this.field_2067 = true;
                this.method_1802(1.0);
            }

            this.visibleMessages.add(0, new ChatHudLine(j, component2, i));
        }

        while (this.visibleMessages.size() > 100) {
            this.visibleMessages.remove(this.visibleMessages.size() - 1);
        }

        if (!bl) {
            this.messages.add(0, new ChatHudLine(j, component, i));

            while (this.messages.size() > 100) {
                this.messages.remove(this.messages.size() - 1);
            }
        }
    }

    public void reset() {
        this.visibleMessages.clear();
        this.method_1820();

        for (int i = this.messages.size() - 1; i >= 0; i--) {
            ChatHudLine chatHudLine = this.messages.get(i);
            this.addMessage(chatHudLine.getContents(), chatHudLine.getId(), chatHudLine.getTickCreated(), true);
        }
    }

    public List<String> method_1809() {
        return this.field_2063;
    }

    public void method_1803(String string) {
        if (this.field_2063.isEmpty() || !this.field_2063.get(this.field_2063.size() - 1).equals(string)) {
            this.field_2063.add(string);
        }
    }

    public void method_1820() {
        this.field_2066 = 0;
        this.field_2067 = false;
    }

    public void method_1802(double d) {
        this.field_2066 = (int)(this.field_2066 + d);
        int i = this.visibleMessages.size();
        if (this.field_2066 > i - this.getVisibleLineCount()) {
            this.field_2066 = i - this.getVisibleLineCount();
        }

        if (this.field_2066 <= 0) {
            this.field_2066 = 0;
            this.field_2067 = false;
        }
    }

    @Nullable
    public Component getTextComponentAt(double d, double e) {
        if (!this.isChatFocused()) {
            return null;
        }

        double f = this.getScale();
        double g = d - 2.0;
        double h = this.client.window.getScaledHeight() - e - 40.0;
        g = MathHelper.floor(g / f);
        h = MathHelper.floor(h / f);
        if (!(g < 0.0) && !(h < 0.0)) {
            int i = Math.min(this.getVisibleLineCount(), this.visibleMessages.size());
            if (g <= MathHelper.floor(this.getWidth() / this.getScale()) && h < 9 * i + i) {
                int j = (int)(h / 9.0 + this.field_2066);
                if (j >= 0 && j < this.visibleMessages.size()) {
                    ChatHudLine chatHudLine = this.visibleMessages.get(j);
                    int k = 0;

                    for (Component component : chatHudLine.getContents()) {
                        if (component instanceof TextComponent) {
                            k += this.client.textRenderer.getStringWidth(TextComponentUtil.method_1849(((TextComponent)component).getTextField(), false));
                            if (k > g) {
                                return component;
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

    public void removeMessage(int i) {
        Iterator<ChatHudLine> iterator = this.visibleMessages.iterator();

        while (iterator.hasNext()) {
            ChatHudLine chatHudLine = iterator.next();
            if (chatHudLine.getId() == i) {
                iterator.remove();
            }
        }

        iterator = this.messages.iterator();

        while (iterator.hasNext()) {
            ChatHudLine chatHudLine2 = iterator.next();
            if (chatHudLine2.getId() == i) {
                iterator.remove();
                break;
            }
        }
    }

    public int getWidth() {
        return getWidth(this.client.options.chatWidth);
    }

    public int getHeight() {
        return getHeight(this.isChatFocused() ? this.client.options.chatHeightFocused : this.client.options.chatHeightUnfocused);
    }

    public double getScale() {
        return this.client.options.chatScale;
    }

    public static int getWidth(double d) {
        int i = 320;
        int j = 40;
        return MathHelper.floor(d * 280.0 + 40.0);
    }

    public static int getHeight(double d) {
        int i = 180;
        int j = 20;
        return MathHelper.floor(d * 160.0 + 20.0);
    }

    public int getVisibleLineCount() {
        return this.getHeight() / 9;
    }
}

