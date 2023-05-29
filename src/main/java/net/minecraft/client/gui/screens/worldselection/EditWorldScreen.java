package net.minecraft.client.gui.screens.worldselection;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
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
import net.minecraft.network.chat.MutableComponent;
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

    public EditWorldScreen(BooleanConsumer booleanConsumer, LevelStorageSource.LevelStorageAccess levelStorageAccess) {
        super(Component.translatable("selectWorld.edit.title"));
        this.callback = booleanConsumer;
        this.levelAccess = levelStorageAccess;
    }

    public void tick() {
        this.nameEdit.tick();
    }

    protected void init() {
        this.renameButton = Button.builder(Component.translatable("selectWorld.edit.save"), (buttonx) -> {
            this.onRename();
        }).bounds(this.width / 2 - 100, this.height / 4 + 144 + 5, 98, 20).build();
        this.nameEdit = new EditBox(this.font, this.width / 2 - 100, 38, 200, 20, Component.translatable("selectWorld.enterName"));
        LevelSummary levelSummary = this.levelAccess.getSummary();
        String string = levelSummary == null ? "" : levelSummary.getLevelName();
        this.nameEdit.setValue(string);
        this.nameEdit.setResponder((stringx) -> {
            this.renameButton.active = !stringx.trim().isEmpty();
        });
        this.addWidget(this.nameEdit);
        Button button = (Button)this.addRenderableWidget(Button.builder(Component.translatable("selectWorld.edit.resetIcon"), (buttonx) -> {
            this.levelAccess.getIconFile().ifPresent((path) -> {
                FileUtils.deleteQuietly(path.toFile());
            });
            buttonx.active = false;
        }).bounds(this.width / 2 - 100, this.height / 4 + 0 + 5, 200, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("selectWorld.edit.openFolder"), (buttonx) -> {
            Util.getPlatform().openFile(this.levelAccess.getLevelPath(LevelResource.ROOT).toFile());
        }).bounds(this.width / 2 - 100, this.height / 4 + 24 + 5, 200, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("selectWorld.edit.backup"), (buttonx) -> {
            boolean bl = makeBackupAndShowToast(this.levelAccess);
            this.callback.accept(!bl);
        }).bounds(this.width / 2 - 100, this.height / 4 + 48 + 5, 200, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("selectWorld.edit.backupFolder"), (buttonx) -> {
            LevelStorageSource levelStorageSource = this.minecraft.getLevelSource();
            Path path = levelStorageSource.getBackupPath();

            try {
                FileUtil.createDirectoriesSafe(path);
            } catch (IOException var5) {
                throw new RuntimeException(var5);
            }

            Util.getPlatform().openFile(path.toFile());
        }).bounds(this.width / 2 - 100, this.height / 4 + 72 + 5, 200, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("selectWorld.edit.optimize"), (buttonx) -> {
            this.minecraft.setScreen(new BackupConfirmScreen(this, (bl, bl2) -> {
                if (bl) {
                    makeBackupAndShowToast(this.levelAccess);
                }

                this.minecraft.setScreen(OptimizeWorldScreen.create(this.minecraft, this.callback, this.minecraft.getFixerUpper(), this.levelAccess, bl2));
            }, Component.translatable("optimizeWorld.confirm.title"), Component.translatable("optimizeWorld.confirm.description"), true));
        }).bounds(this.width / 2 - 100, this.height / 4 + 96 + 5, 200, 20).build());
        this.addRenderableWidget(this.renameButton);
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, (buttonx) -> {
            this.callback.accept(false);
        }).bounds(this.width / 2 + 2, this.height / 4 + 144 + 5, 98, 20).build());
        button.active = this.levelAccess.getIconFile().filter((path) -> {
            return Files.isRegularFile(path, new LinkOption[0]);
        }).isPresent();
        this.setInitialFocus(this.nameEdit);
    }

    public void resize(Minecraft minecraft, int i, int j) {
        String string = this.nameEdit.getValue();
        this.init(minecraft, i, j);
        this.nameEdit.setValue(string);
    }

    public void onClose() {
        this.callback.accept(false);
    }

    private void onRename() {
        try {
            this.levelAccess.renameLevel(this.nameEdit.getValue().trim());
            this.callback.accept(true);
        } catch (IOException var2) {
            LOGGER.error((String)"Failed to access world '{}'", (Object)this.levelAccess.getLevelId(), (Object)var2);
            SystemToast.onWorldAccessFailure(this.minecraft, this.levelAccess.getLevelId());
            this.callback.accept(true);
        }

    }

    public static void makeBackupAndShowToast(LevelStorageSource levelStorageSource, String string) {
        boolean bl = false;

        try {
            LevelStorageSource.LevelStorageAccess levelStorageAccess = levelStorageSource.validateAndCreateAccess(string);

            try {
                bl = true;
                makeBackupAndShowToast(levelStorageAccess);
            } catch (Throwable var7) {
                if (levelStorageAccess != null) {
                    try {
                        levelStorageAccess.close();
                    } catch (Throwable var6) {
                        var7.addSuppressed(var6);
                    }
                }

                throw var7;
            }

            if (levelStorageAccess != null) {
                levelStorageAccess.close();
            }
        } catch (IOException var8) {
            if (!bl) {
                SystemToast.onWorldAccessFailure(Minecraft.getInstance(), string);
            }

            LOGGER.warn((String)"Failed to create backup of level {}", (Object)string, (Object)var8);
        } catch (ContentValidationException var9) {
            LOGGER.warn((String)"{}", (Object)var9.getMessage());
            SystemToast.onWorldAccessFailure(Minecraft.getInstance(), string);
        }

    }

    public static boolean makeBackupAndShowToast(LevelStorageSource.LevelStorageAccess levelStorageAccess) {
        long l = 0L;
        IOException iOException = null;

        try {
            l = levelStorageAccess.makeWorldBackup();
        } catch (IOException var6) {
            iOException = var6;
        }

        MutableComponent component3;
        MutableComponent component4;
        if (iOException != null) {
            component3 = Component.translatable("selectWorld.edit.backupFailed");
            component4 = Component.literal(iOException.getMessage());
            Minecraft.getInstance().getToasts().addToast(new SystemToast(SystemToast.SystemToastIds.WORLD_BACKUP, component3, component4));
            return false;
        } else {
            component3 = Component.translatable("selectWorld.edit.backupCreated", levelStorageAccess.getLevelId());
            component4 = Component.translatable("selectWorld.edit.backupSize", Mth.ceil((double)l / 1048576.0));
            Minecraft.getInstance().getToasts().addToast(new SystemToast(SystemToast.SystemToastIds.WORLD_BACKUP, component3, component4));
            return true;
        }
    }

    public void render(GuiGraphics guiGraphics, int i, int j, float f) {
        this.renderBackground(guiGraphics);
        guiGraphics.drawCenteredString(this.font, (Component)this.title, this.width / 2, 15, 16777215);
        guiGraphics.drawString(this.font, (Component)NAME_LABEL, this.width / 2 - 100, 24, 10526880);
        this.nameEdit.render(guiGraphics, i, j, f);
        super.render(guiGraphics, i, j, f);
    }
}

