package com.mojang.realmsclient.gui.screens;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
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
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.realms.RealmsScreen;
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
        new TranslatableComponent("mco.brokenworld.message.line1"), new TranslatableComponent("mco.brokenworld.message.line2")
    };
    private int leftX;
    private int rightX;
    private final List<Integer> slotsThatHasBeenDownloaded = Lists.newArrayList();
    private int animTick;

    public RealmsBrokenWorldScreen(Screen lastScreen, RealmsMainScreen mainScreen, long serverId, boolean isMinigame) {
        super(isMinigame ? new TranslatableComponent("mco.brokenworld.minigame.title") : new TranslatableComponent("mco.brokenworld.title"));
        this.lastScreen = lastScreen;
        this.mainScreen = mainScreen;
        this.serverId = serverId;
    }

    @Override
    public void init() {
        this.leftX = this.width / 2 - 150;
        this.rightX = this.width / 2 + 190;
        this.addRenderableWidget(new Button(this.rightX - 80 + 8, row(13) - 5, 70, 20, CommonComponents.GUI_BACK, button -> this.backButtonClicked()));
        if (this.serverData == null) {
            this.fetchServerData(this.serverId);
        } else {
            this.addButtons();
        }

        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
    }

    @Override
    public Component getNarrationMessage() {
        return ComponentUtils.formatList(Stream.concat(Stream.of(this.title), Stream.of(this.message)).collect(Collectors.toList()), new TextComponent(" "));
    }

    private void addButtons() {
        for (Entry<Integer, RealmsWorldOptions> entry : this.serverData.slots.entrySet()) {
            int i = entry.getKey();
            boolean bl = i != this.serverData.activeSlot || this.serverData.worldType == RealmsServer.WorldType.MINIGAME;
            Button button;
            if (bl) {
                button = new Button(
                    this.getFramePositionX(i),
                    row(8),
                    80,
                    20,
                    new TranslatableComponent("mco.brokenworld.play"),
                    buttonx -> {
                        if (this.serverData.slots.get(i).empty) {
                            RealmsResetWorldScreen realmsResetWorldScreen = new RealmsResetWorldScreen(
                                this,
                                this.serverData,
                                new TranslatableComponent("mco.configure.world.switch.slot"),
                                new TranslatableComponent("mco.configure.world.switch.slot.subtitle"),
                                10526880,
                                CommonComponents.GUI_CANCEL,
                                this::doSwitchOrReset,
                                () -> {
                                    this.minecraft.setScreen(this);
                                    this.doSwitchOrReset();
                                }
                            );
                            realmsResetWorldScreen.setSlot(i);
                            realmsResetWorldScreen.setResetTitle(new TranslatableComponent("mco.create.world.reset.title"));
                            this.minecraft.setScreen(realmsResetWorldScreen);
                        } else {
                            this.minecraft
                                .setScreen(
                                    new RealmsLongRunningMcoTaskScreen(this.lastScreen, new SwitchSlotTask(this.serverData.id, i, this::doSwitchOrReset))
                                );
                        }
                    }
                );
            } else {
                button = new Button(this.getFramePositionX(i), row(8), 80, 20, new TranslatableComponent("mco.brokenworld.download"), buttonx -> {
                    Component component = new TranslatableComponent("mco.configure.world.restore.download.question.line1");
                    Component component2 = new TranslatableComponent("mco.configure.world.restore.download.question.line2");
                    this.minecraft.setScreen(new RealmsLongConfirmationScreen(blx -> {
                        if (blx) {
                            this.downloadWorld(i);
                        } else {
                            this.minecraft.setScreen(this);
                        }
                    }, RealmsLongConfirmationScreen.Type.Info, component, component2, true));
                });
            }

            if (this.slotsThatHasBeenDownloaded.contains(i)) {
                button.active = false;
                button.setMessage(new TranslatableComponent("mco.brokenworld.downloaded"));
            }

            this.addRenderableWidget(button);
            this.addRenderableWidget(new Button(this.getFramePositionX(i), row(10), 80, 20, new TranslatableComponent("mco.brokenworld.reset"), buttonx -> {
                RealmsResetWorldScreen realmsResetWorldScreen = new RealmsResetWorldScreen(this, this.serverData, this::doSwitchOrReset, () -> {
                    this.minecraft.setScreen(this);
                    this.doSwitchOrReset();
                });
                if (i != this.serverData.activeSlot || this.serverData.worldType == RealmsServer.WorldType.MINIGAME) {
                    realmsResetWorldScreen.setSlot(i);
                }

                this.minecraft.setScreen(realmsResetWorldScreen);
            }));
        }
    }

    @Override
    public void tick() {
        this.animTick++;
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        super.render(poseStack, mouseX, mouseY, partialTick);
        drawCenteredString(poseStack, this.font, this.title, this.width / 2, 17, 16777215);

        for (int i = 0; i < this.message.length; i++) {
            drawCenteredString(poseStack, this.font, this.message[i], this.width / 2, row(-1) + 3 + i * 12, 10526880);
        }

        if (this.serverData != null) {
            for (Entry<Integer, RealmsWorldOptions> entry : this.serverData.slots.entrySet()) {
                if (entry.getValue().templateImage != null && entry.getValue().templateId != -1L) {
                    this.drawSlotFrame(
                        poseStack,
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
                        poseStack,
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

    private int getFramePositionX(int i) {
        return this.leftX + (i - 1) * 110;
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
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
        PoseStack poseStack,
        int x,
        int y,
        int mouseX,
        int mouseY,
        boolean isActiveNonMinigame,
        String text,
        int slotIndex,
        long slotName,
        @Nullable String templateId,
        boolean hastemplateImage
    ) {
        if (hastemplateImage) {
            RenderSystem.setShaderTexture(0, RealmsWorldSlotButton.EMPTY_SLOT_LOCATION);
        } else if (templateId != null && slotName != -1L) {
            RealmsTextureManager.bindWorldTemplate(String.valueOf(slotName), templateId);
        } else if (slotIndex == 1) {
            RenderSystem.setShaderTexture(0, RealmsWorldSlotButton.DEFAULT_WORLD_SLOT_1);
        } else if (slotIndex == 2) {
            RenderSystem.setShaderTexture(0, RealmsWorldSlotButton.DEFAULT_WORLD_SLOT_2);
        } else if (slotIndex == 3) {
            RenderSystem.setShaderTexture(0, RealmsWorldSlotButton.DEFAULT_WORLD_SLOT_3);
        } else {
            RealmsTextureManager.bindWorldTemplate(String.valueOf(this.serverData.minigameId), this.serverData.minigameImage);
        }

        if (!isActiveNonMinigame) {
            RenderSystem.setShaderColor(0.56F, 0.56F, 0.56F, 1.0F);
        } else if (isActiveNonMinigame) {
            float f = 0.9F + 0.1F * Mth.cos(this.animTick * 0.2F);
            RenderSystem.setShaderColor(f, f, f, 1.0F);
        }

        GuiComponent.blit(poseStack, x + 3, y + 3, 0.0F, 0.0F, 74, 74, 74, 74);
        RenderSystem.setShaderTexture(0, RealmsWorldSlotButton.SLOT_FRAME_LOCATION);
        if (isActiveNonMinigame) {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        } else {
            RenderSystem.setShaderColor(0.56F, 0.56F, 0.56F, 1.0F);
        }

        GuiComponent.blit(poseStack, x, y, 0.0F, 0.0F, 80, 80, 80, 80);
        drawCenteredString(poseStack, this.font, text, x + 40, y + 66, 16777215);
    }
}

