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
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entities;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import net.minecraft.stat.achievement.AchievementStat;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Formatting;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
public abstract class Screen extends GuiElement implements ConfirmationListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Set<String> HYPERTEXT_TRANSFER_PROTOCOLS = Sets.newHashSet("http", "https");
    private static final Splitter LINE_SPLITTER = Splitter.on('\n');
    protected Minecraft minecraft;
    protected ItemRenderer itemRenderer;
    public int width;
    public int height;
    protected List<ButtonWidget> buttons = Lists.newArrayList();
    protected List<LabelWidget> labels = Lists.newArrayList();
    public boolean passEvents;
    protected TextRenderer textRenderer;
    private ButtonWidget lastClickedButton;
    private int lastButton;
    private long lastUpdateTime;
    private int multiTouch;
    private URI link;

    public void render(int i, int j, float f) {
        for (int k = 0; k < this.buttons.size(); k++) {
            this.buttons.get(k).render(this.minecraft, i, j);
        }

        for (int l = 0; l < this.labels.size(); l++) {
            this.labels.get(l).render(this.minecraft, i, j);
        }
    }

    protected void keyPressed(char c, int i) {
        if (i == 1) {
            this.minecraft.openScreen(null);
            if (this.minecraft.screen == null) {
                this.minecraft.lockMouse();
            }
        }
    }

    protected <T extends ButtonWidget> T addButton(T buttonWidget) {
        this.buttons.add(buttonWidget);
        return buttonWidget;
    }

    public static String getClipboard() {
        try {
            Transferable transferable = Toolkit.getDefaultToolkit().getSystemClipboard().getContents(null);
            if (transferable != null && transferable.isDataFlavorSupported(DataFlavor.stringFlavor)) {
                return (String)transferable.getTransferData(DataFlavor.stringFlavor);
            }
        } catch (Exception var1) {
        }

        return "";
    }

    public static void setClipboard(String string) {
        if (!StringUtils.isEmpty(string)) {
            try {
                StringSelection stringSelection = new StringSelection(string);
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(stringSelection, null);
            } catch (Exception var2) {
            }
        }
    }

    protected void renderTooltip(ItemStack itemStack, int i, int j) {
        List<String> list = itemStack.getTooltip(this.minecraft.player, this.minecraft.options.advancedItemTooltips);

        for (int k = 0; k < list.size(); k++) {
            if (k == 0) {
                list.set(k, itemStack.getRarity().formatting + list.get(k));
            } else {
                list.set(k, Formatting.GRAY + list.get(k));
            }
        }

        this.renderTooltip(list, i, j);
    }

    protected void renderTooltip(String string, int i, int j) {
        this.renderTooltip(Arrays.asList(string), i, j);
    }

    protected void renderTooltip(List<String> list, int i, int j) {
        if (!list.isEmpty()) {
            GlStateManager.disableRescaleNormal();
            Lighting.turnOff();
            GlStateManager.disableLighting();
            GlStateManager.disableDepthTest();
            int k = 0;

            for (String string : list) {
                int l = this.textRenderer.getWidth(string);
                if (l > k) {
                    k = l;
                }
            }

            int m = i + 12;
            int n = j - 12;
            int o = k;
            int p = 8;
            if (list.size() > 1) {
                p += 2 + (list.size() - 1) * 10;
            }

            if (m + k > this.width) {
                m -= 28 + k;
            }

            if (n + p + 6 > this.height) {
                n = this.height - p - 6;
            }

            this.drawOffset = 300.0F;
            this.itemRenderer.zOffset = 300.0F;
            int q = -267386864;
            this.fillGradient(m - 3, n - 4, m + o + 3, n - 3, -267386864, -267386864);
            this.fillGradient(m - 3, n + p + 3, m + o + 3, n + p + 4, -267386864, -267386864);
            this.fillGradient(m - 3, n - 3, m + o + 3, n + p + 3, -267386864, -267386864);
            this.fillGradient(m - 4, n - 3, m - 3, n + p + 3, -267386864, -267386864);
            this.fillGradient(m + o + 3, n - 3, m + o + 4, n + p + 3, -267386864, -267386864);
            int r = 1347420415;
            int s = 1344798847;
            this.fillGradient(m - 3, n - 3 + 1, m - 3 + 1, n + p + 3 - 1, 1347420415, 1344798847);
            this.fillGradient(m + o + 2, n - 3 + 1, m + o + 3, n + p + 3 - 1, 1347420415, 1344798847);
            this.fillGradient(m - 3, n - 3, m + o + 3, n - 3 + 1, 1347420415, 1347420415);
            this.fillGradient(m - 3, n + p + 2, m + o + 3, n + p + 3, 1344798847, 1344798847);

            for (int t = 0; t < list.size(); t++) {
                String string2 = list.get(t);
                this.textRenderer.drawWithShadow(string2, m, n, -1);
                if (t == 0) {
                    n += 2;
                }

                n += 10;
            }

            this.drawOffset = 0.0F;
            this.itemRenderer.zOffset = 0.0F;
            GlStateManager.enableLighting();
            GlStateManager.enableDepthTest();
            Lighting.turnOn();
            GlStateManager.enableRescaleNormal();
        }
    }

    protected void renderTextHoverEffect(Text text, int i, int j) {
        if (text != null && text.getStyle().getHoverEvent() != null) {
            HoverEvent hoverEvent = text.getStyle().getHoverEvent();
            if (hoverEvent.getAction() == HoverEvent.Action.SHOW_ITEM) {
                ItemStack itemStack = null;

                try {
                    NbtElement nbtElement = SnbtParser.parse(hoverEvent.getValue().getString());
                    if (nbtElement instanceof NbtCompound) {
                        itemStack = ItemStack.fromNbt((NbtCompound)nbtElement);
                    }
                } catch (NbtException var11) {
                }

                if (itemStack != null) {
                    this.renderTooltip(itemStack, i, j);
                } else {
                    this.renderTooltip(Formatting.RED + "Invalid Item!", i, j);
                }
            } else if (hoverEvent.getAction() == HoverEvent.Action.SHOW_ENTITY) {
                if (this.minecraft.options.advancedItemTooltips) {
                    try {
                        NbtElement nbtElement2 = SnbtParser.parse(hoverEvent.getValue().getString());
                        if (nbtElement2 instanceof NbtCompound) {
                            List<String> list = Lists.newArrayList();
                            NbtCompound nbtCompound = (NbtCompound)nbtElement2;
                            list.add(nbtCompound.getString("name"));
                            if (nbtCompound.contains("type", 8)) {
                                String string = nbtCompound.getString("type");
                                list.add("Type: " + string + " (" + Entities.getId(string) + ")");
                            }

                            list.add(nbtCompound.getString("id"));
                            this.renderTooltip(list, i, j);
                        } else {
                            this.renderTooltip(Formatting.RED + "Invalid Entity!", i, j);
                        }
                    } catch (NbtException nbtException) {
                        this.renderTooltip(Formatting.RED + "Invalid Entity!", i, j);
                    }
                }
            } else if (hoverEvent.getAction() == HoverEvent.Action.SHOW_TEXT) {
                this.renderTooltip(LINE_SPLITTER.splitToList(hoverEvent.getValue().getFormattedString()), i, j);
            } else if (hoverEvent.getAction() == HoverEvent.Action.SHOW_ACHIEVEMENT) {
                Stat stat = Stats.byKey(hoverEvent.getValue().getString());
                if (stat != null) {
                    Text text2 = stat.getDecoratedName();
                    Text text3 = new TranslatableText("stats.tooltip.type." + (stat.isAchievement() ? "achievement" : "statistic"));
                    text3.getStyle().setItalic(true);
                    String string2 = stat instanceof AchievementStat ? ((AchievementStat)stat).getDescription() : null;
                    List<String> list2 = Lists.newArrayList(text2.getFormattedString(), text3.getFormattedString());
                    if (string2 != null) {
                        list2.addAll(this.textRenderer.split(string2, 150));
                    }

                    this.renderTooltip(list2, i, j);
                } else {
                    this.renderTooltip(Formatting.RED + "Invalid statistic/achievement!", i, j);
                }
            }

            GlStateManager.disableLighting();
        }
    }

    protected void insertText(String string, boolean bl) {
    }

    protected boolean handleClickEvent(Text text) {
        if (text == null) {
            return false;
        }

        ClickEvent clickEvent = text.getStyle().getClickEvent();
        if (isShiftDown()) {
            if (text.getStyle().getInsertion() != null) {
                this.insertText(text.getStyle().getInsertion(), false);
            }
        } else if (clickEvent != null) {
            if (clickEvent.getAction() == ClickEvent.Action.OPEN_URL) {
                if (!this.minecraft.options.chatLinks) {
                    return false;
                }

                try {
                    URI uRI = new URI(clickEvent.getValue());
                    String string = uRI.getScheme();
                    if (string == null) {
                        throw new URISyntaxException(clickEvent.getValue(), "Missing protocol");
                    }

                    if (!HYPERTEXT_TRANSFER_PROTOCOLS.contains(string.toLowerCase())) {
                        throw new URISyntaxException(clickEvent.getValue(), "Unsupported protocol: " + string.toLowerCase());
                    }

                    if (this.minecraft.options.chatLinksPrompt) {
                        this.link = uRI;
                        this.minecraft.openScreen(new ConfirmChatLinkScreen(this, clickEvent.getValue(), 31102009, false));
                    } else {
                        this.openLink(uRI);
                    }
                } catch (URISyntaxException uRISyntaxException) {
                    LOGGER.error("Can't open url for {}", clickEvent, uRISyntaxException);
                }
            } else if (clickEvent.getAction() == ClickEvent.Action.OPEN_FILE) {
                URI uRI2 = new File(clickEvent.getValue()).toURI();
                this.openLink(uRI2);
            } else if (clickEvent.getAction() == ClickEvent.Action.SUGGEST_COMMAND) {
                this.insertText(clickEvent.getValue(), true);
            } else if (clickEvent.getAction() == ClickEvent.Action.RUN_COMMAND) {
                this.sendChatMessage(clickEvent.getValue(), false);
            } else {
                LOGGER.error("Don't know how to handle {}", new Object[]{clickEvent});
            }

            return true;
        }

        return false;
    }

    public void sendChatMessage(String string) {
        this.sendChatMessage(string, true);
    }

    public void sendChatMessage(String string, boolean bl) {
        if (bl) {
            this.minecraft.gui.getChat().addRecentMessage(string);
        }

        this.minecraft.player.sendChat(string);
    }

    protected void mouseClicked(int i, int j, int k) {
        if (k == 0) {
            for (int l = 0; l < this.buttons.size(); l++) {
                ButtonWidget buttonWidget = this.buttons.get(l);
                if (buttonWidget.mouseClicked(this.minecraft, i, j)) {
                    this.lastClickedButton = buttonWidget;
                    buttonWidget.playClickSound(this.minecraft.getSoundManager());
                    this.buttonClicked(buttonWidget);
                }
            }
        }
    }

    protected void mouseReleased(int i, int j, int k) {
        if (this.lastClickedButton != null && k == 0) {
            this.lastClickedButton.mouseReleased(i, j);
            this.lastClickedButton = null;
        }
    }

    protected void mouseDragged(int i, int j, int k, long l) {
    }

    protected void buttonClicked(ButtonWidget buttonWidget) {
    }

    public void init(Minecraft minecraft, int i, int j) {
        this.minecraft = minecraft;
        this.itemRenderer = minecraft.getItemRenderer();
        this.textRenderer = minecraft.textRenderer;
        this.width = i;
        this.height = j;
        this.buttons.clear();
        this.init();
    }

    public void setSize(int i, int j) {
        this.width = i;
        this.height = j;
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
        int i = Mouse.getEventX() * this.width / this.minecraft.width;
        int j = this.height - Mouse.getEventY() * this.height / this.minecraft.height - 1;
        int k = Mouse.getEventButton();
        if (Mouse.getEventButtonState()) {
            if (this.minecraft.options.touchscreen && this.multiTouch++ > 0) {
                return;
            }

            this.lastButton = k;
            this.lastUpdateTime = Minecraft.getTime();
            this.mouseClicked(i, j, this.lastButton);
        } else if (k != -1) {
            if (this.minecraft.options.touchscreen && --this.multiTouch > 0) {
                return;
            }

            this.lastButton = -1;
            this.mouseReleased(i, j, k);
        } else if (this.lastButton != -1 && this.lastUpdateTime > 0L) {
            long l = Minecraft.getTime() - this.lastUpdateTime;
            this.mouseDragged(i, j, this.lastButton, l);
        }
    }

    public void handleKeyboard() {
        char c = Keyboard.getEventCharacter();
        if (Keyboard.getEventKey() == 0 && c >= ' ' || Keyboard.getEventKeyState()) {
            this.keyPressed(c, Keyboard.getEventKey());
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

    public void renderBackground(int i) {
        if (this.minecraft.world != null) {
            this.fillGradient(0, 0, this.width, this.height, -1072689136, -804253680);
        } else {
            this.drawBackgroundTexture(i);
        }
    }

    public void drawBackgroundTexture(int i) {
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        this.minecraft.getTextureManager().bind(BACKGROUND_LOCATION);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        float f = 32.0F;
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
        bufferBuilder.vertex(0.0, this.height, 0.0).texture(0.0, this.height / 32.0F + i).color(64, 64, 64, 255).nextVertex();
        bufferBuilder.vertex(this.width, this.height, 0.0).texture(this.width / 32.0F, this.height / 32.0F + i).color(64, 64, 64, 255).nextVertex();
        bufferBuilder.vertex(this.width, 0.0, 0.0).texture(this.width / 32.0F, i).color(64, 64, 64, 255).nextVertex();
        bufferBuilder.vertex(0.0, 0.0, 0.0).texture(0.0, i).color(64, 64, 64, 255).nextVertex();
        tesselator.end();
    }

    public boolean shouldPauseGame() {
        return true;
    }

    @Override
    public void confirmResult(boolean bl, int i) {
        if (i == 31102009) {
            if (bl) {
                this.openLink(this.link);
            }

            this.link = null;
            this.minecraft.openScreen(this);
        }
    }

    private void openLink(URI uRI) {
        try {
            Class<?> class_ = Class.forName("java.awt.Desktop");
            Object object = class_.getMethod("getDesktop").invoke(null);
            class_.getMethod("browse", URI.class).invoke(object, uRI);
        } catch (Throwable throwable) {
            Throwable throwable2 = throwable.getCause();
            LOGGER.error("Couldn't open link: {}", new Object[]{throwable2 == null ? "<UNKNOWN>" : throwable2.getMessage()});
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

    public static boolean isCut(int i) {
        return i == 45 && isControlDown() && !isShiftDown() && !isAltDown();
    }

    public static boolean isPaste(int i) {
        return i == 47 && isControlDown() && !isShiftDown() && !isAltDown();
    }

    public static boolean isCopy(int i) {
        return i == 46 && isControlDown() && !isShiftDown() && !isAltDown();
    }

    public static boolean isSelectAll(int i) {
        return i == 30 && isControlDown() && !isShiftDown() && !isAltDown();
    }

    public void resize(Minecraft minecraft, int i, int j) {
        this.init(minecraft, i, j);
    }
}

