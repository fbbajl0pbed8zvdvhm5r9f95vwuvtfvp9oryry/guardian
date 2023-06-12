package com.mojang.realmsclient.gui.screens;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.WorldTemplate;
import com.mojang.realmsclient.dto.WorldTemplatePaginatedList;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.util.WorldGenerationInfo;
import com.mojang.realmsclient.util.task.LongRunningTask;
import com.mojang.realmsclient.util.task.ResettingGeneratedWorldTask;
import com.mojang.realmsclient.util.task.ResettingTemplateWorldTask;
import com.mojang.realmsclient.util.task.SwitchSlotTask;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsLabel;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsResetWorldScreen extends RealmsScreen {
    static final Logger LOGGER = LogUtils.getLogger();
    private final Screen lastScreen;
    private final RealmsServer serverData;
    private Component subtitle = Component.translatable("mco.reset.world.warning");
    private Component buttonTitle = CommonComponents.GUI_CANCEL;
    private int subtitleColor = 16711680;
    private static final ResourceLocation SLOT_FRAME_LOCATION = new ResourceLocation("realms", "textures/gui/realms/slot_frame.png");
    private static final ResourceLocation UPLOAD_LOCATION = new ResourceLocation("realms", "textures/gui/realms/upload.png");
    private static final ResourceLocation ADVENTURE_MAP_LOCATION = new ResourceLocation("realms", "textures/gui/realms/adventure.png");
    private static final ResourceLocation SURVIVAL_SPAWN_LOCATION = new ResourceLocation("realms", "textures/gui/realms/survival_spawn.png");
    private static final ResourceLocation NEW_WORLD_LOCATION = new ResourceLocation("realms", "textures/gui/realms/new_world.png");
    private static final ResourceLocation EXPERIENCE_LOCATION = new ResourceLocation("realms", "textures/gui/realms/experience.png");
    private static final ResourceLocation INSPIRATION_LOCATION = new ResourceLocation("realms", "textures/gui/realms/inspiration.png");
    WorldTemplatePaginatedList templates;
    WorldTemplatePaginatedList adventuremaps;
    WorldTemplatePaginatedList experiences;
    WorldTemplatePaginatedList inspirations;
    public int slot = -1;
    private Component resetTitle = Component.translatable("mco.reset.world.resetting.screen.title");
    private final Runnable resetWorldRunnable;
    private final Runnable callback;

    public RealmsResetWorldScreen(Screen lastScreen, RealmsServer serverData, Component title, Runnable resetWorldRunnable, Runnable callback) {
        super(title);
        this.lastScreen = lastScreen;
        this.serverData = serverData;
        this.resetWorldRunnable = resetWorldRunnable;
        this.callback = callback;
    }

    public RealmsResetWorldScreen(Screen lastScreen, RealmsServer serverData, Runnable resetWorldRunnable, Runnable callback) {
        this(lastScreen, serverData, Component.translatable("mco.reset.world.title"), resetWorldRunnable, callback);
    }

    public RealmsResetWorldScreen(
        Screen lastScreen,
        RealmsServer serverData,
        Component title,
        Component subtitle,
        int subtitleColor,
        Component buttonTitle,
        Runnable resetWorldRunnable,
        Runnable callback
    ) {
        this(lastScreen, serverData, title, resetWorldRunnable, callback);
        this.subtitle = subtitle;
        this.subtitleColor = subtitleColor;
        this.buttonTitle = buttonTitle;
    }

    public void setSlot(int slot) {
        this.slot = slot;
    }

    public void setResetTitle(Component resetTitle) {
        this.resetTitle = resetTitle;
    }

    @Override
    public void init() {
        this.addRenderableWidget(
            Button.builder(this.buttonTitle, button -> this.minecraft.setScreen(this.lastScreen)).bounds(this.width / 2 - 40, row(14) - 10, 80, 20).build()
        );
        (new Thread("Realms-reset-world-fetcher") {
            @Override
            public void run() {
                RealmsClient realmsClient = RealmsClient.create();

                try {
                    WorldTemplatePaginatedList worldTemplatePaginatedList = realmsClient.fetchWorldTemplates(1, 10, RealmsServer.WorldType.NORMAL);
                    WorldTemplatePaginatedList worldTemplatePaginatedList2 = realmsClient.fetchWorldTemplates(1, 10, RealmsServer.WorldType.ADVENTUREMAP);
                    WorldTemplatePaginatedList worldTemplatePaginatedList3 = realmsClient.fetchWorldTemplates(1, 10, RealmsServer.WorldType.EXPERIENCE);
                    WorldTemplatePaginatedList worldTemplatePaginatedList4 = realmsClient.fetchWorldTemplates(1, 10, RealmsServer.WorldType.INSPIRATION);
                    RealmsResetWorldScreen.this.minecraft.execute(() -> {
                        RealmsResetWorldScreen.this.templates = worldTemplatePaginatedList;
                        RealmsResetWorldScreen.this.adventuremaps = worldTemplatePaginatedList2;
                        RealmsResetWorldScreen.this.experiences = worldTemplatePaginatedList3;
                        RealmsResetWorldScreen.this.inspirations = worldTemplatePaginatedList4;
                    });
                } catch (RealmsServiceException realmsServiceException) {
                    RealmsResetWorldScreen.LOGGER.error("Couldn't fetch templates in reset world", realmsServiceException);
                }
            }
        }).start();
        this.addLabel(new RealmsLabel(this.subtitle, this.width / 2, 22, this.subtitleColor));
        this.addRenderableWidget(
            new RealmsResetWorldScreen.FrameButton(
                this.frame(1),
                row(0) + 10,
                Component.translatable("mco.reset.world.generate"),
                NEW_WORLD_LOCATION,
                button -> this.minecraft.setScreen(new RealmsResetNormalWorldScreen(this::generationSelectionCallback, this.title))
            )
        );
        this.addRenderableWidget(
            new RealmsResetWorldScreen.FrameButton(
                this.frame(2),
                row(0) + 10,
                Component.translatable("mco.reset.world.upload"),
                UPLOAD_LOCATION,
                button -> this.minecraft
                    .setScreen(
                        new RealmsSelectFileToUploadScreen(this.serverData.id, this.slot != -1 ? this.slot : this.serverData.activeSlot, this, this.callback)
                    )
            )
        );
        this.addRenderableWidget(
            new RealmsResetWorldScreen.FrameButton(
                this.frame(3),
                row(0) + 10,
                Component.translatable("mco.reset.world.template"),
                SURVIVAL_SPAWN_LOCATION,
                button -> this.minecraft
                    .setScreen(
                        new RealmsSelectWorldTemplateScreen(
                            Component.translatable("mco.reset.world.template"), this::templateSelectionCallback, RealmsServer.WorldType.NORMAL, this.templates
                        )
                    )
            )
        );
        this.addRenderableWidget(
            new RealmsResetWorldScreen.FrameButton(
                this.frame(1),
                row(6) + 20,
                Component.translatable("mco.reset.world.adventure"),
                ADVENTURE_MAP_LOCATION,
                button -> this.minecraft
                    .setScreen(
                        new RealmsSelectWorldTemplateScreen(
                            Component.translatable("mco.reset.world.adventure"),
                            this::templateSelectionCallback,
                            RealmsServer.WorldType.ADVENTUREMAP,
                            this.adventuremaps
                        )
                    )
            )
        );
        this.addRenderableWidget(
            new RealmsResetWorldScreen.FrameButton(
                this.frame(2),
                row(6) + 20,
                Component.translatable("mco.reset.world.experience"),
                EXPERIENCE_LOCATION,
                button -> this.minecraft
                    .setScreen(
                        new RealmsSelectWorldTemplateScreen(
                            Component.translatable("mco.reset.world.experience"),
                            this::templateSelectionCallback,
                            RealmsServer.WorldType.EXPERIENCE,
                            this.experiences
                        )
                    )
            )
        );
        this.addRenderableWidget(
            new RealmsResetWorldScreen.FrameButton(
                this.frame(3),
                row(6) + 20,
                Component.translatable("mco.reset.world.inspiration"),
                INSPIRATION_LOCATION,
                button -> this.minecraft
                    .setScreen(
                        new RealmsSelectWorldTemplateScreen(
                            Component.translatable("mco.reset.world.inspiration"),
                            this::templateSelectionCallback,
                            RealmsServer.WorldType.INSPIRATION,
                            this.inspirations
                        )
                    )
            )
        );
    }

    @Override
    public Component getNarrationMessage() {
        return CommonComponents.joinForNarration(this.getTitle(), this.createLabelNarration());
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            this.minecraft.setScreen(this.lastScreen);
            return true;
        } else {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
    }

    private int frame(int index) {
        return this.width / 2 - 130 + (index - 1) * 100;
    }

    /**
     * Renders the graphical user interface (GUI) element.
     * 
     * @param guiGraphics the GuiGraphics object used for rendering.
     * @param mouseX the x-coordinate of the mouse cursor.
     * @param mouseY the y-coordinate of the mouse cursor.
     * @param partialTick the partial tick time.
     */
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 7, 16777215);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    void drawFrame(GuiGraphics guiGraphics, int x, int y, Component text, ResourceLocation atlasLocation, boolean hoveredOrFocuced, boolean mouseOver) {
        if (hoveredOrFocuced) {
            guiGraphics.setColor(0.56F, 0.56F, 0.56F, 1.0F);
        }

        guiGraphics.blit(atlasLocation, x + 2, y + 14, 0.0F, 0.0F, 56, 56, 56, 56);
        guiGraphics.blit(SLOT_FRAME_LOCATION, x, y + 12, 0.0F, 0.0F, 60, 60, 60, 60);
        int i = hoveredOrFocuced ? 10526880 : 16777215;
        guiGraphics.drawCenteredString(this.font, text, x + 30, y, i);
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void startTask(LongRunningTask task) {
        this.minecraft.setScreen(new RealmsLongRunningMcoTaskScreen(this.lastScreen, task));
    }

    public void switchSlot(Runnable callback) {
        this.startTask(new SwitchSlotTask(this.serverData.id, this.slot, () -> this.minecraft.execute(callback)));
    }

    private void templateSelectionCallback(@Nullable WorldTemplate template) {
        this.minecraft.setScreen(this);
        if (template != null) {
            this.resetWorld(() -> this.startTask(new ResettingTemplateWorldTask(template, this.serverData.id, this.resetTitle, this.resetWorldRunnable)));
        }
    }

    private void generationSelectionCallback(@Nullable WorldGenerationInfo generationInfo) {
        this.minecraft.setScreen(this);
        if (generationInfo != null) {
            this.resetWorld(() -> this.startTask(new ResettingGeneratedWorldTask(generationInfo, this.serverData.id, this.resetTitle, this.resetWorldRunnable)));
        }
    }

    private void resetWorld(Runnable resetter) {
        if (this.slot == -1) {
            resetter.run();
        } else {
            this.switchSlot(resetter);
        }
    }

    @Environment(EnvType.CLIENT)
    class FrameButton extends Button {
        private final ResourceLocation image;

        public FrameButton(int x, int y, Component message, ResourceLocation image, Button.OnPress onPress) {
            super(x, y, 60, 72, message, onPress, DEFAULT_NARRATION);
            this.image = image;
        }

        @Override
        public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            RealmsResetWorldScreen.this.drawFrame(
                guiGraphics, this.getX(), this.getY(), this.getMessage(), this.image, this.isHoveredOrFocused(), this.isMouseOver(mouseX, mouseY)
            );
        }
    }
}

