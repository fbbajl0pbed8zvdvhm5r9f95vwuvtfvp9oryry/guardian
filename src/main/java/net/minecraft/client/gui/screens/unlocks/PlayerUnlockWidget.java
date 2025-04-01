package net.minecraft.client.gui.screens.unlocks;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.advancements.AdvancementWidgetType;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Holder;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.players.PlayerUnlock;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@Environment(EnvType.CLIENT)
public class PlayerUnlockWidget {
    private static final ResourceLocation TITLE_BOX_SPRITE = ResourceLocation.withDefaultNamespace("advancements/title_box");
    private static final int HEIGHT = 26;
    private static final int BOX_X = 0;
    private static final int BOX_WIDTH = 200;
    private static final int FRAME_WIDTH = 26;
    private static final int ICON_X = 8;
    private static final int ICON_Y = 5;
    private static final int ICON_WIDTH = 26;
    private static final int TITLE_PADDING_LEFT = 3;
    private static final int TITLE_PADDING_RIGHT = 5;
    private static final int TITLE_X = 32;
    private static final int TITLE_PADDING_TOP = 9;
    private static final int TITLE_PADDING_BOTTOM = 8;
    private static final int TITLE_MAX_WIDTH = 163;
    private static final int TITLE_MIN_WIDTH = 80;
    private static final int[] TEST_SPLIT_OFFSETS = new int[]{0, 10, -10, 25, -25};
    private static final List<FormattedCharSequence> MYSTERY_TITLE = List.of(FormattedCharSequence.forward("much mystery", Style.EMPTY.withObfuscated(true)));
    private final PlayerUnlocksTab tab;
    private final Holder<PlayerUnlock> node;
    final DisplayInfo display;
    final Minecraft minecraft;
    private final int cost;
    @Nullable
    private PlayerUnlockWidget parent;
    private final List<PlayerUnlockWidget> children = Lists.newArrayList();
    private final boolean hasExclusiveKey;
    private boolean activeExclusive;
    private PlayerUnlock.UnlockVisibility visibility;
    private boolean unlocked;
    @Nullable
    private PlayerUnlockWidget.TooltipInfo tooltipInfo;

    public PlayerUnlockWidget(
        PlayerUnlocksTab playerUnlocksTab,
        Minecraft minecraft,
        Holder<PlayerUnlock> holder,
        DisplayInfo displayInfo,
        PlayerUnlock.UnlockVisibility unlockVisibility,
        boolean bl,
        int i,
        boolean bl2,
        boolean bl3
    ) {
        this.tab = playerUnlocksTab;
        this.node = holder;
        this.display = displayInfo;
        this.minecraft = minecraft;
        this.hasExclusiveKey = bl2;
        this.activeExclusive = bl3;
        this.visibility = unlockVisibility;
        this.unlocked = bl;
        this.cost = i;
    }

    protected int getX() {
        return Mth.floor(this.display.getX() * 28.0F);
    }

    protected int getY() {
        return Mth.floor(this.display.getY() * 27.0F);
    }

    int getMaxStatusWidth() {
        int i = 8;
        Component component = Component.translatable("unlocks.screen.unlocked");
        Component component2 = Component.translatable("unlocks.screen.locked");
        if (this.hasExclusiveKey) {
            Component component3 = Component.translatable("unlocks.screen.active");
            Component component4 = Component.translatable("unlocks.screen.inactive");
            return Math.max(
                    Math.max(this.minecraft.font.width(component3), this.minecraft.font.width(component4)),
                    Math.max(this.minecraft.font.width(component), this.minecraft.font.width(component2))
                )
                + 8;
        } else {
            return Math.max(this.minecraft.font.width(component), this.minecraft.font.width(component2)) + 8;
        }
    }

    private static float getMaxWidth(StringSplitter stringSplitter, List<FormattedText> list) {
        return (float)list.stream().mapToDouble(stringSplitter::stringWidth).max().orElse(0.0);
    }

    List<FormattedText> findOptimalLines(Component component, int i) {
        StringSplitter stringSplitter = this.minecraft.font.getSplitter();
        List<FormattedText> list = null;
        float f = Float.MAX_VALUE;

        for (int j : TEST_SPLIT_OFFSETS) {
            List<FormattedText> list2 = stringSplitter.splitLines(component, i - j, Style.EMPTY);
            float g = Math.abs(getMaxWidth(stringSplitter, list2) - i);
            if (g <= 10.0F) {
                return list2;
            }

            if (g < f) {
                f = g;
                list = list2;
            }
        }

        return list;
    }

    private PlayerUnlockWidget getFirstVisibleParent(Holder<PlayerUnlock> holder) {
        Optional<Holder<PlayerUnlock>> optional;
        for (optional = holder.value().parent(); optional.isPresent(); optional = optional.get().value().parent()) {
            PlayerUnlockWidget playerUnlockWidget = this.tab.getWidget(optional.get());
            if (playerUnlockWidget != null && playerUnlockWidget.isVisibleAtAll()) {
                break;
            }
        }

        return this.tab.getWidget(optional.orElse(holder));
    }

    public void drawConnectivity(GuiGraphics guiGraphics, int i, int j, boolean bl) {
        if (this.parent != null) {
            int k = i + this.parent.getX() + 13;
            int l = i + this.parent.getX() + 26 + 4;
            int m = j + this.parent.getY() + 13;
            int n = i + this.getX() + 13;
            int o = j + this.getY() + 13;
            int p = bl ? -16777216 : -1;
            if (bl) {
                guiGraphics.hLine(l, k, m - 1, p);
                guiGraphics.hLine(l + 1, k, m, p);
                guiGraphics.hLine(l, k, m + 1, p);
                guiGraphics.hLine(n, l - 1, o - 1, p);
                guiGraphics.hLine(n, l - 1, o, p);
                guiGraphics.hLine(n, l - 1, o + 1, p);
                guiGraphics.vLine(l - 1, o, m, p);
                guiGraphics.vLine(l + 1, o, m, p);
            } else {
                guiGraphics.hLine(l, k, m, p);
                guiGraphics.hLine(n, l, o, p);
                guiGraphics.vLine(l, o, m, p);
            }
        }

        for (PlayerUnlockWidget playerUnlockWidget : this.children) {
            if (playerUnlockWidget.isVisibleAtAll()) {
                playerUnlockWidget.drawConnectivity(guiGraphics, i, j, bl);
            }
        }
    }

    public void draw(GuiGraphics guiGraphics, int i, int j) {
        if (!this.display.isHidden() || this.unlocked) {
            ResourceLocation resourceLocation = this.getSpriteType().frameSprite(this.getFrameShape());
            guiGraphics.blitSprite(RenderType::guiTextured, resourceLocation, i + this.getX() + 3, j + this.getY(), 26, 26);
            ItemStack itemStack = this.getIconItem();
            if (itemStack != null) {
                guiGraphics.renderFakeItem(itemStack, i + this.getX() + 8, j + this.getY() + 5);
            }
        }

        for (PlayerUnlockWidget playerUnlockWidget : this.children) {
            if (playerUnlockWidget.isVisibleAtAll()) {
                playerUnlockWidget.draw(guiGraphics, i, j);
            }
        }
    }

    private AdvancementType getFrameShape() {
        return this.visibility == PlayerUnlock.UnlockVisibility.MYSTERY ? AdvancementType.CHALLENGE : this.display.getType();
    }

    @Nullable
    private ItemStack getIconItem() {
        if (this.visibility == PlayerUnlock.UnlockVisibility.MYSTERY) {
            return Items.POISONOUS_POTATO.getDefaultInstance();
        } else {
            return this.visibility == PlayerUnlock.UnlockVisibility.VISIBLE ? this.display.getIcon() : null;
        }
    }

    private PlayerUnlockWidget.TooltipInfo tooltipInfo() {
        if (this.tooltipInfo == null) {
            this.tooltipInfo = new PlayerUnlockWidget.TooltipInfo();
        }

        return this.tooltipInfo;
    }

    public int getWidth() {
        return this.tooltipInfo().width;
    }

    public void unlock(boolean bl) {
        this.unlocked = bl;
    }

    public void visibility(PlayerUnlock.UnlockVisibility unlockVisibility) {
        this.visibility = unlockVisibility;
    }

    public void isActiveExclusive(boolean bl) {
        this.activeExclusive = bl;
    }

    public void addChild(PlayerUnlockWidget playerUnlockWidget) {
        this.children.add(playerUnlockWidget);
    }

    public void drawHover(GuiGraphics guiGraphics, int i, int j, float f, int k, int l, int m, int n) {
        if (!this.isVisibleAtAll()) {
            guiGraphics.blitSprite(
                RenderType::guiTextured, AdvancementWidgetType.UNOBTAINED.frameSprite(this.getFrameShape()), i + this.getX() + 3, j + this.getY(), 26, 26
            );
        } else {
            PlayerUnlockWidget.TooltipInfo tooltipInfo = this.tooltipInfo();
            Font font = this.minecraft.font;
            int o = 9 * tooltipInfo.titleLines.size() + 9 + 8;
            int p = j + this.getY() + (26 - o) / 2;
            int q = p + o;
            int r = this.getDescriptionText().size() * 9;
            int s = 6 + r;
            boolean bl = k + i + this.getX() + tooltipInfo.width + 26 >= this.tab.getScreen().width;
            Component component = Component.empty();
            if (this.visibility == PlayerUnlock.UnlockVisibility.VISIBLE) {
                if (this.unlocked) {
                    if (this.hasExclusiveKey) {
                        component = this.activeExclusive ? Component.translatable("unlocks.screen.active") : Component.translatable("unlocks.screen.inactive");
                    } else {
                        component = Component.translatable("unlocks.screen.unlocked");
                    }
                } else {
                    boolean bl2 = this.minecraft.player.experienceLevel >= this.cost;
                    ChatFormatting chatFormatting = bl2 ? ChatFormatting.GREEN : ChatFormatting.RED;
                    component = Component.translatable("unlocks.screen.locked", Component.literal(String.valueOf(this.cost)).withStyle(chatFormatting));
                }
            }

            int t = font.width(component);
            boolean bl3 = q + s >= n;
            int u;
            if (bl) {
                u = i + this.getX() - tooltipInfo.width + 26 + 6;
            } else {
                u = i + this.getX();
            }

            int w = o + s;
            if (!tooltipInfo.description.isEmpty()) {
                if (bl3) {
                    guiGraphics.blitSprite(RenderType::guiTextured, TITLE_BOX_SPRITE, u, q - w, tooltipInfo.width, w);
                } else {
                    guiGraphics.blitSprite(RenderType::guiTextured, TITLE_BOX_SPRITE, u, p, tooltipInfo.width, w);
                }
            }

            AdvancementWidgetType advancementWidgetType = this.getSpriteType();
            guiGraphics.blitSprite(RenderType::guiTextured, advancementWidgetType.boxSprite(), u, p, tooltipInfo.width, o);
            guiGraphics.blitSprite(
                RenderType::guiTextured, advancementWidgetType.frameSprite(this.display.getType()), i + this.getX() + 3, j + this.getY(), 26, 26
            );
            int x = u + 5;
            if (bl) {
                this.drawMultilineText(guiGraphics, this.getTitleText(), x, p + 9, -1);
                guiGraphics.drawString(font, component, i + this.getX() - t, p + 9, -1);
            } else {
                this.drawMultilineText(guiGraphics, this.getTitleText(), i + this.getX() + 32, p + 9, -1);
                guiGraphics.drawString(font, component, i + this.getX() + tooltipInfo.width - t - 5, p + 9, -1);
            }

            if (bl3) {
                this.drawMultilineText(guiGraphics, this.getDescriptionText(), x, p - r + 1, -16711936);
            } else {
                this.drawMultilineText(guiGraphics, this.getDescriptionText(), x, q, -16711936);
            }

            ItemStack itemStack = this.getIconItem();
            if (itemStack != null) {
                guiGraphics.renderFakeItem(itemStack, i + this.getX() + 8, j + this.getY() + 5);
            }
        }
    }

    private AdvancementWidgetType getSpriteType() {
        if (this.unlocked) {
            return this.activeExclusive ? AdvancementWidgetType.OBTAINED_ACTIVE : AdvancementWidgetType.OBTAINED;
        }

        boolean bl = this.parent == null || this.parent.unlocked;
        return bl && this.visibility == PlayerUnlock.UnlockVisibility.VISIBLE ? AdvancementWidgetType.UNOBTAINED : AdvancementWidgetType.UNOBTAINED_LOCKED;
    }

    private List<FormattedCharSequence> getTitleText() {
        return this.visibility == PlayerUnlock.UnlockVisibility.VISIBLE ? this.tooltipInfo().titleLines : MYSTERY_TITLE;
    }

    private List<FormattedCharSequence> getDescriptionText() {
        return this.visibility == PlayerUnlock.UnlockVisibility.VISIBLE ? this.tooltipInfo().description : this.tooltipInfo().hint;
    }

    private void drawMultilineText(GuiGraphics guiGraphics, List<FormattedCharSequence> list, int i, int j, int k) {
        Font font = this.minecraft.font;

        for (int l = 0; l < list.size(); l++) {
            guiGraphics.drawString(font, list.get(l), i, j + l * 9, k);
        }
    }

    public boolean isMouseOver(int i, int j, int k, int l) {
        if (this.display.isHidden() && !this.unlocked) {
            return false;
        }

        if (!this.isVisibleAtAll()) {
            return false;
        }

        int m = i + this.getX();
        int n = m + 26;
        int o = j + this.getY();
        int p = o + 26;
        return k >= m && k <= n && l >= o && l <= p;
    }

    private boolean isVisibleAtAll() {
        return this.minecraft.player.connection.getUnlocks().isVisibleAtAll(this.node);
    }

    public void attachToParent() {
        if (this.parent == null && this.node.value().parent().isPresent()) {
            this.parent = this.getFirstVisibleParent(this.node);
            if (this.parent != null) {
                this.parent.addChild(this);
            }
        }
    }

    public void onClicked() {
        if (!this.unlocked) {
            this.minecraft.player.buyUnlock(this.node);
        } else {
            this.minecraft.player.reactivateUnlock(this.node);
        }
    }

    @Environment(EnvType.CLIENT)
    class TooltipInfo {
        final List<FormattedCharSequence> titleLines = PlayerUnlockWidget.this.minecraft.font.split(PlayerUnlockWidget.this.display.getTitle(), 163);
        final int width;
        final List<FormattedCharSequence> description;
        final List<FormattedCharSequence> hint;

        public TooltipInfo() {
            int i = Math.max(this.titleLines.stream().mapToInt(PlayerUnlockWidget.this.minecraft.font::width).max().orElse(0), 80);
            int j = PlayerUnlockWidget.this.getMaxStatusWidth();
            int k = 29 + i + j;
            this.description = Language.getInstance()
                .getVisualOrder(
                    PlayerUnlockWidget.this.findOptimalLines(
                        ComponentUtils.mergeStyles(
                            PlayerUnlockWidget.this.display.getDescription().copy(),
                            Style.EMPTY.withColor(PlayerUnlockWidget.this.display.getType().getChatColor())
                        ),
                        k
                    )
                );

            for (FormattedCharSequence formattedCharSequence : this.description) {
                k = Math.max(k, PlayerUnlockWidget.this.minecraft.font.width(formattedCharSequence));
            }

            Component component = Component.translatable(
                "unlocks.screen.hint", ComponentUtils.mergeStyles(PlayerUnlockWidget.this.display.getHint().copy(), Style.EMPTY.withColor(ChatFormatting.GRAY))
            );
            this.hint = Language.getInstance().getVisualOrder(PlayerUnlockWidget.this.findOptimalLines(component, k));

            for (FormattedCharSequence formattedCharSequence2 : this.hint) {
                k = Math.max(k, PlayerUnlockWidget.this.minecraft.font.width(formattedCharSequence2));
            }

            this.width = k + 3 + 5;
        }
    }
}

