package net.minecraft.client.gui.screen;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractContainerEventHandler;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.LabelWidget;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.InputConstants;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.item.ItemStack;
import net.minecraft.item.TooltipFlag;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Formatting;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Utils;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public abstract class Screen extends AbstractContainerEventHandler implements ConfirmationListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Set<String> HYPERTEXT_TRANSFER_PROTOCOLS = Sets.newHashSet("http", "https");
    private static final Splitter LINE_SPLITTER = Splitter.on('\n');
    protected final List<GuiEventListener> children = new ArrayList<>();
    protected Minecraft minecraft;
    protected ItemRenderer itemRenderer;
    public int width;
    public int height;
    protected final List<ButtonWidget> buttons = Lists.newArrayList();
    protected final List<LabelWidget> labels = Lists.newArrayList();
    public boolean passEvents;
    protected TextRenderer textRenderer;
    private URI link;
    private boolean focused;

    public void render(int i, int j, float f) {
        for (int k = 0; k < this.buttons.size(); k++) {
            this.buttons.get(k).render(i, j, f);
        }

        for (int l = 0; l < this.labels.size(); l++) {
            this.labels.get(l).render(i, j, f);
        }
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 256 && this.shouldCloseOnEsc()) {
            this.close();
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    public boolean shouldCloseOnEsc() {
        return true;
    }

    public void close() {
        this.minecraft.openScreen(null);
    }

    protected <T extends ButtonWidget> T addButton(T buttonWidget) {
        this.buttons.add(buttonWidget);
        this.children.add(buttonWidget);
        return buttonWidget;
    }

    protected void renderTooltip(ItemStack itemStack, int i, int j) {
        this.renderTooltip(this.getTooltip(itemStack), i, j);
    }

    public List<String> getTooltip(ItemStack itemStack) {
        List<String> list = itemStack.getTooltip(
            this.minecraft.player, this.minecraft.options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL
        );

        for (int i = 0; i < list.size(); i++) {
            if (i == 0) {
                list.set(i, itemStack.getRarity().formatting + list.get(i));
            } else {
                list.set(i, Formatting.GRAY + list.get(i));
            }
        }

        return list;
    }

    public void renderTooltip(String string, int i, int j) {
        this.renderTooltip(Arrays.asList(string), i, j);
    }

    public void setFocused(boolean bl) {
        this.focused = bl;
    }

    public boolean isFocused() {
        return this.focused;
    }

    public void renderTooltip(List<String> list, int i, int j) {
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
                ItemStack itemStack = ItemStack.EMPTY;

                try {
                    NbtElement nbtElement = SnbtParser.parse(hoverEvent.getValue().getString());
                    if (nbtElement instanceof NbtCompound) {
                        itemStack = new ItemStack((NbtCompound)nbtElement);
                    }
                } catch (NbtException var9) {
                }

                if (itemStack.isEmpty()) {
                    this.renderTooltip(Formatting.RED + "Invalid Item!", i, j);
                } else {
                    this.renderTooltip(itemStack, i, j);
                }
            } else if (hoverEvent.getAction() == HoverEvent.Action.SHOW_ENTITY) {
                if (this.minecraft.options.advancedItemTooltips) {
                    try {
                        NbtCompound nbtCompound = SnbtParser.parse(hoverEvent.getValue().getString());
                        List<String> list = Lists.newArrayList();
                        list.add(nbtCompound.getString("name"));
                        if (nbtCompound.contains("type", 8)) {
                            String string = nbtCompound.getString("type");
                            list.add("Type: " + string);
                        }

                        list.add(nbtCompound.getString("id"));
                        this.renderTooltip(list, i, j);
                    } catch (NbtException nbtException) {
                        this.renderTooltip(Formatting.RED + "Invalid Entity!", i, j);
                    }
                }
            } else if (hoverEvent.getAction() == HoverEvent.Action.SHOW_TEXT) {
                this.renderTooltip(this.minecraft.textRenderer.split(hoverEvent.getValue().getFormattedString(), Math.max(this.width / 2, 200)), i, j);
            }

            GlStateManager.disableLighting();
        }
    }

    protected void insertText(String string, boolean bl) {
    }

    public boolean handleClickEvent(Text text) {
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

                    if (!HYPERTEXT_TRANSFER_PROTOCOLS.contains(string.toLowerCase(Locale.ROOT))) {
                        throw new URISyntaxException(clickEvent.getValue(), "Unsupported protocol: " + string.toLowerCase(Locale.ROOT));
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
                LOGGER.error("Don't know how to handle {}", clickEvent);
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

    public void init(Minecraft minecraft, int i, int j) {
        this.minecraft = minecraft;
        this.itemRenderer = minecraft.getItemRenderer();
        this.textRenderer = minecraft.textRenderer;
        this.width = i;
        this.height = j;
        this.buttons.clear();
        this.children.clear();
        this.init();
    }

    @Override
    public List<? extends GuiEventListener> children() {
        return this.children;
    }

    protected void init() {
        this.children.addAll(this.labels);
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
        Utils.getOS().openUri(uRI);
    }

    public static boolean isControlDown() {
        return Minecraft.IS_MAC ? InputConstants.getKey(343) || InputConstants.getKey(347) : InputConstants.getKey(341) || InputConstants.getKey(345);
    }

    public static boolean isShiftDown() {
        return InputConstants.getKey(340) || InputConstants.getKey(344);
    }

    public static boolean isAltDown() {
        return InputConstants.getKey(342) || InputConstants.getKey(346);
    }

    public static boolean isCut(int i) {
        return i == 88 && isControlDown() && !isShiftDown() && !isAltDown();
    }

    public static boolean isPaste(int i) {
        return i == 86 && isControlDown() && !isShiftDown() && !isAltDown();
    }

    public static boolean isCopy(int i) {
        return i == 67 && isControlDown() && !isShiftDown() && !isAltDown();
    }

    public static boolean isSelectAll(int i) {
        return i == 65 && isControlDown() && !isShiftDown() && !isAltDown();
    }

    public void resize(Minecraft minecraft, int i, int j) {
        this.init(minecraft, i, j);
    }

    public final void wrapScreenError(Runnable runnable, String string) {
        try {
            runnable.run();
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, string);
            CrashReportCategory crashReportCategory = crashReport.addCategory("Affected screen");
            crashReportCategory.add("Screen name", () -> this.getClass().getCanonicalName());
            throw new CrashException(crashReport);
        }
    }
}

