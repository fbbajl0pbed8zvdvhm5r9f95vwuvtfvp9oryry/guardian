package net.minecraft.client.gui.screen;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.LabelWidget;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entities;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import net.minecraft.stat.achievement.AchievementStat;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.ClickEvent__Action;
import net.minecraft.text.Formatting;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.HoverEvent__Action;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import tv.twitch.chat.ChatUserInfo;

@Environment(EnvType.CLIENT)
public abstract class Screen extends GuiElement implements ConfirmationListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Set HYPERTEXT_TRANSFER_PROTOCOLS = Sets.newHashSet("http", "https");
    private static final Splitter LINE_SPLITTER = Splitter.on('\n');
    protected Minecraft minecraft;
    protected ItemRenderer itemRenderer;
    public int width;
    public int height;
    protected List buttons = Lists.newArrayList();
    protected List labels = Lists.newArrayList();
    public boolean passEvents;
    protected TextRenderer textRenderer;
    private ButtonWidget lastClickedButton;
    private int lastButton;
    private long lastUpdateTime;
    private int multiTouch;
    private URI link;

    public void render(int var1, int var2, float var3) {
        for (int var4 = 0; var4 < this.buttons.size(); var4++) {
            ((ButtonWidget)this.buttons.get(var4)).render(this.minecraft, var1, var2);
        }

        for (int var5 = 0; var5 < this.labels.size(); var5++) {
            ((LabelWidget)this.labels.get(var5)).render(this.minecraft, var1, var2);
        }
    }

    protected void keyPressed(char var1, int var2) {
        if (var2 == 1) {
            this.minecraft.openScreen(null);
            if (this.minecraft.screen == null) {
                this.minecraft.lockMouse();
            }
        }
    }

    public static String getClipboard() {
        try {
            Transferable var0 = Toolkit.getDefaultToolkit().getSystemClipboard().getContents(null);
            if (var0 != null && var0.isDataFlavorSupported(DataFlavor.stringFlavor)) {
                return (String)var0.getTransferData(DataFlavor.stringFlavor);
            }
        } catch (Exception var1) {
        }

        return "";
    }

    public static void setClipboard(String var0) {
        if (!StringUtils.isEmpty(var0)) {
            try {
                StringSelection var1 = new StringSelection(var0);
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(var1, null);
            } catch (Exception var2) {
            }
        }
    }

    protected void renderTooltip(ItemStack var1, int var2, int var3) {
        List var4 = var1.getTooltip(this.minecraft.player, this.minecraft.options.advancedItemTooltips);

        for (int var5 = 0; var5 < var4.size(); var5++) {
            if (var5 == 0) {
                var4.set(var5, var1.getRarity().formatting + (String)var4.get(var5));
            } else {
                var4.set(var5, Formatting.GRAY + (String)var4.get(var5));
            }
        }

        this.renderTooltip(var4, var2, var3);
    }

    protected void renderTooltip(String var1, int var2, int var3) {
        this.renderTooltip(Arrays.asList(var1), var2, var3);
    }

    protected void renderTooltip(List var1, int var2, int var3) {
        if (!var1.isEmpty()) {
            GlStateManager.disableRescaleNormal();
            Lighting.turnOff();
            GlStateManager.disableLighting();
            GlStateManager.disableDepthTest();
            int var4 = 0;

            for (String var6 : var1) {
                int var7 = this.textRenderer.getWidth(var6);
                if (var7 > var4) {
                    var4 = var7;
                }
            }

            int var14 = var2 + 12;
            int var15 = var3 - 12;
            int var16 = var4;
            int var8 = 8;
            if (var1.size() > 1) {
                var8 += 2 + (var1.size() - 1) * 10;
            }

            if (var14 + var4 > this.width) {
                var14 -= 28 + var4;
            }

            if (var15 + var8 + 6 > this.height) {
                var15 = this.height - var8 - 6;
            }

            this.drawOffset = 300.0F;
            this.itemRenderer.zOffset = 300.0F;
            int var9 = -267386864;
            this.fillGradient(var14 - 3, var15 - 4, var14 + var16 + 3, var15 - 3, var9, var9);
            this.fillGradient(var14 - 3, var15 + var8 + 3, var14 + var16 + 3, var15 + var8 + 4, var9, var9);
            this.fillGradient(var14 - 3, var15 - 3, var14 + var16 + 3, var15 + var8 + 3, var9, var9);
            this.fillGradient(var14 - 4, var15 - 3, var14 - 3, var15 + var8 + 3, var9, var9);
            this.fillGradient(var14 + var16 + 3, var15 - 3, var14 + var16 + 4, var15 + var8 + 3, var9, var9);
            int var10 = 1347420415;
            int var11 = (var10 & 16711422) >> 1 | var10 & 0xFF000000;
            this.fillGradient(var14 - 3, var15 - 3 + 1, var14 - 3 + 1, var15 + var8 + 3 - 1, var10, var11);
            this.fillGradient(var14 + var16 + 2, var15 - 3 + 1, var14 + var16 + 3, var15 + var8 + 3 - 1, var10, var11);
            this.fillGradient(var14 - 3, var15 - 3, var14 + var16 + 3, var15 - 3 + 1, var10, var10);
            this.fillGradient(var14 - 3, var15 + var8 + 2, var14 + var16 + 3, var15 + var8 + 3, var11, var11);

            for (int var12 = 0; var12 < var1.size(); var12++) {
                String var13 = (String)var1.get(var12);
                this.textRenderer.drawWithShadow(var13, var14, var15, -1);
                if (var12 == 0) {
                    var15 += 2;
                }

                var15 += 10;
            }

            this.drawOffset = 0.0F;
            this.itemRenderer.zOffset = 0.0F;
            GlStateManager.enableLighting();
            GlStateManager.enableDepthTest();
            Lighting.turnOn();
            GlStateManager.enableRescaleNormal();
        }
    }

    protected void renderTextHoverEffect(Text var1, int var2, int var3) {
        if (var1 != null && var1.getStyle().getHoverEvent() != null) {
            HoverEvent var4 = var1.getStyle().getHoverEvent();
            if (var4.getAction() == HoverEvent__Action.SHOW_ITEM) {
                ItemStack var5 = null;

                try {
                    NbtCompound var6 = SnbtParser.parse(var4.getValue().getString());
                    if (var6 instanceof NbtCompound) {
                        var5 = ItemStack.fromNbt(var6);
                    }
                } catch (NbtException var11) {
                }

                if (var5 != null) {
                    this.renderTooltip(var5, var2, var3);
                } else {
                    this.renderTooltip(Formatting.RED + "Invalid Item!", var2, var3);
                }
            } else if (var4.getAction() == HoverEvent__Action.SHOW_ENTITY) {
                if (this.minecraft.options.advancedItemTooltips) {
                    try {
                        NbtCompound var12 = SnbtParser.parse(var4.getValue().getString());
                        if (var12 instanceof NbtCompound) {
                            ArrayList var14 = Lists.newArrayList();
                            NbtCompound var7 = var12;
                            var14.add(var7.getString("name"));
                            if (var7.contains("type", 8)) {
                                String var8 = var7.getString("type");
                                var14.add("Type: " + var8 + " (" + Entities.getId(var8) + ")");
                            }

                            var14.add(var7.getString("id"));
                            this.renderTooltip(var14, var2, var3);
                        } else {
                            this.renderTooltip(Formatting.RED + "Invalid Entity!", var2, var3);
                        }
                    } catch (NbtException var10) {
                        this.renderTooltip(Formatting.RED + "Invalid Entity!", var2, var3);
                    }
                }
            } else if (var4.getAction() == HoverEvent__Action.SHOW_TEXT) {
                this.renderTooltip(LINE_SPLITTER.splitToList(var4.getValue().getFormattedString()), var2, var3);
            } else if (var4.getAction() == HoverEvent__Action.SHOW_ACHIEVEMENT) {
                Stat var13 = Stats.byKey(var4.getValue().getString());
                if (var13 != null) {
                    Text var15 = var13.getDecoratedName();
                    TranslatableText var16 = new TranslatableText("stats.tooltip.type." + (var13.isAchievement() ? "achievement" : "statistic"));
                    var16.getStyle().setItalic(true);
                    String var17 = var13 instanceof AchievementStat ? ((AchievementStat)var13).getDescription() : null;
                    ArrayList var9 = Lists.newArrayList(var15.getFormattedString(), var16.getFormattedString());
                    if (var17 != null) {
                        var9.addAll(this.textRenderer.split(var17, 150));
                    }

                    this.renderTooltip(var9, var2, var3);
                } else {
                    this.renderTooltip(Formatting.RED + "Invalid statistic/achievement!", var2, var3);
                }
            }

            GlStateManager.disableLighting();
        }
    }

    protected void insertText(String var1, boolean var2) {
    }

    protected boolean handleClickEvent(Text var1) {
        if (var1 == null) {
            return false;
        }

        ClickEvent var2 = var1.getStyle().getClickEvent();
        if (isShiftDown()) {
            if (var1.getStyle().getInsertion() != null) {
                this.insertText(var1.getStyle().getInsertion(), false);
            }
        } else if (var2 != null) {
            if (var2.getAction() == ClickEvent__Action.OPEN_URL) {
                if (!this.minecraft.options.chatLinks) {
                    return false;
                }

                try {
                    URI var3 = new URI(var2.getValue());
                    if (!HYPERTEXT_TRANSFER_PROTOCOLS.contains(var3.getScheme().toLowerCase())) {
                        throw new URISyntaxException(var2.getValue(), "Unsupported protocol: " + var3.getScheme().toLowerCase());
                    }

                    if (this.minecraft.options.chatLinksPrompt) {
                        this.link = var3;
                        this.minecraft.openScreen(new ConfirmChatLinkScreen(this, var2.getValue(), 31102009, false));
                    } else {
                        this.openLink(var3);
                    }
                } catch (URISyntaxException var4) {
                    LOGGER.error("Can't open url for " + var2, var4);
                }
            } else if (var2.getAction() == ClickEvent__Action.OPEN_FILE) {
                URI var5 = new File(var2.getValue()).toURI();
                this.openLink(var5);
            } else if (var2.getAction() == ClickEvent__Action.SUGGEST_COMMAND) {
                this.insertText(var2.getValue(), true);
            } else if (var2.getAction() == ClickEvent__Action.RUN_COMMAND) {
                this.sendChatMessage(var2.getValue(), false);
            } else if (var2.getAction() == ClickEvent__Action.TWITCH_USER_INFO) {
                ChatUserInfo var6 = this.minecraft.getTwitchStream().m_98822256(var2.getValue());
                if (var6 != null) {
                    this.minecraft.openScreen(new TwitchUserInfoScreen(this.minecraft.getTwitchStream(), var6));
                } else {
                    LOGGER.error("Tried to handle twitch user but couldn't find them!");
                }
            } else {
                LOGGER.error("Don't know how to handle " + var2);
            }

            return true;
        }

        return false;
    }

    public void sendChatMessage(String var1) {
        this.sendChatMessage(var1, true);
    }

    public void sendChatMessage(String var1, boolean var2) {
        if (var2) {
            this.minecraft.gui.getChat().addRecentMessage(var1);
        }

        this.minecraft.player.sendChat(var1);
    }

    protected void mouseClicked(int var1, int var2, int var3) {
        if (var3 == 0) {
            for (int var4 = 0; var4 < this.buttons.size(); var4++) {
                ButtonWidget var5 = (ButtonWidget)this.buttons.get(var4);
                if (var5.mouseClicked(this.minecraft, var1, var2)) {
                    this.lastClickedButton = var5;
                    var5.playClickSound(this.minecraft.getSoundManager());
                    this.buttonClicked(var5);
                }
            }
        }
    }

    protected void mouseReleased(int var1, int var2, int var3) {
        if (this.lastClickedButton != null && var3 == 0) {
            this.lastClickedButton.mouseReleased(var1, var2);
            this.lastClickedButton = null;
        }
    }

    protected void mouseDragged(int var1, int var2, int var3, long var4) {
    }

    protected void buttonClicked(ButtonWidget var1) {
    }

    public void init(Minecraft var1, int var2, int var3) {
        this.minecraft = var1;
        this.itemRenderer = var1.getItemRenderer();
        this.textRenderer = var1.textRenderer;
        this.width = var2;
        this.height = var3;
        this.buttons.clear();
        this.init();
    }

    public void init() {
    }

    public void handleInputs() {
        if (Mouse.isCreated()) {
            while (Mouse.next()) {
                this.handleMouse();
            }
        }

        if (Keyboard.isCreated()) {
            while (Keyboard.next()) {
                this.handleKeyboard();
            }
        }
    }

    public void handleMouse() {
        int var1 = Mouse.getEventX() * this.width / this.minecraft.width;
        int var2 = this.height - Mouse.getEventY() * this.height / this.minecraft.height - 1;
        int var3 = Mouse.getEventButton();
        if (Mouse.getEventButtonState()) {
            if (this.minecraft.options.touchscreen && this.multiTouch++ > 0) {
                return;
            }

            this.lastButton = var3;
            this.lastUpdateTime = Minecraft.getTime();
            this.mouseClicked(var1, var2, this.lastButton);
        } else if (var3 != -1) {
            if (this.minecraft.options.touchscreen && --this.multiTouch > 0) {
                return;
            }

            this.lastButton = -1;
            this.mouseReleased(var1, var2, var3);
        } else if (this.lastButton != -1 && this.lastUpdateTime > 0L) {
            long var4 = Minecraft.getTime() - this.lastUpdateTime;
            this.mouseDragged(var1, var2, this.lastButton, var4);
        }
    }

    public void handleKeyboard() {
        if (Keyboard.getEventKeyState()) {
            this.keyPressed(Keyboard.getEventCharacter(), Keyboard.getEventKey());
        }

        this.minecraft.handleGuiKeyBindings();
    }

    public void tick() {
    }

    public void removed() {
    }

    public void renderBackground() {
        this.renderBackground(0);
    }

    public void renderBackground(int var1) {
        if (this.minecraft.world != null) {
            this.fillGradient(0, 0, this.width, this.height, -1072689136, -804253680);
        } else {
            this.drawBackgroundTexture(var1);
        }
    }

    public void drawBackgroundTexture(int var1) {
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        Tesselator var2 = Tesselator.getInstance();
        BufferBuilder var3 = var2.getBuffer();
        this.minecraft.getTextureManager().bind(BACKGROUND_LOCATION);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var4 = 32.0F;
        var3.begin();
        var3.color(4210752);
        var3.vertex(0.0, this.height, 0.0, 0.0, this.height / var4 + var1);
        var3.vertex(this.width, this.height, 0.0, this.width / var4, this.height / var4 + var1);
        var3.vertex(this.width, 0.0, 0.0, this.width / var4, var1);
        var3.vertex(0.0, 0.0, 0.0, 0.0, var1);
        var2.end();
    }

    public boolean shouldPauseGame() {
        return true;
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var2 == 31102009) {
            if (var1) {
                this.openLink(this.link);
            }

            this.link = null;
            this.minecraft.openScreen(this);
        }
    }

    private void openLink(URI var1) {
        try {
            Class var2 = Class.forName("java.awt.Desktop");
            Object var3 = var2.getMethod("getDesktop").invoke(null);
            var2.getMethod("browse", URI.class).invoke(var3, var1);
        } catch (Throwable var4) {
            LOGGER.error("Couldn't open link", var4);
        }
    }

    public static boolean isControlDown() {
        return Minecraft.IS_MAC ? Keyboard.isKeyDown(219) || Keyboard.isKeyDown(220) : Keyboard.isKeyDown(29) || Keyboard.isKeyDown(157);
    }

    public static boolean isShiftDown() {
        return Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54);
    }

    public static boolean isAltDown() {
        return Keyboard.isKeyDown(56) || Keyboard.isKeyDown(184);
    }

    public static boolean isCut(int var0) {
        return var0 == 45 && isControlDown();
    }

    public static boolean isPaste(int var0) {
        return var0 == 47 && isControlDown();
    }

    public static boolean isCopy(int var0) {
        return var0 == 46 && isControlDown();
    }

    public static boolean isSelectAll(int var0) {
        return var0 == 30 && isControlDown();
    }

    public void resize(Minecraft var1, int var2, int var3) {
        this.init(var1, var2, var3);
    }
}

