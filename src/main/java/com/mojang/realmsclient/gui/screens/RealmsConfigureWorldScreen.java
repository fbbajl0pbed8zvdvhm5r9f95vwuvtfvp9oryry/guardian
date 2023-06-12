package com.mojang.realmsclient.gui.screens;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsWorldOptions;
import com.mojang.realmsclient.dto.WorldTemplate;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.RealmsWorldSlotButton;
import com.mojang.realmsclient.util.task.CloseServerTask;
import com.mojang.realmsclient.util.task.OpenServerTask;
import com.mojang.realmsclient.util.task.SwitchMinigameTask;
import com.mojang.realmsclient.util.task.SwitchSlotTask;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsConfigureWorldScreen extends RealmsScreen {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation ON_ICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/on_icon.png");
    private static final ResourceLocation OFF_ICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/off_icon.png");
    private static final ResourceLocation EXPIRED_ICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/expired_icon.png");
    private static final ResourceLocation EXPIRES_SOON_ICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/expires_soon_icon.png");
    private static final Component WORLD_LIST_TITLE = Component.translatable("mco.configure.worlds.title");
    private static final Component TITLE = Component.translatable("mco.configure.world.title");
    private static final Component SERVER_EXPIRED_TOOLTIP = Component.translatable("mco.selectServer.expired");
    private static final Component SERVER_EXPIRING_SOON_TOOLTIP = Component.translatable("mco.selectServer.expires.soon");
    private static final Component SERVER_EXPIRING_IN_DAY_TOOLTIP = Component.translatable("mco.selectServer.expires.day");
    private static final Component SERVER_OPEN_TOOLTIP = Component.translatable("mco.selectServer.open");
    private static final Component SERVER_CLOSED_TOOLTIP = Component.translatable("mco.selectServer.closed");
    private static final int DEFAULT_BUTTON_WIDTH = 80;
    private static final int DEFAULT_BUTTON_OFFSET = 5;
    @Nullable
    private Component toolTip;
    private final RealmsMainScreen lastScreen;
    @Nullable
    private RealmsServer serverData;
    private final long serverId;
    private int leftX;
    private int rightX;
    private Button playersButton;
    private Button settingsButton;
    private Button subscriptionButton;
    private Button optionsButton;
    private Button backupButton;
    private Button resetWorldButton;
    private Button switchMinigameButton;
    private boolean stateChanged;
    private int animTick;
    private int clicks;
    private final List<RealmsWorldSlotButton> slotButtonList = Lists.newArrayList();

    public RealmsConfigureWorldScreen(RealmsMainScreen lastScreen, long serverId) {
        super(TITLE);
        this.lastScreen = lastScreen;
        this.serverId = serverId;
    }

    @Override
    public void init() {
        if (this.serverData == null) {
            this.fetchServerData(this.serverId);
        }

        this.leftX = this.width / 2 - 187;
        this.rightX = this.width / 2 + 190;
        this.playersButton = this.addRenderableWidget(
            Button.builder(
                    Component.translatable("mco.configure.world.buttons.players"),
                    button -> this.minecraft.setScreen(new RealmsPlayerScreen(this, this.serverData))
                )
                .bounds(this.centerButton(0, 3), row(0), 100, 20)
                .build()
        );
        this.settingsButton = this.addRenderableWidget(
            Button.builder(
                    Component.translatable("mco.configure.world.buttons.settings"),
                    button -> this.minecraft.setScreen(new RealmsSettingsScreen(this, this.serverData.clone()))
                )
                .bounds(this.centerButton(1, 3), row(0), 100, 20)
                .build()
        );
        this.subscriptionButton = this.addRenderableWidget(
            Button.builder(
                    Component.translatable("mco.configure.world.buttons.subscription"),
                    button -> this.minecraft.setScreen(new RealmsSubscriptionInfoScreen(this, this.serverData.clone(), this.lastScreen))
                )
                .bounds(this.centerButton(2, 3), row(0), 100, 20)
                .build()
        );
        this.slotButtonList.clear();

        for (int i = 1; i < 5; i++) {
            this.slotButtonList.add(this.addSlotButton(i));
        }

        this.switchMinigameButton = this.addRenderableWidget(
            Button.builder(
                    Component.translatable("mco.configure.world.buttons.switchminigame"),
                    button -> this.minecraft
                        .setScreen(
                            new RealmsSelectWorldTemplateScreen(
                                Component.translatable("mco.template.title.minigame"), this::templateSelectionCallback, RealmsServer.WorldType.MINIGAME
                            )
                        )
                )
                .bounds(this.leftButton(0), row(13) - 5, 100, 20)
                .build()
        );
        this.optionsButton = this.addRenderableWidget(
            Button.builder(
                    Component.translatable("mco.configure.world.buttons.options"),
                    button -> this.minecraft
                        .setScreen(
                            new RealmsSlotOptionsScreen(
                                this, this.serverData.slots.get(this.serverData.activeSlot).clone(), this.serverData.worldType, this.serverData.activeSlot
                            )
                        )
                )
                .bounds(this.leftButton(0), row(13) - 5, 90, 20)
                .build()
        );
        this.backupButton = this.addRenderableWidget(
            Button.builder(
                    Component.translatable("mco.configure.world.backup"),
                    button -> this.minecraft.setScreen(new RealmsBackupScreen(this, this.serverData.clone(), this.serverData.activeSlot))
                )
                .bounds(this.leftButton(1), row(13) - 5, 90, 20)
                .build()
        );
        this.resetWorldButton = this.addRenderableWidget(
            Button.builder(
                    Component.translatable("mco.configure.world.buttons.resetworld"),
                    button -> this.minecraft
                        .setScreen(
                            new RealmsResetWorldScreen(
                                this,
                                this.serverData.clone(),
                                () -> this.minecraft.execute(() -> this.minecraft.setScreen(this.getNewScreen())),
                                () -> this.minecraft.setScreen(this.getNewScreen())
                            )
                        )
                )
                .bounds(this.leftButton(2), row(13) - 5, 90, 20)
                .build()
        );
        this.addRenderableWidget(
            Button.builder(CommonComponents.GUI_BACK, button -> this.backButtonClicked()).bounds(this.rightX - 80 + 8, row(13) - 5, 70, 20).build()
        );
        this.backupButton.active = true;
        if (this.serverData == null) {
            this.hideMinigameButtons();
            this.hideRegularButtons();
            this.playersButton.active = false;
            this.settingsButton.active = false;
            this.subscriptionButton.active = false;
        } else {
            this.disableButtons();
            if (this.isMinigame()) {
                this.hideRegularButtons();
            } else {
                this.hideMinigameButtons();
            }
        }
    }

    private RealmsWorldSlotButton addSlotButton(int index) {
        int i = this.frame(index);
        int j = row(5) + 5;
        RealmsWorldSlotButton realmsWorldSlotButton = new RealmsWorldSlotButton(
            i, j, 80, 80, () -> this.serverData, toolTip -> this.toolTip = toolTip, index, button -> {
                RealmsWorldSlotButton.State state = ((RealmsWorldSlotButton)button).getState();
                if (state != null) {
                    switch (state.action) {
                        case NOTHING:
                            break;
                        case JOIN:
                            this.joinRealm(this.serverData);
                            break;
                        case SWITCH_SLOT:
                            if (state.minigame) {
                                this.switchToMinigame();
                            } else if (state.empty) {
                                this.switchToEmptySlot(index, this.serverData);
                            } else {
                                this.switchToFullSlot(index, this.serverData);
                            }
                            break;
                        default:
                            throw new IllegalStateException("Unknown action " + state.action);
                    }
                }
            }
        );
        return this.addRenderableWidget(realmsWorldSlotButton);
    }

    private int leftButton(int index) {
        return this.leftX + index * 95;
    }

    private int centerButton(int row, int column) {
        return this.width / 2 - (column * 105 - 5) / 2 + row * 105;
    }

    @Override
    public void tick() {
        super.tick();
        this.animTick++;
        this.clicks--;
        if (this.clicks < 0) {
            this.clicks = 0;
        }

        this.slotButtonList.forEach(RealmsWorldSlotButton::tick);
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
        this.toolTip = null;
        this.renderBackground(guiGraphics);
        guiGraphics.drawCenteredString(this.font, WORLD_LIST_TITLE, this.width / 2, row(4), 16777215);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        if (this.serverData == null) {
            guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 17, 16777215);
        } else {
            String string = this.serverData.getName();
            int i = this.font.width(string);
            int j = this.serverData.state == RealmsServer.State.CLOSED ? 10526880 : 8388479;
            int k = this.font.width(this.title);
            guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 12, 16777215);
            guiGraphics.drawCenteredString(this.font, string, this.width / 2, 24, j);
            int l = Math.min(this.centerButton(2, 3) + 80 - 11, this.width / 2 + i / 2 + k / 2 + 10);
            this.drawServerStatus(guiGraphics, l, 7, mouseX, mouseY);
            if (this.isMinigame()) {
                guiGraphics.drawString(
                    this.font,
                    Component.translatable("mco.configure.world.minigame", this.serverData.getMinigameName()),
                    this.leftX + 80 + 20 + 10,
                    row(13),
                    16777215,
                    false
                );
            }

            if (this.toolTip != null) {
                this.renderMousehoverTooltip(guiGraphics, this.toolTip, mouseX, mouseY);
            }
        }
    }

    private int frame(int i) {
        return this.leftX + (i - 1) * 98;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            this.backButtonClicked();
            return true;
        } else {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
    }

    private void backButtonClicked() {
        if (this.stateChanged) {
            this.lastScreen.resetScreen();
        }

        this.minecraft.setScreen(this.lastScreen);
    }

    private void fetchServerData(long serverId) {
        new Thread(
                () -> {
                    RealmsClient realmsClient = RealmsClient.create();

                    try {
                        RealmsServer realmsServer = realmsClient.getOwnWorld(serverId);
                        this.minecraft.execute(() -> {
                            this.serverData = realmsServer;
                            this.disableButtons();
                            if (this.isMinigame()) {
                                this.show(this.switchMinigameButton);
                            } else {
                                this.show(this.optionsButton);
                                this.show(this.backupButton);
                                this.show(this.resetWorldButton);
                            }
                        });
                    } catch (RealmsServiceException realmsServiceException) {
                        LOGGER.error("Couldn't get own world");
                        this.minecraft
                            .execute(
                                () -> this.minecraft
                                    .setScreen(new RealmsGenericErrorScreen(Component.nullToEmpty(realmsServiceException.getMessage()), this.lastScreen))
                            );
                    }
                }
            )
            .start();
    }

    private void disableButtons() {
        this.playersButton.active = !this.serverData.expired;
        this.settingsButton.active = !this.serverData.expired;
        this.subscriptionButton.active = true;
        this.switchMinigameButton.active = !this.serverData.expired;
        this.optionsButton.active = !this.serverData.expired;
        this.resetWorldButton.active = !this.serverData.expired;
    }

    private void joinRealm(RealmsServer server) {
        if (this.serverData.state == RealmsServer.State.OPEN) {
            this.lastScreen.play(server, new RealmsConfigureWorldScreen(this.lastScreen.newScreen(), this.serverId));
        } else {
            this.openTheWorld(true, new RealmsConfigureWorldScreen(this.lastScreen.newScreen(), this.serverId));
        }
    }

    private void switchToMinigame() {
        RealmsSelectWorldTemplateScreen realmsSelectWorldTemplateScreen = new RealmsSelectWorldTemplateScreen(
            Component.translatable("mco.template.title.minigame"), this::templateSelectionCallback, RealmsServer.WorldType.MINIGAME
        );
        realmsSelectWorldTemplateScreen.setWarning(
            Component.translatable("mco.minigame.world.info.line1"), Component.translatable("mco.minigame.world.info.line2")
        );
        this.minecraft.setScreen(realmsSelectWorldTemplateScreen);
    }

    private void switchToFullSlot(int slot, RealmsServer server) {
        Component component = Component.translatable("mco.configure.world.slot.switch.question.line1");
        Component component2 = Component.translatable("mco.configure.world.slot.switch.question.line2");
        this.minecraft
            .setScreen(
                new RealmsLongConfirmationScreen(
                    bl -> {
                        if (bl) {
                            this.minecraft
                                .setScreen(
                                    new RealmsLongRunningMcoTaskScreen(
                                        this.lastScreen,
                                        new SwitchSlotTask(server.id, slot, () -> this.minecraft.execute(() -> this.minecraft.setScreen(this.getNewScreen())))
                                    )
                                );
                        } else {
                            this.minecraft.setScreen(this);
                        }
                    },
                    RealmsLongConfirmationScreen.Type.INFO,
                    component,
                    component2,
                    true
                )
            );
    }

    private void switchToEmptySlot(int slot, RealmsServer server) {
        Component component = Component.translatable("mco.configure.world.slot.switch.question.line1");
        Component component2 = Component.translatable("mco.configure.world.slot.switch.question.line2");
        this.minecraft
            .setScreen(
                new RealmsLongConfirmationScreen(
                    bl -> {
                        if (bl) {
                            RealmsResetWorldScreen realmsResetWorldScreen = new RealmsResetWorldScreen(
                                this,
                                server,
                                Component.translatable("mco.configure.world.switch.slot"),
                                Component.translatable("mco.configure.world.switch.slot.subtitle"),
                                10526880,
                                CommonComponents.GUI_CANCEL,
                                () -> this.minecraft.execute(() -> this.minecraft.setScreen(this.getNewScreen())),
                                () -> this.minecraft.setScreen(this.getNewScreen())
                            );
                            realmsResetWorldScreen.setSlot(slot);
                            realmsResetWorldScreen.setResetTitle(Component.translatable("mco.create.world.reset.title"));
                            this.minecraft.setScreen(realmsResetWorldScreen);
                        } else {
                            this.minecraft.setScreen(this);
                        }
                    },
                    RealmsLongConfirmationScreen.Type.INFO,
                    component,
                    component2,
                    true
                )
            );
    }

    protected void renderMousehoverTooltip(GuiGraphics guiGraphics, @Nullable Component tooltip, int mouseX, int mouseY) {
        int i = mouseX + 12;
        int j = mouseY - 12;
        int k = this.font.width(tooltip);
        if (i + k + 3 > this.rightX) {
            i = i - k - 20;
        }

        guiGraphics.fillGradient(i - 3, j - 3, i + k + 3, j + 8 + 3, -1073741824, -1073741824);
        guiGraphics.drawString(this.font, tooltip, i, j, 16777215);
    }

    private void drawServerStatus(GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY) {
        if (this.serverData.expired) {
            this.drawExpired(guiGraphics, x, y, mouseX, mouseY);
        } else if (this.serverData.state == RealmsServer.State.CLOSED) {
            this.drawClose(guiGraphics, x, y, mouseX, mouseY);
        } else if (this.serverData.state == RealmsServer.State.OPEN) {
            if (this.serverData.daysLeft < 7) {
                this.drawExpiring(guiGraphics, x, y, mouseX, mouseY, this.serverData.daysLeft);
            } else {
                this.drawOpen(guiGraphics, x, y, mouseX, mouseY);
            }
        }
    }

    private void drawExpired(GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY) {
        guiGraphics.blit(EXPIRED_ICON_LOCATION, x, y, 0.0F, 0.0F, 10, 28, 10, 28);
        if (mouseX >= x && mouseX <= x + 9 && mouseY >= y && mouseY <= y + 27) {
            this.toolTip = SERVER_EXPIRED_TOOLTIP;
        }
    }

    private void drawExpiring(GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY, int daysLeft) {
        if (this.animTick % 20 < 10) {
            guiGraphics.blit(EXPIRES_SOON_ICON_LOCATION, x, y, 0.0F, 0.0F, 10, 28, 20, 28);
        } else {
            guiGraphics.blit(EXPIRES_SOON_ICON_LOCATION, x, y, 10.0F, 0.0F, 10, 28, 20, 28);
        }

        if (mouseX >= x && mouseX <= x + 9 && mouseY >= y && mouseY <= y + 27) {
            if (daysLeft <= 0) {
                this.toolTip = SERVER_EXPIRING_SOON_TOOLTIP;
            } else if (daysLeft == 1) {
                this.toolTip = SERVER_EXPIRING_IN_DAY_TOOLTIP;
            } else {
                this.toolTip = Component.translatable("mco.selectServer.expires.days", daysLeft);
            }
        }
    }

    private void drawOpen(GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY) {
        guiGraphics.blit(ON_ICON_LOCATION, x, y, 0.0F, 0.0F, 10, 28, 10, 28);
        if (mouseX >= x && mouseX <= x + 9 && mouseY >= y && mouseY <= y + 27) {
            this.toolTip = SERVER_OPEN_TOOLTIP;
        }
    }

    private void drawClose(GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY) {
        guiGraphics.blit(OFF_ICON_LOCATION, x, y, 0.0F, 0.0F, 10, 28, 10, 28);
        if (mouseX >= x && mouseX <= x + 9 && mouseY >= y && mouseY <= y + 27) {
            this.toolTip = SERVER_CLOSED_TOOLTIP;
        }
    }

    private boolean isMinigame() {
        return this.serverData != null && this.serverData.worldType == RealmsServer.WorldType.MINIGAME;
    }

    private void hideRegularButtons() {
        this.hide(this.optionsButton);
        this.hide(this.backupButton);
        this.hide(this.resetWorldButton);
    }

    private void hide(Button button) {
        button.visible = false;
        this.removeWidget(button);
    }

    private void show(Button button) {
        button.visible = true;
        this.addRenderableWidget(button);
    }

    private void hideMinigameButtons() {
        this.hide(this.switchMinigameButton);
    }

    public void saveSlotSettings(RealmsWorldOptions worldOptions) {
        RealmsWorldOptions realmsWorldOptions = this.serverData.slots.get(this.serverData.activeSlot);
        worldOptions.templateId = realmsWorldOptions.templateId;
        worldOptions.templateImage = realmsWorldOptions.templateImage;
        RealmsClient realmsClient = RealmsClient.create();

        try {
            realmsClient.updateSlot(this.serverData.id, this.serverData.activeSlot, worldOptions);
            this.serverData.slots.put(this.serverData.activeSlot, worldOptions);
        } catch (RealmsServiceException realmsServiceException) {
            LOGGER.error("Couldn't save slot settings");
            this.minecraft.setScreen(new RealmsGenericErrorScreen(realmsServiceException, this));
            return;
        }

        this.minecraft.setScreen(this);
    }

    public void saveSettings(String key, String value) {
        String string = value.trim().isEmpty() ? null : value;
        RealmsClient realmsClient = RealmsClient.create();

        try {
            realmsClient.update(this.serverData.id, key, string);
            this.serverData.setName(key);
            this.serverData.setDescription(string);
        } catch (RealmsServiceException realmsServiceException) {
            LOGGER.error("Couldn't save settings");
            this.minecraft.setScreen(new RealmsGenericErrorScreen(realmsServiceException, this));
            return;
        }

        this.minecraft.setScreen(this);
    }

    public void openTheWorld(boolean join, Screen lastScreen) {
        this.minecraft
            .setScreen(new RealmsLongRunningMcoTaskScreen(lastScreen, new OpenServerTask(this.serverData, this, this.lastScreen, join, this.minecraft)));
    }

    public void closeTheWorld(Screen lastScreen) {
        this.minecraft.setScreen(new RealmsLongRunningMcoTaskScreen(lastScreen, new CloseServerTask(this.serverData, this)));
    }

    public void stateChanged() {
        this.stateChanged = true;
    }

    private void templateSelectionCallback(@Nullable WorldTemplate worldTemplate) {
        if (worldTemplate != null && WorldTemplate.WorldTemplateType.MINIGAME == worldTemplate.type) {
            this.minecraft
                .setScreen(new RealmsLongRunningMcoTaskScreen(this.lastScreen, new SwitchMinigameTask(this.serverData.id, worldTemplate, this.getNewScreen())));
        } else {
            this.minecraft.setScreen(this);
        }
    }

    public RealmsConfigureWorldScreen getNewScreen() {
        return new RealmsConfigureWorldScreen(this.lastScreen, this.serverId);
    }
}

