package net.minecraft.client.gui.screens.worldselection;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.FileUtil;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.world.level.validation.ContentValidationException;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class EditWorldScreen extends Screen {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component NAME_LABEL = Component.translatable("selectWorld.enterName");
    private Button renameButton;
    private final BooleanConsumer callback;
    private EditBox nameEdit;
    private final LevelStorageSource.LevelStorageAccess levelAccess;

    public EditWorldScreen(BooleanConsumer callback, LevelStorageSource.LevelStorageAccess levelAccess) {
        super(Component.translatable("selectWorld.edit.title"));
        this.callback = callback;
        this.levelAccess = levelAccess;
    }

    @Override
    public void tick() {
        this.nameEdit.tick();
    }

    @Override
    protected void init() {
        this.renameButton = Button.builder(Component.translatable("selectWorld.edit.save"), buttonx -> this.onRename())
            .bounds(this.width / 2 - 100, this.height / 4 + 144 + 5, 98, 20)
            .build();
        this.nameEdit = new EditBox(this.font, this.width / 2 - 100, 38, 200, 20, Component.translatable("selectWorld.enterName"));
        LevelSummary levelSummary = this.levelAccess.getSummary();
        String string = levelSummary == null ? "" : levelSummary.getLevelName();
        this.nameEdit.setValue(string);
        this.nameEdit.setResponder(stringx -> this.renameButton.active = !stringx.trim().isEmpty());
        this.addWidget(this.nameEdit);
        Button button = this.addRenderableWidget(Button.builder(Component.translatable("selectWorld.edit.resetIcon"), buttonx -> {
            this.levelAccess.getIconFile().ifPresent(path -> FileUtils.deleteQuietly(path.toFile()));
            buttonx.active = false;
        }).bounds(this.width / 2 - 100, this.height / 4 + 0 + 5, 200, 20).build());
        this.addRenderableWidget(
            Button.builder(
                    Component.translatable("selectWorld.edit.openFolder"),
                    buttonx -> Util.getPlatform().openFile(this.levelAccess.getLevelPath(LevelResource.ROOT).toFile())
                )
                .bounds(this.width / 2 - 100, this.height / 4 + 24 + 5, 200, 20)
                .build()
        );
        this.addRenderableWidget(Button.builder(Component.translatable("selectWorld.edit.backup"), buttonx -> {
            boolean bl = makeBackupAndShowToast(this.levelAccess);
            this.callback.accept(!bl);
        }).bounds(this.width / 2 - 100, this.height / 4 + 48 + 5, 200, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("selectWorld.edit.backupFolder"), buttonx -> {
            LevelStorageSource levelStorageSource = this.minecraft.getLevelSource();
            Path path = levelStorageSource.getBackupPath();

            try {
                FileUtil.createDirectoriesSafe(path);
            } catch (IOException iOException) {
                throw new RuntimeException(iOException);
            }

            Util.getPlatform().openFile(path.toFile());
        }).bounds(this.width / 2 - 100, this.height / 4 + 72 + 5, 200, 20).build());
        this.addRenderableWidget(
            Button.builder(
                    Component.translatable("selectWorld.edit.optimize"), buttonx -> this.minecraft.setScreen(new BackupConfirmScreen(this, (bl, bl2) -> {
                        if (bl) {
                            makeBackupAndShowToast(this.levelAccess);
                        }

                        this.minecraft
                            .setScreen(OptimizeWorldScreen.create(this.minecraft, this.callback, this.minecraft.getFixerUpper(), this.levelAccess, bl2));
                    }, Component.translatable("optimizeWorld.confirm.title"), Component.translatable("optimizeWorld.confirm.description"), true))
                )
                .bounds(this.width / 2 - 100, this.height / 4 + 96 + 5, 200, 20)
                .build()
        );
        this.addRenderableWidget(this.renameButton);
        this.addRenderableWidget(
            Button.builder(CommonComponents.GUI_CANCEL, buttonx -> this.callback.accept(false))
                .bounds(this.width / 2 + 2, this.height / 4 + 144 + 5, 98, 20)
                .build()
        );
        button.active = this.levelAccess.getIconFile().filter(path -> Files.isRegularFile(path)).isPresent();
        this.setInitialFocus(this.nameEdit);
    }

    @Override
    public void resize(Minecraft minecraft, int width, int height) {
        String string = this.nameEdit.getValue();
        this.init(minecraft, width, height);
        this.nameEdit.setValue(string);
    }

    @Override
    public void onClose() {
        this.callback.accept(false);
    }

    /**
     * Saves changes to the world name and closes this GUI.
     */
    private void onRename() {
        try {
            this.levelAccess.renameLevel(this.nameEdit.getValue().trim());
            this.callback.accept(true);
        } catch (IOException iOException) {
            LOGGER.error("Failed to access world '{}'", this.levelAccess.getLevelId(), iOException);
            SystemToast.onWorldAccessFailure(this.minecraft, this.levelAccess.getLevelId());
            this.callback.accept(true);
        }
    }

    public static void makeBackupAndShowToast(LevelStorageSource levelSource, String levelName) {
        boolean bl = false;

        try (LevelStorageSource.LevelStorageAccess levelStorageAccess = levelSource.validateAndCreateAccess(levelName)) {
            bl = true;
            makeBackupAndShowToast(levelStorageAccess);
        } catch (IOException iOException) {
            if (!bl) {
                SystemToast.onWorldAccessFailure(Minecraft.getInstance(), levelName);
            }

            LOGGER.warn("Failed to create backup of level {}", levelName, iOException);
        } catch (ContentValidationException contentValidationException) {
            LOGGER.warn("{}", contentValidationException.getMessage());
            SystemToast.onWorldAccessFailure(Minecraft.getInstance(), levelName);
        }
    }

    public static boolean makeBackupAndShowToast(LevelStorageSource.LevelStorageAccess levelAccess) {
        long l = 0L;
        IOException iOException = null;

        try {
            l = levelAccess.makeWorldBackup();
        } catch (IOException iOException2) {
            iOException = iOException2;
        }

        if (iOException != null) {
            Component component = Component.translatable("selectWorld.edit.backupFailed");
            Component component2 = Component.literal(iOException.getMessage());
            Minecraft.getInstance().getToasts().addToast(new SystemToast(SystemToast.SystemToastIds.WORLD_BACKUP, component, component2));
            return false;
        } else {
            Component component3 = Component.translatable("selectWorld.edit.backupCreated", levelAccess.getLevelId());
            Component component4 = Component.translatable("selectWorld.edit.backupSize", Mth.ceil(l / 1048576.0));
            Minecraft.getInstance().getToasts().addToast(new SystemToast(SystemToast.SystemToastIds.WORLD_BACKUP, component3, component4));
            return true;
        }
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
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 16777215);
        guiGraphics.drawString(this.font, NAME_LABEL, this.width / 2 - 100, 24, 10526880);
        this.nameEdit.render(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }
}

