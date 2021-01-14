package com.mojang.realmsclient.gui.screens;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.vertex.PoseStack;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.realms.NarrationHelper;
import net.minecraft.realms.RealmsLabel;
import net.minecraft.realms.RealmsObjectSelectionList;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.world.level.storage.LevelSummary;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsSelectFileToUploadScreen extends RealmsScreen {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Component WORLD_TEXT = new TranslatableComponent("selectWorld.world");
    private static final Component REQUIRES_CONVERSION_TEXT = new TranslatableComponent("selectWorld.conversion");
    private static final Component HARDCORE_TEXT = new TranslatableComponent("mco.upload.hardcore").withStyle(ChatFormatting.DARK_RED);
    private static final Component CHEATS_TEXT = new TranslatableComponent("selectWorld.cheats");
    private static final DateFormat DATE_FORMAT = new SimpleDateFormat();
    private final RealmsResetWorldScreen lastScreen;
    private final long worldId;
    private final int slotId;
    private Button uploadButton;
    private List<LevelSummary> levelList = Lists.newArrayList();
    private int selectedWorld = -1;
    private RealmsSelectFileToUploadScreen.WorldSelectionList worldSelectionList;
    private RealmsLabel titleLabel;
    private RealmsLabel subtitleLabel;
    private RealmsLabel noWorldsLabel;
    private final Runnable callback;

    public RealmsSelectFileToUploadScreen(long l, int i, RealmsResetWorldScreen realmsResetWorldScreen, Runnable runnable) {
        this.lastScreen = realmsResetWorldScreen;
        this.worldId = l;
        this.slotId = i;
        this.callback = runnable;
    }

    private void loadLevelList() throws Exception {
        this.levelList = this.minecraft.getLevelSource().getLevelList().stream().sorted((levelSummaryx, levelSummary2) -> {
            if (levelSummaryx.getLastPlayed() < levelSummary2.getLastPlayed()) {
                return 1;
            } else {
                return levelSummaryx.getLastPlayed() > levelSummary2.getLastPlayed() ? -1 : levelSummaryx.getLevelId().compareTo(levelSummary2.getLevelId());
            }
        }).collect(Collectors.toList());

        for (LevelSummary levelSummary : this.levelList) {
            this.worldSelectionList.addEntry(levelSummary);
        }
    }

    @Override
    public void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.worldSelectionList = new RealmsSelectFileToUploadScreen.WorldSelectionList();

        try {
            this.loadLevelList();
        } catch (Exception exception) {
            LOGGER.error("Couldn't load level list", exception);
            this.minecraft
                .setScreen(
                    new RealmsGenericErrorScreen(new TextComponent("Unable to load worlds"), Component.nullToEmpty(exception.getMessage()), this.lastScreen)
                );
            return;
        }

        this.addWidget(this.worldSelectionList);
        this.uploadButton = this.addButton(
            new Button(this.width / 2 - 154, this.height - 32, 153, 20, new TranslatableComponent("mco.upload.button.name"), button -> this.upload())
        );
        this.uploadButton.active = this.selectedWorld >= 0 && this.selectedWorld < this.levelList.size();
        this.addButton(
            new Button(this.width / 2 + 6, this.height - 32, 153, 20, CommonComponents.GUI_BACK, button -> this.minecraft.setScreen(this.lastScreen))
        );
        this.titleLabel = this.addWidget(new RealmsLabel(new TranslatableComponent("mco.upload.select.world.title"), this.width / 2, 13, 16777215));
        this.subtitleLabel = this.addWidget(new RealmsLabel(new TranslatableComponent("mco.upload.select.world.subtitle"), this.width / 2, row(-1), 10526880));
        if (this.levelList.isEmpty()) {
            this.noWorldsLabel = this.addWidget(
                new RealmsLabel(new TranslatableComponent("mco.upload.select.world.none"), this.width / 2, this.height / 2 - 20, 16777215)
            );
        } else {
            this.noWorldsLabel = null;
        }

        this.narrateLabels();
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
    }

    private void upload() {
        if (this.selectedWorld != -1 && !this.levelList.get(this.selectedWorld).isHardcore()) {
            LevelSummary levelSummary = this.levelList.get(this.selectedWorld);
            this.minecraft.setScreen(new RealmsUploadScreen(this.worldId, this.slotId, this.lastScreen, levelSummary, this.callback));
        }
    }

    @Override
    public void render(PoseStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(matrixStack);
        this.worldSelectionList.render(matrixStack, mouseX, mouseY, partialTicks);
        this.titleLabel.render(this, matrixStack);
        this.subtitleLabel.render(this, matrixStack);
        if (this.noWorldsLabel != null) {
            this.noWorldsLabel.render(this, matrixStack);
        }

        super.render(matrixStack, mouseX, mouseY, partialTicks);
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

    private static Component gameModeName(LevelSummary levelSummary) {
        return levelSummary.getGameMode().getDisplayName();
    }

    private static String formatLastPlayed(LevelSummary levelSummary) {
        return DATE_FORMAT.format(new Date(levelSummary.getLastPlayed()));
    }

    @Environment(EnvType.CLIENT)
    class Entry extends ObjectSelectionList.Entry<RealmsSelectFileToUploadScreen.Entry> {
        private final LevelSummary levelSummary;
        private final String name;
        private final String id;
        private final Component info;

        public Entry(LevelSummary levelSummary) {
            this.levelSummary = levelSummary;
            this.name = levelSummary.getLevelName();
            this.id = levelSummary.getLevelId() + " (" + RealmsSelectFileToUploadScreen.formatLastPlayed(levelSummary) + ")";
            if (levelSummary.isRequiresConversion()) {
                this.info = RealmsSelectFileToUploadScreen.REQUIRES_CONVERSION_TEXT;
            } else {
                Component component;
                if (levelSummary.isHardcore()) {
                    component = RealmsSelectFileToUploadScreen.HARDCORE_TEXT;
                } else {
                    component = RealmsSelectFileToUploadScreen.gameModeName(levelSummary);
                }

                if (levelSummary.hasCheats()) {
                    component = component.copy().append(", ").append(RealmsSelectFileToUploadScreen.CHEATS_TEXT);
                }

                this.info = component;
            }
        }

        @Override
        public void render(
            PoseStack matrixStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTicks
        ) {
            this.renderItem(matrixStack, this.levelSummary, index, left, top);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            RealmsSelectFileToUploadScreen.this.worldSelectionList.selectItem(RealmsSelectFileToUploadScreen.this.levelList.indexOf(this.levelSummary));
            return true;
        }

        protected void renderItem(PoseStack poseStack, LevelSummary levelSummary, int i, int j, int k) {
            String string;
            if (this.name.isEmpty()) {
                string = RealmsSelectFileToUploadScreen.WORLD_TEXT + " " + (i + 1);
            } else {
                string = this.name;
            }

            RealmsSelectFileToUploadScreen.this.font.draw(poseStack, string, j + 2, k + 1, 16777215);
            RealmsSelectFileToUploadScreen.this.font.draw(poseStack, this.id, j + 2, k + 12, 8421504);
            RealmsSelectFileToUploadScreen.this.font.draw(poseStack, this.info, j + 2, k + 12 + 10, 8421504);
        }
    }

    @Environment(EnvType.CLIENT)
    class WorldSelectionList extends RealmsObjectSelectionList<RealmsSelectFileToUploadScreen.Entry> {
        public WorldSelectionList() {
            super(
                RealmsSelectFileToUploadScreen.this.width,
                RealmsSelectFileToUploadScreen.this.height,
                RealmsSelectFileToUploadScreen.row(0),
                RealmsSelectFileToUploadScreen.this.height - 40,
                36
            );
        }

        public void addEntry(LevelSummary levelSummary) {
            this.addEntry(RealmsSelectFileToUploadScreen.this.new Entry(levelSummary));
        }

        @Override
        public int getMaxPosition() {
            return RealmsSelectFileToUploadScreen.this.levelList.size() * 36;
        }

        @Override
        public boolean isFocused() {
            return RealmsSelectFileToUploadScreen.this.getFocused() == this;
        }

        @Override
        public void renderBackground(PoseStack matrixStack) {
            RealmsSelectFileToUploadScreen.this.renderBackground(matrixStack);
        }

        @Override
        public void selectItem(int index) {
            this.setSelectedItem(index);
            if (index != -1) {
                LevelSummary levelSummary = RealmsSelectFileToUploadScreen.this.levelList.get(index);
                String string = I18n.get("narrator.select.list.position", index + 1, RealmsSelectFileToUploadScreen.this.levelList.size());
                String string2 = NarrationHelper.join(
                    Arrays.asList(
                        levelSummary.getLevelName(),
                        RealmsSelectFileToUploadScreen.formatLastPlayed(levelSummary),
                        RealmsSelectFileToUploadScreen.gameModeName(levelSummary).getString(),
                        string
                    )
                );
                NarrationHelper.now(I18n.get("narrator.select", string2));
            }
        }

        public void setSelected(@Nullable RealmsSelectFileToUploadScreen.Entry entry) {
            super.setSelected(entry);
            RealmsSelectFileToUploadScreen.this.selectedWorld = this.children().indexOf(entry);
            RealmsSelectFileToUploadScreen.this.uploadButton.active = RealmsSelectFileToUploadScreen.this.selectedWorld >= 0
                && RealmsSelectFileToUploadScreen.this.selectedWorld < this.getItemCount()
                && !RealmsSelectFileToUploadScreen.this.levelList.get(RealmsSelectFileToUploadScreen.this.selectedWorld).isHardcore();
        }
    }
}

