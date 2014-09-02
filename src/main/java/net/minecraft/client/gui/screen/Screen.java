package net.minecraft.client.gui.screen;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.GlStateManager;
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
import net.minecraft.advancement.Achievement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.IdentifiableBooleanConsumer;
import net.minecraft.client.gui.widget.LabelWidget;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.ClickEventAction;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.HoverEventAction;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import tv.twitch.chat.ChatUserInfo;

@Environment(EnvType.CLIENT)
public abstract class Screen extends DrawableHelper implements IdentifiableBooleanConsumer {
    private static final Logger logger = LogManager.getLogger();
    private static final Set ALLOWED_PROTOCOLS = Sets.newHashSet("http", "https");
    private static final Splitter LINE_SPLITTER = Splitter.on('\n');
    protected MinecraftClient client;
    protected ItemRenderer itemRenderer;
    public int width;
    public int height;
    protected List buttons = Lists.newArrayList();
    protected List labels = Lists.newArrayList();
    public boolean passEvents;
    protected TextRenderer textRenderer;
    private ButtonWidget prevClickedButton;
    private int pressedMouseButton;
    private long lastClicked;
    private int touchHeld;
    private URI clickedLink;

    public void render(int var1, int var2, float var3) {
        for (int var4 = 0; var4 < this.buttons.size(); var4++) {
            ((ButtonWidget)this.buttons.get(var4)).render(this.client, var1, var2);
        }

        for (int var5 = 0; var5 < this.labels.size(); var5++) {
            ((LabelWidget)this.labels.get(var5)).render(this.client, var1, var2);
        }
    }

    protected void keyPressed(char var1, int var2) {
        if (var2 == 1) {
            this.client.setScreen(null);
            if (this.client.currentScreen == null) {
                this.client.closeScreen();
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
        List var4 = var1.getTooltip(this.client.player, this.client.options.advancedItemTooltips);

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
            DiffuseLighting.disable();
            GlStateManager.disableLighting();
            GlStateManager.disableDepthTest();
            int var4 = 0;

            for (String var6 : var1) {
                int var7 = this.textRenderer.getStringWidth(var6);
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

            this.zOffset = 300.0F;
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

            this.zOffset = 0.0F;
            this.itemRenderer.zOffset = 0.0F;
            GlStateManager.enableLighting();
            GlStateManager.enableDepthTest();
            DiffuseLighting.enableNormally();
            GlStateManager.enableRescaleNormal();
        }
    }

    protected void renderTextHoverEffect(Text var1, int var2, int var3) {
        if (var1 != null && var1.getStyle().getHoverEvent() != null) {
            HoverEvent var4 = var1.getStyle().getHoverEvent();
            if (var4.getAction() == HoverEventAction.SHOW_ITEM) {
                ItemStack var5 = null;

                try {
                    NbtCompound var6 = StringNbtReader.parse(var4.getValue().asUnformattedString());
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
            } else if (var4.getAction() == HoverEventAction.SHOW_ENTITY) {
                if (this.client.options.advancedItemTooltips) {
                    try {
                        NbtCompound var12 = StringNbtReader.parse(var4.getValue().asUnformattedString());
                        if (var12 instanceof NbtCompound) {
                            ArrayList var14 = Lists.newArrayList();
                            NbtCompound var7 = var12;
                            var14.add(var7.getString("name"));
                            if (var7.contains("type", 8)) {
                                String var8 = var7.getString("type");
                                var14.add("Type: " + var8 + " (" + EntityType.getIdByName(var8) + ")");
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
            } else if (var4.getAction() == HoverEventAction.SHOW_TEXT) {
                this.renderTooltip(LINE_SPLITTER.splitToList(var4.getValue().asFormattedString()), var2, var3);
            } else if (var4.getAction() == HoverEventAction.SHOW_ACHIEVEMENT) {
                Stat var13 = Stats.getAStat(var4.getValue().asUnformattedString());
                if (var13 != null) {
                    Text var15 = var13.getText();
                    TranslatableText var16 = new TranslatableText("stats.tooltip.type." + (var13.isAchievement() ? "achievement" : "statistic"));
                    var16.getStyle().setItalic(true);
                    String var17 = var13 instanceof Achievement ? ((Achievement)var13).getDescription() : null;
                    ArrayList var9 = Lists.newArrayList(var15.asFormattedString(), var16.asFormattedString());
                    if (var17 != null) {
                        var9.addAll(this.textRenderer.wrapLines(var17, 150));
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

    protected boolean handleTextClick(Text var1) {
        if (var1 == null) {
            return false;
        }

        ClickEvent var2 = var1.getStyle().getClickEvent();
        if (hasShiftDown()) {
            if (var1.getStyle().getInsertion() != null) {
                this.insertText(var1.getStyle().getInsertion(), false);
            }
        } else if (var2 != null) {
            if (var2.getAction() == ClickEventAction.OPEN_URL) {
                if (!this.client.options.chatLink) {
                    return false;
                }

                try {
                    URI var3 = new URI(var2.getValue());
                    if (!ALLOWED_PROTOCOLS.contains(var3.getScheme().toLowerCase())) {
                        throw new URISyntaxException(var2.getValue(), "Unsupported protocol: " + var3.getScheme().toLowerCase());
                    }

                    if (this.client.options.chatLinkPrompt) {
                        this.clickedLink = var3;
                        this.client.setScreen(new ConfirmChatLinkScreen(this, var2.getValue(), 31102009, false));
                    } else {
                        this.openLink(var3);
                    }
                } catch (URISyntaxException var4) {
                    logger.error("Can't open url for " + var2, var4);
                }
            } else if (var2.getAction() == ClickEventAction.OPEN_FILE) {
                URI var5 = new File(var2.getValue()).toURI();
                this.openLink(var5);
            } else if (var2.getAction() == ClickEventAction.SUGGEST_COMMAND) {
                this.insertText(var2.getValue(), true);
            } else if (var2.getAction() == ClickEventAction.RUN_COMMAND) {
                this.sendMessage(var2.getValue(), false);
            } else if (var2.getAction() == ClickEventAction.TWITCH_USER_INFO) {
                ChatUserInfo var6 = this.client.getTwitchStreamProvider().getUserInfo(var2.getValue());
                if (var6 != null) {
                    this.client.setScreen(new StreamUtilitiesScreen(this.client.getTwitchStreamProvider(), var6));
                } else {
                    logger.error("Tried to handle twitch user but couldn't find them!");
                }
            } else {
                logger.error("Don't know how to handle " + var2);
            }

            return true;
        }

        return false;
    }

    public void sendMessage(String var1) {
        this.sendMessage(var1, true);
    }

    public void sendMessage(String var1, boolean var2) {
        if (var2) {
            this.client.inGameHud.getChatHud().addToMessageHistory(var1);
        }

        this.client.player.sendChatMessage(var1);
    }

    protected void mouseClicked(int var1, int var2, int var3) {
        if (var3 == 0) {
            for (int var4 = 0; var4 < this.buttons.size(); var4++) {
                ButtonWidget var5 = (ButtonWidget)this.buttons.get(var4);
                if (var5.isMouseOver(this.client, var1, var2)) {
                    this.prevClickedButton = var5;
                    var5.playDownSound(this.client.getSoundManager());
                    this.buttonClicked(var5);
                }
            }
        }
    }

    protected void mouseReleased(int var1, int var2, int var3) {
        if (this.prevClickedButton != null && var3 == 0) {
            this.prevClickedButton.mouseReleased(var1, var2);
            this.prevClickedButton = null;
        }
    }

    protected void mouseDragged(int var1, int var2, int var3, long var4) {
    }

    protected void buttonClicked(ButtonWidget var1) {
    }

    public void init(MinecraftClient var1, int var2, int var3) {
        this.client = var1;
        this.itemRenderer = var1.getItemRenderer();
        this.textRenderer = var1.textRenderer;
        this.width = var2;
        this.height = var3;
        this.buttons.clear();
        this.init();
    }

    public void init() {
    }

    public void handleInput() {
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
        int var1 = Mouse.getEventX() * this.width / this.client.width;
        int var2 = this.height - Mouse.getEventY() * this.height / this.client.height - 1;
        int var3 = Mouse.getEventButton();
        if (Mouse.getEventButtonState()) {
            if (this.client.options.touchscreen && this.touchHeld++ > 0) {
                return;
            }

            this.pressedMouseButton = var3;
            this.lastClicked = MinecraftClient.getTime();
            this.mouseClicked(var1, var2, this.pressedMouseButton);
        } else if (var3 != -1) {
            if (this.client.options.touchscreen && --this.touchHeld > 0) {
                return;
            }

            this.pressedMouseButton = -1;
            this.mouseReleased(var1, var2, var3);
        } else if (this.pressedMouseButton != -1 && this.lastClicked > 0L) {
            long var4 = MinecraftClient.getTime() - this.lastClicked;
            this.mouseDragged(var1, var2, this.pressedMouseButton, var4);
        }
    }

    public void handleKeyboard() {
        if (Keyboard.getEventKeyState()) {
            this.keyPressed(Keyboard.getEventCharacter(), Keyboard.getEventKey());
        }

        this.client.handleKeyInput();
    }

    public void tick() {
    }

    public void removed() {
    }

    public void renderBackground() {
        this.renderBackground(0);
    }

    public void renderBackground(int var1) {
        if (this.client.world != null) {
            this.fillGradient(0, 0, this.width, this.height, -1072689136, -804253680);
        } else {
            this.renderDirtBackground(var1);
        }
    }

    public void renderDirtBackground(int var1) {
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        Tessellator var2 = Tessellator.getInstance();
        BufferBuilder var3 = var2.getBuffer();
        this.client.getTextureManager().bindTexture(OPTIONS_BACKGROUND_TEXTURE);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        float var4 = 32.0F;
        var3.method_21806();
        var3.method_21807(4210752);
        var3.method_9728(0.0, this.height, 0.0, 0.0, this.height / var4 + var1);
        var3.method_9728(this.width, this.height, 0.0, this.width / var4, this.height / var4 + var1);
        var3.method_9728(this.width, 0.0, 0.0, this.width / var4, var1);
        var3.method_9728(0.0, 0.0, 0.0, 0.0, var1);
        var2.method_9927();
    }

    public boolean shouldPauseGame() {
        return true;
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var2 == 31102009) {
            if (var1) {
                this.openLink(this.clickedLink);
            }

            this.clickedLink = null;
            this.client.setScreen(this);
        }
    }

    private void openLink(URI var1) {
        try {
            Class var2 = Class.forName("java.awt.Desktop");
            Object var3 = var2.getMethod("getDesktop").invoke(null);
            var2.getMethod("browse", URI.class).invoke(var3, var1);
        } catch (Throwable var4) {
            logger.error("Couldn't open link", var4);
        }
    }

    public static boolean hasControlDown() {
        return MinecraftClient.IS_MAC ? Keyboard.isKeyDown(219) || Keyboard.isKeyDown(220) : Keyboard.isKeyDown(29) || Keyboard.isKeyDown(157);
    }

    public static boolean hasShiftDown() {
        return Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54);
    }

    public static boolean hasAltDown() {
        return Keyboard.isKeyDown(56) || Keyboard.isKeyDown(184);
    }

    public static boolean isCut(int var0) {
        return var0 == 45 && hasControlDown();
    }

    public static boolean isPaste(int var0) {
        return var0 == 47 && hasControlDown();
    }

    public static boolean isCopy(int var0) {
        return var0 == 46 && hasControlDown();
    }

    public static boolean isSelectAll(int var0) {
        return var0 == 30 && hasControlDown();
    }

    public void resize(MinecraftClient var1, int var2, int var3) {
        this.init(var1, var2, var3);
    }
}

