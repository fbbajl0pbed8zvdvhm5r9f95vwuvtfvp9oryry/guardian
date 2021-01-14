package com.mojang.realmsclient.gui.screens;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.Backup;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.util.RealmsUtil;
import com.mojang.realmsclient.util.task.DownloadTask;
import com.mojang.realmsclient.util.task.RestoreTask;
import java.text.DateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.realms.NarrationHelper;
import net.minecraft.realms.RealmsLabel;
import net.minecraft.realms.RealmsObjectSelectionList;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsBackupScreen extends RealmsScreen {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final ResourceLocation PLUS_ICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/plus_icon.png");
    private static final ResourceLocation RESTORE_ICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/restore_icon.png");
    private static final Component RESTORE_TOOLTIP = new TranslatableComponent("mco.backup.button.restore");
    private static final Component HAS_CHANGES_TOOLTIP = new TranslatableComponent("mco.backup.changes.tooltip");
    private static final Component TITLE = new TranslatableComponent("mco.configure.world.backup");
    private static final Component NO_BACKUPS_LABEL = new TranslatableComponent("mco.backup.nobackups");
    private static int lastScrollPosition = -1;
    private final RealmsConfigureWorldScreen lastScreen;
    private List<Backup> backups = Collections.emptyList();
    @Nullable
    private Component toolTip;
    private RealmsBackupScreen.BackupObjectSelectionList backupObjectSelectionList;
    private int selectedBackup = -1;
    private final int slotId;
    private Button downloadButton;
    private Button restoreButton;
    private Button changesButton;
    private Boolean noBackups = false;
    private final RealmsServer serverData;
    private RealmsLabel titleLabel;

    public RealmsBackupScreen(RealmsConfigureWorldScreen realmsConfigureWorldScreen, RealmsServer realmsServer, int i) {
        this.lastScreen = realmsConfigureWorldScreen;
        this.serverData = realmsServer;
        this.slotId = i;
    }

    @Override
    public void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.backupObjectSelectionList = new RealmsBackupScreen.BackupObjectSelectionList();
        if (lastScrollPosition != -1) {
            this.backupObjectSelectionList.setScrollAmount(lastScrollPosition);
        }

        (new Thread("Realms-fetch-backups") {
            @Override
            public void run() {
                RealmsClient realmsClient = RealmsClient.create();

                try {
                    List<Backup> list = realmsClient.backupsFor(RealmsBackupScreen.this.serverData.id).backups;
                    RealmsBackupScreen.this.minecraft.execute(() -> {
                        RealmsBackupScreen.this.backups = list;
                        RealmsBackupScreen.this.noBackups = RealmsBackupScreen.this.backups.isEmpty();
                        RealmsBackupScreen.this.backupObjectSelectionList.clear();

                        for (Backup backup : RealmsBackupScreen.this.backups) {
                            RealmsBackupScreen.this.backupObjectSelectionList.addEntry(backup);
                        }

                        RealmsBackupScreen.this.generateChangeList();
                    });
                } catch (RealmsServiceException realmsServiceException) {
                    RealmsBackupScreen.LOGGER.error("Couldn't request backups", realmsServiceException);
                }
            }
        }).start();
        this.downloadButton = this.addButton(
            new Button(this.width - 135, row(1), 120, 20, new TranslatableComponent("mco.backup.button.download"), button -> this.downloadClicked())
        );
        this.restoreButton = this.addButton(
            new Button(
                this.width - 135, row(3), 120, 20, new TranslatableComponent("mco.backup.button.restore"), button -> this.restoreClicked(this.selectedBackup)
            )
        );
        this.changesButton = this.addButton(new Button(this.width - 135, row(5), 120, 20, new TranslatableComponent("mco.backup.changes.tooltip"), button -> {
            this.minecraft.setScreen(new RealmsBackupInfoScreen(this, this.backups.get(this.selectedBackup)));
            this.selectedBackup = -1;
        }));
        this.addButton(new Button(this.width - 100, this.height - 35, 85, 20, CommonComponents.GUI_BACK, button -> this.minecraft.setScreen(this.lastScreen)));
        this.addWidget(this.backupObjectSelectionList);
        this.titleLabel = this.addWidget(new RealmsLabel(new TranslatableComponent("mco.configure.world.backup"), this.width / 2, 12, 16777215));
        this.magicalSpecialHackyFocus(this.backupObjectSelectionList);
        this.updateButtonStates();
        this.narrateLabels();
    }

    private void generateChangeList() {
        if (this.backups.size() > 1) {
            for (int i = 0; i < this.backups.size() - 1; i++) {
                Backup backup = this.backups.get(i);
                Backup backup2 = this.backups.get(i + 1);
                if (!backup.metadata.isEmpty() && !backup2.metadata.isEmpty()) {
                    for (String string : backup.metadata.keySet()) {
                        if (!string.contains("Uploaded") && backup2.metadata.containsKey(string)) {
                            if (!backup.metadata.get(string).equals(backup2.metadata.get(string))) {
                                this.addToChangeList(backup, string);
                            }
                        } else {
                            this.addToChangeList(backup, string);
                        }
                    }
                }
            }
        }
    }

    private void addToChangeList(Backup backup, String string) {
        if (string.contains("Uploaded")) {
            String string2 = DateFormat.getDateTimeInstance(3, 3).format(backup.lastModifiedDate);
            backup.changeList.put(string, string2);
            backup.setUploadedVersion(true);
        } else {
            backup.changeList.put(string, backup.metadata.get(string));
        }
    }

    private void updateButtonStates() {
        this.restoreButton.visible = this.shouldRestoreButtonBeVisible();
        this.changesButton.visible = this.shouldChangesButtonBeVisible();
    }

    private boolean shouldChangesButtonBeVisible() {
        return this.selectedBackup == -1 ? false : !this.backups.get(this.selectedBackup).changeList.isEmpty();
    }

    private boolean shouldRestoreButtonBeVisible() {
        return this.selectedBackup == -1 ? false : !this.serverData.expired;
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

    private void restoreClicked(int i) {
        if (i >= 0 && i < this.backups.size() && !this.serverData.expired) {
            this.selectedBackup = i;
            Date date = this.backups.get(i).lastModifiedDate;
            String string = DateFormat.getDateTimeInstance(3, 3).format(date);
            String string2 = RealmsUtil.convertToAgePresentationFromInstant(date);
            Component component = new TranslatableComponent("mco.configure.world.restore.question.line1", string, string2);
            Component component2 = new TranslatableComponent("mco.configure.world.restore.question.line2");
            this.minecraft.setScreen(new RealmsLongConfirmationScreen(bl -> {
                if (bl) {
                    this.restore();
                } else {
                    this.selectedBackup = -1;
                    this.minecraft.setScreen(this);
                }
            }, RealmsLongConfirmationScreen.Type.Warning, component, component2, true));
        }
    }

    private void downloadClicked() {
        Component component = new TranslatableComponent("mco.configure.world.restore.download.question.line1");
        Component component2 = new TranslatableComponent("mco.configure.world.restore.download.question.line2");
        this.minecraft.setScreen(new RealmsLongConfirmationScreen(bl -> {
            if (bl) {
                this.downloadWorldData();
            } else {
                this.minecraft.setScreen(this);
            }
        }, RealmsLongConfirmationScreen.Type.Info, component, component2, true));
    }

    private void downloadWorldData() {
        this.minecraft
            .setScreen(
                new RealmsLongRunningMcoTaskScreen(
                    this.lastScreen.getNewScreen(),
                    new DownloadTask(
                        this.serverData.id,
                        this.slotId,
                        this.serverData.name + " (" + this.serverData.slots.get(this.serverData.activeSlot).getSlotName(this.serverData.activeSlot) + ")",
                        this
                    )
                )
            );
    }

    private void restore() {
        Backup backup = this.backups.get(this.selectedBackup);
        this.selectedBackup = -1;
        this.minecraft
            .setScreen(new RealmsLongRunningMcoTaskScreen(this.lastScreen.getNewScreen(), new RestoreTask(backup, this.serverData.id, this.lastScreen)));
    }

    @Override
    public void render(PoseStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        this.toolTip = null;
        this.renderBackground(matrixStack);
        this.backupObjectSelectionList.render(matrixStack, mouseX, mouseY, partialTicks);
        this.titleLabel.render(this, matrixStack);
        this.font.draw(matrixStack, TITLE, (this.width - 150) / 2 - 90, 20.0F, 10526880);
        if (this.noBackups) {
            this.font.draw(matrixStack, NO_BACKUPS_LABEL, 20.0F, this.height / 2 - 10, 16777215);
        }

        this.downloadButton.active = !this.noBackups;
        super.render(matrixStack, mouseX, mouseY, partialTicks);
        if (this.toolTip != null) {
            this.renderMousehoverTooltip(matrixStack, this.toolTip, mouseX, mouseY);
        }
    }

    protected void renderMousehoverTooltip(PoseStack poseStack, @Nullable Component component, int i, int j) {
        if (component != null) {
            int k = i + 12;
            int l = j - 12;
            int m = this.font.width(component);
            this.fillGradient(poseStack, k - 3, l - 3, k + m + 3, l + 8 + 3, -1073741824, -1073741824);
            this.font.drawShadow(poseStack, component, k, l, 16777215);
        }
    }

    @Environment(EnvType.CLIENT)
    class BackupObjectSelectionList extends RealmsObjectSelectionList<RealmsBackupScreen.Entry> {
        public BackupObjectSelectionList() {
            super(RealmsBackupScreen.this.width - 150, RealmsBackupScreen.this.height, 32, RealmsBackupScreen.this.height - 15, 36);
        }

        public void addEntry(Backup backup) {
            this.addEntry(RealmsBackupScreen.this.new Entry(backup));
        }

        @Override
        public int getRowWidth() {
            return (int)(this.width * 0.93);
        }

        @Override
        public boolean isFocused() {
            return RealmsBackupScreen.this.getFocused() == this;
        }

        @Override
        public int getMaxPosition() {
            return this.getItemCount() * 36;
        }

        @Override
        public void renderBackground(PoseStack matrixStack) {
            RealmsBackupScreen.this.renderBackground(matrixStack);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (button != 0) {
                return false;
            }

            if (mouseX < this.getScrollbarPosition() && mouseY >= this.y0 && mouseY <= this.y1) {
                int i = this.width / 2 - 92;
                int j = this.width;
                int k = (int)Math.floor(mouseY - this.y0) - this.headerHeight + (int)this.getScrollAmount();
                int l = k / this.itemHeight;
                if (mouseX >= i && mouseX <= j && l >= 0 && k >= 0 && l < this.getItemCount()) {
                    this.selectItem(l);
                    this.itemClicked(k, l, mouseX, mouseY, this.width);
                }

                return true;
            } else {
                return false;
            }
        }

        @Override
        public int getScrollbarPosition() {
            return this.width - 5;
        }

        @Override
        public void itemClicked(int i, int j, double d, double e, int k) {
            int l = this.width - 35;
            int m = j * this.itemHeight + 36 - (int)this.getScrollAmount();
            int n = l + 10;
            int o = m - 3;
            if (d >= l && d <= l + 9 && e >= m && e <= m + 9) {
                if (!RealmsBackupScreen.this.backups.get(j).changeList.isEmpty()) {
                    RealmsBackupScreen.this.selectedBackup = -1;
                    RealmsBackupScreen.lastScrollPosition = (int)this.getScrollAmount();
                    this.minecraft.setScreen(new RealmsBackupInfoScreen(RealmsBackupScreen.this, RealmsBackupScreen.this.backups.get(j)));
                }
            } else if (d >= n && d < n + 13 && e >= o && e < o + 15) {
                RealmsBackupScreen.lastScrollPosition = (int)this.getScrollAmount();
                RealmsBackupScreen.this.restoreClicked(j);
            }
        }

        @Override
        public void selectItem(int index) {
            this.setSelectedItem(index);
            if (index != -1) {
                NarrationHelper.now(I18n.get("narrator.select", RealmsBackupScreen.this.backups.get(index).lastModifiedDate.toString()));
            }

            this.selectInviteListItem(index);
        }

        public void selectInviteListItem(int i) {
            RealmsBackupScreen.this.selectedBackup = i;
            RealmsBackupScreen.this.updateButtonStates();
        }

        public void setSelected(@Nullable RealmsBackupScreen.Entry entry) {
            super.setSelected(entry);
            RealmsBackupScreen.this.selectedBackup = this.children().indexOf(entry);
            RealmsBackupScreen.this.updateButtonStates();
        }
    }

    @Environment(EnvType.CLIENT)
    class Entry extends ObjectSelectionList.Entry<RealmsBackupScreen.Entry> {
        private final Backup backup;

        public Entry(Backup backup) {
            this.backup = backup;
        }

        @Override
        public void render(
            PoseStack matrixStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTicks
        ) {
            this.renderBackupItem(matrixStack, this.backup, left - 40, top, mouseX, mouseY);
        }

        private void renderBackupItem(PoseStack poseStack, Backup backup, int i, int j, int k, int l) {
            int m = backup.isUploadedVersion() ? -8388737 : 16777215;
            RealmsBackupScreen.this.font
                .draw(poseStack, "Backup (" + RealmsUtil.convertToAgePresentationFromInstant(backup.lastModifiedDate) + ")", i + 40, j + 1, m);
            RealmsBackupScreen.this.font.draw(poseStack, this.getMediumDatePresentation(backup.lastModifiedDate), i + 40, j + 12, 5000268);
            int n = RealmsBackupScreen.this.width - 175;
            int o = -3;
            int p = n - 10;
            int q = 0;
            if (!RealmsBackupScreen.this.serverData.expired) {
                this.drawRestore(poseStack, n, j + -3, k, l);
            }

            if (!backup.changeList.isEmpty()) {
                this.drawInfo(poseStack, p, j + 0, k, l);
            }
        }

        private String getMediumDatePresentation(Date date) {
            return DateFormat.getDateTimeInstance(3, 3).format(date);
        }

        private void drawRestore(PoseStack poseStack, int i, int j, int k, int l) {
            boolean bl = k >= i && k <= i + 12 && l >= j && l <= j + 14 && l < RealmsBackupScreen.this.height - 15 && l > 32;
            RealmsBackupScreen.this.minecraft.getTextureManager().bind(RealmsBackupScreen.RESTORE_ICON_LOCATION);
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.pushMatrix();
            RenderSystem.scalef(0.5F, 0.5F, 0.5F);
            float f = bl ? 28.0F : 0.0F;
            GuiComponent.blit(poseStack, i * 2, j * 2, 0.0F, f, 23, 28, 23, 56);
            RenderSystem.popMatrix();
            if (bl) {
                RealmsBackupScreen.this.toolTip = RealmsBackupScreen.RESTORE_TOOLTIP;
            }
        }

        private void drawInfo(PoseStack poseStack, int i, int j, int k, int l) {
            boolean bl = k >= i && k <= i + 8 && l >= j && l <= j + 8 && l < RealmsBackupScreen.this.height - 15 && l > 32;
            RealmsBackupScreen.this.minecraft.getTextureManager().bind(RealmsBackupScreen.PLUS_ICON_LOCATION);
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.pushMatrix();
            RenderSystem.scalef(0.5F, 0.5F, 0.5F);
            float f = bl ? 15.0F : 0.0F;
            GuiComponent.blit(poseStack, i * 2, j * 2, 0.0F, f, 15, 15, 15, 30);
            RenderSystem.popMatrix();
            if (bl) {
                RealmsBackupScreen.this.toolTip = RealmsBackupScreen.HAS_CHANGES_TOOLTIP;
            }
        }
    }
}

