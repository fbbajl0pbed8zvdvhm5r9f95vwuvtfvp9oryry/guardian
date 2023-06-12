package com.mojang.realmsclient.gui.screens;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsWorldOptions;
import com.mojang.realmsclient.dto.WorldDownload;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.RealmsWorldSlotButton;
import com.mojang.realmsclient.util.RealmsTextureManager;
import com.mojang.realmsclient.util.task.OpenServerTask;
import com.mojang.realmsclient.util.task.SwitchSlotTask;
import java.util.List;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsBrokenWorldScreen extends RealmsScreen {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int DEFAULT_BUTTON_WIDTH = 80;
    private final Screen lastScreen;
    private final RealmsMainScreen mainScreen;
    @Nullable
    private RealmsServer serverData;
    private final long serverId;
    private final Component[] message = new Component[]{
        Component.translatable("mco.brokenworld.message.line1"), Component.translatable("mco.brokenworld.message.line2")
    };
    private int leftX;
    private int rightX;
    private final List<Integer> slotsThatHasBeenDownloaded = Lists.newArrayList();
    private int animTick;

    public RealmsBrokenWorldScreen(Screen lastScreen, RealmsMainScreen mainScreen, long serverId, boolean isMinigame) {
        super(isMinigame ? Component.translatable("mco.brokenworld.minigame.title") : Component.translatable("mco.brokenworld.title"));
        this.lastScreen = lastScreen;
        this.mainScreen = mainScreen;
        this.serverId = serverId;
    }

    @Override
    public void init() {
        this.leftX = this.width / 2 - 150;
        this.rightX = this.width / 2 + 190;
        this.addRenderableWidget(
            Button.builder(CommonComponents.GUI_BACK, button -> this.backButtonClicked()).bounds(this.rightX - 80 + 8, row(13) - 5, 70, 20).build()
        );
        if (this.serverData == null) {
            this.fetchServerData(this.serverId);
        } else {
            this.addButtons();
        }
    }

    @Override
    public Component getNarrationMessage() {
        return ComponentUtils.formatList(Stream.concat(Stream.of(this.title), Stream.of(this.message)).collect(Collectors.toList()), CommonComponents.SPACE);
    }

    private void addButtons() {
        for (Entry<Integer, RealmsWorldOptions> entry : this.serverData.slots.entrySet()) {
            int i = entry.getKey();
            boolean bl = i != this.serverData.activeSlot || this.serverData.worldType == RealmsServer.WorldType.MINIGAME;
            Button button;
            if (bl) {
                button = Button.builder(
                        Component.translatable("mco.brokenworld.play"),
                        buttonx -> {
                            if (this.serverData.slots.get(i).empty) {
                                RealmsResetWorldScreen realmsResetWorldScreen = new RealmsResetWorldScreen(
                                    this,
                                    this.serverData,
                                    Component.translatable("mco.configure.world.switch.slot"),
                                    Component.translatable("mco.configure.world.switch.slot.subtitle"),
                                    10526880,
                                    CommonComponents.GUI_CANCEL,
                                    this::doSwitchOrReset,
                                    () -> {
                                        this.minecraft.setScreen(this);
                                        this.doSwitchOrReset();
                                    }
                                );
                                realmsResetWorldScreen.setSlot(i);
                                realmsResetWorldScreen.setResetTitle(Component.translatable("mco.create.world.reset.title"));
                                this.minecraft.setScreen(realmsResetWorldScreen);
                            } else {
                                this.minecraft
                                    .setScreen(
                                        new RealmsLongRunningMcoTaskScreen(this.lastScreen, new SwitchSlotTask(this.serverData.id, i, this::doSwitchOrReset))
                                    );
                            }
                        }
                    )
                    .bounds(this.getFramePositionX(i), row(8), 80, 20)
                    .build();
            } else {
                button = Button.builder(Component.translatable("mco.brokenworld.download"), buttonx -> {
                    Component component = Component.translatable("mco.configure.world.restore.download.question.line1");
                    Component component2 = Component.translatable("mco.configure.world.restore.download.question.line2");
                    this.minecraft.setScreen(new RealmsLongConfirmationScreen(blx -> {
                        if (blx) {
                            this.downloadWorld(i);
                        } else {
                            this.minecraft.setScreen(this);
                        }
                    }, RealmsLongConfirmationScreen.Type.INFO, component, component2, true));
                }).bounds(this.getFramePositionX(i), row(8), 80, 20).build();
            }

            if (this.slotsThatHasBeenDownloaded.contains(i)) {
                button.active = false;
                button.setMessage(Component.translatable("mco.brokenworld.downloaded"));
            }

            this.addRenderableWidget(button);
            this.addRenderableWidget(Button.builder(Component.translatable("mco.brokenworld.reset"), buttonx -> {
                RealmsResetWorldScreen realmsResetWorldScreen = new RealmsResetWorldScreen(this, this.serverData, this::doSwitchOrReset, () -> {
                    this.minecraft.setScreen(this);
                    this.doSwitchOrReset();
                });
                if (i != this.serverData.activeSlot || this.serverData.worldType == RealmsServer.WorldType.MINIGAME) {
                    realmsResetWorldScreen.setSlot(i);
                }

                this.minecraft.setScreen(realmsResetWorldScreen);
            }).bounds(this.getFramePositionX(i), row(10), 80, 20).build());
        }
    }

    @Override
    public void tick() {
        this.animTick++;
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
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 17, 16777215);

        for (int i = 0; i < this.message.length; i++) {
            guiGraphics.drawCenteredString(this.font, this.message[i], this.width / 2, row(-1) + 3 + i * 12, 10526880);
        }

        if (this.serverData != null) {
            for (Entry<Integer, RealmsWorldOptions> entry : this.serverData.slots.entrySet()) {
                if (entry.getValue().templateImage != null && entry.getValue().templateId != -1L) {
                    this.drawSlotFrame(
                        guiGraphics,
                        this.getFramePositionX(entry.getKey()),
                        row(1) + 5,
                        mouseX,
                        mouseY,
                        this.serverData.activeSlot == entry.getKey() && !this.isMinigame(),
                        entry.getValue().getSlotName(entry.getKey()),
                        entry.getKey(),
                        entry.getValue().templateId,
                        entry.getValue().templateImage,
                        entry.getValue().empty
                    );
                } else {
                    this.drawSlotFrame(
                        guiGraphics,
                        this.getFramePositionX(entry.getKey()),
                        row(1) + 5,
                        mouseX,
                        mouseY,
                        this.serverData.activeSlot == entry.getKey() && !this.isMinigame(),
                        entry.getValue().getSlotName(entry.getKey()),
                        entry.getKey(),
                        -1L,
                        null,
                        entry.getValue().empty
                    );
                }
            }
        }
    }

    private int getFramePositionX(int index) {
        return this.leftX + (index - 1) * 110;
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
        this.minecraft.setScreen(this.lastScreen);
    }

    private void fetchServerData(long serverId) {
        new Thread(() -> {
            RealmsClient realmsClient = RealmsClient.create();

            try {
                this.serverData = realmsClient.getOwnWorld(serverId);
                this.addButtons();
            } catch (RealmsServiceException realmsServiceException) {
                LOGGER.error("Couldn't get own world");
                this.minecraft.setScreen(new RealmsGenericErrorScreen(Component.nullToEmpty(realmsServiceException.getMessage()), this.lastScreen));
            }
        }).start();
    }

    public void doSwitchOrReset() {
        new Thread(
                () -> {
                    RealmsClient realmsClient = RealmsClient.create();
                    if (this.serverData.state == RealmsServer.State.CLOSED) {
                        this.minecraft
                            .execute(
                                () -> this.minecraft
                                    .setScreen(
                                        new RealmsLongRunningMcoTaskScreen(
                                            this, new OpenServerTask(this.serverData, this, this.mainScreen, true, this.minecraft)
                                        )
                                    )
                            );
                    } else {
                        try {
                            RealmsServer realmsServer = realmsClient.getOwnWorld(this.serverId);
                            this.minecraft.execute(() -> this.mainScreen.newScreen().play(realmsServer, this));
                        } catch (RealmsServiceException realmsServiceException) {
                            LOGGER.error("Couldn't get own world");
                            this.minecraft.execute(() -> this.minecraft.setScreen(this.lastScreen));
                        }
                    }
                }
            )
            .start();
    }

    private void downloadWorld(int slotIndex) {
        RealmsClient realmsClient = RealmsClient.create();

        try {
            WorldDownload worldDownload = realmsClient.requestDownloadInfo(this.serverData.id, slotIndex);
            RealmsDownloadLatestWorldScreen realmsDownloadLatestWorldScreen = new RealmsDownloadLatestWorldScreen(
                this, worldDownload, this.serverData.getWorldName(slotIndex), bl -> {
                    if (bl) {
                        this.slotsThatHasBeenDownloaded.add(slotIndex);
                        this.clearWidgets();
                        this.addButtons();
                    } else {
                        this.minecraft.setScreen(this);
                    }
                }
            );
            this.minecraft.setScreen(realmsDownloadLatestWorldScreen);
        } catch (RealmsServiceException realmsServiceException) {
            LOGGER.error("Couldn't download world data");
            this.minecraft.setScreen(new RealmsGenericErrorScreen(realmsServiceException, this));
        }
    }

    private boolean isMinigame() {
        return this.serverData != null && this.serverData.worldType == RealmsServer.WorldType.MINIGAME;
    }

    private void drawSlotFrame(
        GuiGraphics guiGraphics,
        int x,
        int y,
        int mouseX,
        int mouseY,
        boolean isActiveNonMinigame,
        String text,
        int slotIndex,
        long templateId,
        @Nullable String templateImage,
        boolean hasTemplateImage
    ) {
        ResourceLocation resourceLocation;
        if (hasTemplateImage) {
            resourceLocation = RealmsWorldSlotButton.EMPTY_SLOT_LOCATION;
        } else if (templateImage != null && templateId != -1L) {
            resourceLocation = RealmsTextureManager.worldTemplate(String.valueOf(templateId), templateImage);
        } else if (slotIndex == 1) {
            resourceLocation = RealmsWorldSlotButton.DEFAULT_WORLD_SLOT_1;
        } else if (slotIndex == 2) {
            resourceLocation = RealmsWorldSlotButton.DEFAULT_WORLD_SLOT_2;
        } else if (slotIndex == 3) {
            resourceLocation = RealmsWorldSlotButton.DEFAULT_WORLD_SLOT_3;
        } else {
            resourceLocation = RealmsTextureManager.worldTemplate(String.valueOf(this.serverData.minigameId), this.serverData.minigameImage);
        }

        if (!isActiveNonMinigame) {
            guiGraphics.setColor(0.56F, 0.56F, 0.56F, 1.0F);
        } else if (isActiveNonMinigame) {
            float f = 0.9F + 0.1F * Mth.cos(this.animTick * 0.2F);
            guiGraphics.setColor(f, f, f, 1.0F);
        }

        guiGraphics.blit(resourceLocation, x + 3, y + 3, 0.0F, 0.0F, 74, 74, 74, 74);
        if (isActiveNonMinigame) {
            guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        } else {
            guiGraphics.setColor(0.56F, 0.56F, 0.56F, 1.0F);
        }

        guiGraphics.blit(RealmsWorldSlotButton.SLOT_FRAME_LOCATION, x, y, 0.0F, 0.0F, 80, 80, 80, 80);
        guiGraphics.drawCenteredString(this.font, text, x + 40, y + 66, 16777215);
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }
}

