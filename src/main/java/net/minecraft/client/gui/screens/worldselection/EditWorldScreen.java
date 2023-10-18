package net.minecraft.client.gui.screens.worldselection;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.FileUtil;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.ReportedNbtException;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class EditWorldScreen extends Screen {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component NAME_LABEL;
    private static final Component RESET_ICON_BUTTON;
    private static final Component FOLDER_BUTTON;
    private static final Component BACKUP_BUTTON;
    private static final Component BACKUP_FOLDER_BUTTON;
    private static final Component OPTIMIZE_BUTTON;
    private static final Component OPTIMIZE_TITLE;
    private static final Component OPTIMIIZE_DESCRIPTION;
    private static final Component SAVE_BUTTON;
    private static final int DEFAULT_WIDTH = 200;
    private static final int VERTICAL_SPACING = 4;
    private static final int HALF_WIDTH = 98;
    private final LinearLayout layout = LinearLayout.vertical().spacing(5);
    private final BooleanConsumer callback;
    private final LevelStorageSource.LevelStorageAccess levelAccess;

    public static EditWorldScreen create(Minecraft minecraft, LevelStorageSource.LevelStorageAccess levelStorageAccess, BooleanConsumer booleanConsumer) throws IOException {
        LevelSummary levelSummary = levelStorageAccess.getSummary(levelStorageAccess.getDataTag());
        return new EditWorldScreen(minecraft, levelStorageAccess, levelSummary.getLevelName(), booleanConsumer);
    }

    private EditWorldScreen(Minecraft minecraft, LevelStorageSource.LevelStorageAccess levelStorageAccess, String string, BooleanConsumer booleanConsumer) {
        super(Component.translatable("selectWorld.edit.title"));
        this.callback = booleanConsumer;
        this.levelAccess = levelStorageAccess;
        Font font = minecraft.font;
        this.layout.addChild(new SpacerElement(200, 20));
        this.layout.addChild(new StringWidget(NAME_LABEL, font));
        EditBox editBox = (EditBox)this.layout.addChild(new EditBox(font, 200, 20, NAME_LABEL));
        editBox.setValue(string);
        LinearLayout linearLayout = LinearLayout.horizontal().spacing(4);
        Button button = (Button)linearLayout.addChild(Button.builder(SAVE_BUTTON, (buttonx) -> {
            this.onRename(editBox.getValue());
        }).width(98).build());
        linearLayout.addChild(Button.builder(CommonComponents.GUI_CANCEL, (buttonx) -> {
            this.onClose();
        }).width(98).build());
        editBox.setResponder((stringx) -> {
            button.active = !Util.isBlank(stringx);
        });
        ((Button)this.layout.addChild(Button.builder(RESET_ICON_BUTTON, (buttonx) -> {
            levelStorageAccess.getIconFile().ifPresent((path) -> {
                FileUtils.deleteQuietly(path.toFile());
            });
            buttonx.active = false;
        }).width(200).build())).active = levelStorageAccess.getIconFile().filter((path) -> {
            return Files.isRegularFile(path, new LinkOption[0]);
        }).isPresent();
        this.layout.addChild(Button.builder(FOLDER_BUTTON, (buttonx) -> {
            Util.getPlatform().openFile(levelStorageAccess.getLevelPath(LevelResource.ROOT).toFile());
        }).width(200).build());
        this.layout.addChild(Button.builder(BACKUP_BUTTON, (buttonx) -> {
            boolean bl = makeBackupAndShowToast(levelStorageAccess);
            this.callback.accept(!bl);
        }).width(200).build());
        this.layout.addChild(Button.builder(BACKUP_FOLDER_BUTTON, (buttonx) -> {
            LevelStorageSource levelStorageSource = minecraft.getLevelSource();
            Path path = levelStorageSource.getBackupPath();

            try {
                FileUtil.createDirectoriesSafe(path);
            } catch (IOException var5) {
                throw new RuntimeException(var5);
            }

            Util.getPlatform().openFile(path.toFile());
        }).width(200).build());
        this.layout.addChild(Button.builder(OPTIMIZE_BUTTON, (buttonx) -> {
            minecraft.setScreen(new BackupConfirmScreen(() -> {
                minecraft.setScreen(this);
            }, (bl, bl2) -> {
                if (bl) {
                    makeBackupAndShowToast(levelStorageAccess);
                }

                minecraft.setScreen(OptimizeWorldScreen.create(minecraft, this.callback, minecraft.getFixerUpper(), levelStorageAccess, bl2));
            }, OPTIMIZE_TITLE, OPTIMIIZE_DESCRIPTION, true));
        }).width(200).build());
        this.layout.addChild(new SpacerElement(200, 20));
        this.layout.addChild(linearLayout);
        this.setInitialFocus(editBox);
        this.layout.visitWidgets((guiEventListener) -> {
            AbstractWidget var10000 = (AbstractWidget)this.addRenderableWidget(guiEventListener);
        });
    }

    protected void init() {
        this.repositionElements();
    }

    protected void repositionElements() {
        this.layout.arrangeElements();
        FrameLayout.centerInRectangle(this.layout, this.getRectangle());
    }

    public void onClose() {
        this.callback.accept(false);
    }

    private void onRename(String string) {
        try {
            this.levelAccess.renameLevel(string);
        } catch (NbtException | ReportedNbtException | IOException var3) {
            LOGGER.error((String)"Failed to access world '{}'", (Object)this.levelAccess.getLevelId(), (Object)var3);
            SystemToast.onWorldAccessFailure(this.minecraft, this.levelAccess.getLevelId());
        }

        this.callback.accept(true);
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
        super.render(guiGraphics, i, j, f);
        guiGraphics.drawCenteredString(this.font, (Component)this.title, this.width / 2, 15, 16777215);
    }

    static {
        NAME_LABEL = Component.translatable("selectWorld.enterName").withStyle(ChatFormatting.GRAY);
        RESET_ICON_BUTTON = Component.translatable("selectWorld.edit.resetIcon");
        FOLDER_BUTTON = Component.translatable("selectWorld.edit.openFolder");
        BACKUP_BUTTON = Component.translatable("selectWorld.edit.backup");
        BACKUP_FOLDER_BUTTON = Component.translatable("selectWorld.edit.backupFolder");
        OPTIMIZE_BUTTON = Component.translatable("selectWorld.edit.optimize");
        OPTIMIZE_TITLE = Component.translatable("optimizeWorld.confirm.title");
        OPTIMIIZE_DESCRIPTION = Component.translatable("optimizeWorld.confirm.description");
        SAVE_BUTTON = Component.translatable("selectWorld.edit.save");
    }
}

