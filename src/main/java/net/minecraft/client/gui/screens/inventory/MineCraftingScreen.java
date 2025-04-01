package net.minecraft.client.gui.screens.inventory;

import com.mojang.blaze3d.platform.Lighting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.GhettoSpline;
import net.minecraft.world.inventory.MineCraftingDrawerSlot;
import net.minecraft.world.inventory.MineCraftingMenu;
import net.minecraft.world.inventory.MineCraftingSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.entity.MineCrafterBlockEntity;
import net.minecraft.world.phys.Vec2;

@Environment(EnvType.CLIENT)
public class MineCraftingScreen extends AbstractContainerScreen<MineCraftingMenu> {
    private static final ResourceLocation CONTAINER_SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/slot");
    private static final ResourceLocation CONTAINER_SLOT_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace("container/crafter/disabled_slot");
    private static final ResourceLocation BANNER_SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/slot/level");
    private static final ResourceLocation SCROLLER_SPRITE = ResourceLocation.withDefaultNamespace("container/loom/scroller");
    private static final ResourceLocation SCROLLER_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace("container/loom/scroller_disabled");
    private static final ResourceLocation DONATE_BG_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/mine_crafter_donate.png");
    private static final ResourceLocation BG_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/mine_crafter.png");
    private static final ResourceLocation BG_HINTS_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/mine_crafter_hints.png");
    private static final ResourceLocation BG_BOSS_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/mine_crafter_boss.png");
    private static final ResourceLocation BG_BOSS_ACTIVE_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/mine_crafter_boss_active.png");
    private static final ResourceLocation BG_ACTIVE_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/mine_crafter_active.png");
    private static final ResourceLocation BG_WON_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/mine_crafter_won.png");
    private static final ResourceLocation BG_FAIL_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/mine_crafter_fail.png");
    private static final ResourceLocation EXPERIENCE_BAR_BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("hud/experience_bar_background");
    private static final ResourceLocation EXPERIENCE_BAR_PROGRESS_SPRITE = ResourceLocation.withDefaultNamespace("hud/experience_bar_progress");
    private static final ResourceLocation NO_HINTS_SPRITE = ResourceLocation.withDefaultNamespace("container/crafter/all_unlocked");
    private static final int SCROLLER_FULL_HEIGHT = 70;
    public static final int SCROLL_X_POS = 174;
    public static final int SCROLL_Y_POS = 124;
    private static final int SCROLLER_WIDTH = 12;
    private static final int SCROLLER_HEIGHT = 15;
    private final SpriteIconButton donateButton;
    private float scrollOffs;
    private boolean scrolling;
    private int startRow;
    private final float[] rot = new float[]{0.0F, 0.0F};
    private final float[] mapRot = new float[]{0.0F, 0.0F};
    private int ticks = 0;
    private final int speed = 240;

    public MineCraftingScreen(MineCraftingMenu mineCraftingMenu, Inventory inventory, Component component) {
        super(mineCraftingMenu, inventory, component);
        this.donateButton = SpriteIconButton.builder(Component.empty(), this::donateExperienceToMineCrafter, true)
            .sprite(ResourceLocation.withDefaultNamespace("icon/donate_experience"), 24, 24)
            .size(24, 24)
            .build();
        this.donateButton.setTooltip(Tooltip.create(Component.translatable("container.mine_crafter.donate", 20)));
    }

    private void donateExperienceToMineCrafter(Button button) {
        this.minecraft.player.donateExperienceToMineCrafter();
    }

    @Override
    protected void init() {
        this.imageWidth = 193;
        this.imageHeight = 205;
        super.init();
        this.addWidget(this.donateButton);
        this.startRow = 0;
        this.scrollTo(this.startRow);
    }

    @Override
    protected void slotClicked(Slot slot, int i, int j, ClickType clickType) {
        super.slotClicked(slot, i, j, clickType);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int i, int j) {
        if (this.menu.isMineCompleted()) {
            if (this.menu.wasMineSuccess()) {
                guiGraphics.drawString(this.font, Component.translatable("container.mine_crafter.won"), this.titleLabelX, this.titleLabelY, 4210752, false);
            } else {
                guiGraphics.drawString(this.font, Component.translatable("container.mine_crafter.fail"), this.titleLabelX, this.titleLabelY, 4210752, false);
            }
        }

        if (!this.menu.isBossMine() || this.menu.isMineCompleted()) {
            if (this.menu.isMineActive()) {
                guiGraphics.drawString(this.font, Component.translatable("container.mine_crafter.active"), this.titleLabelX, this.titleLabelY, 4210752, false);
            } else if (!this.menu.isMineCompleted()) {
                guiGraphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 4210752, false);
            }

            guiGraphics.drawString(
                this.font, Component.translatable("container.mine_crafter.drawer"), this.inventoryLabelX, this.inventoryLabelY + 39, 4210752, false
            );
            if (this.menu.allEffectsAreUnlocked()) {
                MutableComponent mutableComponent = Component.translatable("container.mine_crafter.no_hints");
                int k = this.getFont().width(mutableComponent);
                guiGraphics.drawString(this.font, mutableComponent, this.titleLabelX + 250 - k / 2, this.titleLabelY, 4210752, false);
            } else {
                MutableComponent mutableComponent2 = Component.translatable("container.mine_crafter.hints");
                int l = this.getFont().width(mutableComponent2);
                guiGraphics.drawString(this.font, mutableComponent2, this.titleLabelX + 250 - l / 2, this.titleLabelY, 4210752, false);
            }
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int i, int j, float f) {
        super.render(guiGraphics, i, j, f);
        if (!this.menu.isBossMine() || this.menu.isMineCompleted()) {
            this.renderExperienceBar(guiGraphics, i, j, f);
            this.renderExperienceLevel(guiGraphics);
        }

        this.renderTooltip(guiGraphics, i, j);
    }

    private void renderExperienceBar(GuiGraphics guiGraphics, int i, int j, float f) {
        int k = 160;
        int l = this.leftPos + 4;
        int m = MineCrafterBlockEntity.experienceRequiredForLevel(this.menu.getCurrentLevel());
        if (m > 0) {
            int n = (int)((float)this.menu.getCurrentExp() / m * 161.0F);
            int o = this.topPos - 16;
            guiGraphics.blitSprite(RenderType::guiTextured, EXPERIENCE_BAR_BACKGROUND_SPRITE, l, o, 160, 11);
            if (n > 0) {
                guiGraphics.blitSprite(RenderType::guiTextured, EXPERIENCE_BAR_PROGRESS_SPRITE, 182, 11, 0, 0, l, o, n, 11);
            }
        }

        this.donateButton.setPosition(this.leftPos + this.imageWidth - 28, this.topPos - 23);
        this.donateButton.render(guiGraphics, i, j, f);
    }

    private void renderExperienceLevel(GuiGraphics guiGraphics) {
        int i = this.menu.getCurrentLevel() + 1;
        String string = Component.translatable(
                "container.mine_crafter.level", i, this.menu.getCurrentExp(), MineCrafterBlockEntity.experienceRequiredForLevel(this.menu.getCurrentLevel())
            )
            .getString();
        int j = this.leftPos + this.font.width(string) / 2;
        int k = this.topPos - 15;
        guiGraphics.drawString(this.font, string, j + 1, k, 0, false);
        guiGraphics.drawString(this.font, string, j - 1, k, 0, false);
        guiGraphics.drawString(this.font, string, j, k + 1, 0, false);
        guiGraphics.drawString(this.font, string, j, k - 1, 0, false);
        guiGraphics.drawString(this.font, string, j, k, 8453920, false);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        this.ticks = (this.ticks + 1) % 240;
        this.mapRot[1] = this.mapRot[1] + 0.5F;
        this.rot[1] = this.rot[1] + 0.3F;
        long l = this.menu.getCraftingSlots().stream().filter(Slot::hasItem).count();

        for (Slot slot : this.menu.slots) {
            if (slot.shouldMove()) {
                this.moveSlot(slot, l);
            }
        }

        this.donateButton.active = this.minecraft.player.canDonateExperienceToMineCrafter();
        this.donateButton.setFocused(false);
    }

    private void moveSlot(Slot slot, long l) {
        GhettoSpline ghettoSpline = this.menu.getSpline();
        double d = 0.5 / l * slot.getContainerSlot();
        double e = this.ticks / 240.0 + d;
        Vec2 vec2 = ghettoSpline.interpolate((float)(e + d));
        slot.x0 = vec2.x;
        slot.y0 = vec2.y;
    }

    @Override
    protected void renderSlot(GuiGraphics guiGraphics, Slot slot) {
        float f = guiGraphics.getDeltaTracker().getRealtimeDeltaTicks();
        if (slot.shouldMove()) {
            slot.x = (int)Mth.lerp(f, slot.x, slot.x0);
            slot.y = (int)Mth.lerp(f, slot.y, slot.y0);
        }

        if (slot.shouldRotate()) {
            if (slot instanceof MineCraftingSlot) {
                guiGraphics.rotation = this.mapRot[0] = Mth.lerp(f, this.mapRot[0], this.mapRot[1]);
            } else {
                guiGraphics.rotation = this.rot[0] = Mth.lerp(f, this.rot[0], this.rot[1]);
            }
        }

        super.renderSlot(guiGraphics, slot);
        guiGraphics.rotation = 0.0F;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float f, int i, int j) {
        int k = this.leftPos;
        int l = this.topPos;
        if (!this.menu.isBossMine() || this.menu.isMineCompleted()) {
            guiGraphics.blit(RenderType::guiTextured, DONATE_BG_LOCATION, k, l - 20, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
        }

        if (this.menu.isMineActive()) {
            guiGraphics.blit(
                RenderType::guiTextured,
                this.menu.isBossMine() ? BG_BOSS_ACTIVE_LOCATION : BG_ACTIVE_LOCATION,
                k,
                l,
                0.0F,
                0.0F,
                this.imageWidth,
                this.imageHeight,
                256,
                256
            );
        } else if (this.menu.isMineCompleted()) {
            if (this.menu.wasMineSuccess()) {
                guiGraphics.blit(RenderType::guiTextured, BG_WON_LOCATION, k, l, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
            } else {
                guiGraphics.blit(RenderType::guiTextured, BG_FAIL_LOCATION, k, l, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
            }
        } else {
            guiGraphics.blit(
                RenderType::guiTextured, this.menu.isBossMine() ? BG_BOSS_LOCATION : BG_LOCATION, k, l, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256
            );
        }

        if (!this.menu.isMineActive() && !this.menu.isMineCompleted()) {
            for (MineCraftingSlot mineCraftingSlot : this.menu.getCraftingSlots()) {
                if (mineCraftingSlot.isActive()) {
                    if (!mineCraftingSlot.randomSlot && !this.menu.isBossMine()) {
                        guiGraphics.blitSprite(RenderType::guiTextured, CONTAINER_SLOT_SPRITE, k + mineCraftingSlot.x - 1, l + mineCraftingSlot.y - 1, 18, 18);
                    } else {
                        guiGraphics.blitSprite(
                            RenderType::guiTextured, CONTAINER_SLOT_DISABLED_SPRITE, k + mineCraftingSlot.x - 1, l + mineCraftingSlot.y - 1, 18, 18
                        );
                    }
                }
            }

            for (MineCraftingDrawerSlot mineCraftingDrawerSlot : this.menu.getDrawerSlots()) {
                if (mineCraftingDrawerSlot.isActive() && (!mineCraftingDrawerSlot.couldBeAddedToMine() || this.menu.isBossMine())) {
                    guiGraphics.blitSprite(
                        RenderType::guiTextured, CONTAINER_SLOT_DISABLED_SPRITE, k + mineCraftingDrawerSlot.x - 1, l + mineCraftingDrawerSlot.y - 1, 18, 18
                    );
                }
            }
        }

        Slot slot = this.menu.getResultSlot();
        guiGraphics.blitSprite(RenderType::guiTextured, BANNER_SLOT_SPRITE, k + slot.x, l + slot.y, 16, 16);
        if (!this.menu.isBossMine() || this.menu.isMineCompleted()) {
            guiGraphics.blit(RenderType::guiTextured, BG_HINTS_LOCATION, k + 200, l, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
            if (this.menu.allEffectsAreUnlocked()) {
                guiGraphics.blitSprite(RenderType::guiTextured, NO_HINTS_SPRITE, k + 230, l + 70, 50, 50);
            }

            int m = (int)(55.0F * this.scrollOffs);
            ResourceLocation resourceLocation = SCROLLER_DISABLED_SPRITE;
            guiGraphics.blitSprite(RenderType::guiTextured, resourceLocation, k + 174, l + 124 + m, 12, 15);
        }

        guiGraphics.flush();
        Lighting.setupForFlatItems();
        guiGraphics.flush();
        Lighting.setupFor3DItems();
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        this.scrolling = false;
        int j = this.leftPos + 174;
        int k = this.topPos + 124;
        if (d >= j && d < j + 12 && e >= k && e < k + 70) {
            this.scrolling = this.canScroll();
            return true;
        } else {
            return super.mouseClicked(d, e, i);
        }
    }

    private boolean canScroll() {
        return this.drawerItems() > 36;
    }

    private int drawerItems() {
        return (int)this.menu.getDrawerSlots().stream().filter(mineCraftingDrawerSlot -> mineCraftingDrawerSlot.hasItem()).count();
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        int j = Mth.ceil(this.drawerItems() / 9.0F) - 4;
        if (this.scrolling && j > 0) {
            int k = this.topPos + 124;
            int l = k + 70;
            this.scrollOffs = ((float)e - k - 7.5F) / (l - k - 15.0F);
            this.scrollOffs = Mth.clamp(this.scrollOffs, 0.0F, 1.0F);
            this.startRow = Math.max((int)(this.scrollOffs * j + 0.5), 0);
            this.scrollTo(this.startRow);
            return true;
        } else {
            return super.mouseDragged(d, e, i, f, g);
        }
    }

    @Override
    public boolean mouseScrolled(double d, double e, double f, double g) {
        if (super.mouseScrolled(d, e, f, g)) {
            return true;
        }

        if (!this.canScroll()) {
            return false;
        }

        int i = Mth.ceil(this.drawerItems() / 9.0F) - 4;
        if (i > 0) {
            float h = (float)g / i;
            this.scrollOffs = Mth.clamp(this.scrollOffs - h, 0.0F, 1.0F);
            this.startRow = Math.max((int)(this.scrollOffs * i + 0.5F), 0);
            this.scrollTo(this.startRow);
        }

        return true;
    }

    @Override
    protected boolean hasClickedOutside(double d, double e, int i, int j, int k) {
        return d < i || e < j || d >= i + this.imageWidth || e >= j + this.imageHeight;
    }

    private void scrollTo(int i) {
        for (int j = 0; j < this.menu.getDrawerSlots().size(); j++) {
            MineCraftingDrawerSlot mineCraftingDrawerSlot = this.menu.getDrawerSlots().get(j);
            int k = Mth.floor(j / 9.0F) - i;
            if (k < 0) {
                mineCraftingDrawerSlot.setActive(false);
            } else if (k < 4) {
                mineCraftingDrawerSlot.setActive(true);
                mineCraftingDrawerSlot.y = 124 + k * 18;
            } else {
                mineCraftingDrawerSlot.setActive(false);
            }
        }
    }
}

