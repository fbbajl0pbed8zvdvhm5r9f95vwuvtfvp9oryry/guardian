package net.minecraft.client.gui.screen.world;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ConfirmationListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.toast.SystemToast;
import net.minecraft.client.gui.toast.ToastGui;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_16027341;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldData;
import net.minecraft.world.storage.WorldStorageSource;
import org.apache.commons.io.FileUtils;

@Environment(EnvType.CLIENT)
public class EditWorldScreen extends Screen {
    private ButtonWidget f_70498418;
    private final ConfirmationListener parent;
    private TextFieldWidget searchField;
    private final String worldName;

    public EditWorldScreen(ConfirmationListener confirmationListener, String string) {
        this.parent = confirmationListener;
        this.worldName = string;
    }

    @Override
    public void tick() {
        this.searchField.tick();
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        ButtonWidget buttonWidget = this.addButton(
            new ButtonWidget(3, this.width / 2 - 100, this.height / 4 + 24 + 5, I18n.translate("selectWorld.edit.resetIcon")) {
                @Override
                public void click(double d, double e) {
                    WorldStorageSource worldStorageSource = EditWorldScreen.this.minecraft.getWorldStorageSource();
                    FileUtils.deleteQuietly(worldStorageSource.getFile(EditWorldScreen.this.worldName, "icon.png"));
                    this.active = false;
                }
            }
        );
        this.addButton(new ButtonWidget(4, this.width / 2 - 100, this.height / 4 + 48 + 5, I18n.translate("selectWorld.edit.openFolder")) {
            @Override
            public void click(double d, double e) {
                WorldStorageSource worldStorageSource = EditWorldScreen.this.minecraft.getWorldStorageSource();
                Utils.getOS().openFile(worldStorageSource.getFile(EditWorldScreen.this.worldName, "icon.png").getParentFile());
            }
        });
        this.addButton(new ButtonWidget(5, this.width / 2 - 100, this.height / 4 + 72 + 5, I18n.translate("selectWorld.edit.backup")) {
            @Override
            public void click(double d, double e) {
                WorldStorageSource worldStorageSource = EditWorldScreen.this.minecraft.getWorldStorageSource();
                EditWorldScreen.m_32128473(worldStorageSource, EditWorldScreen.this.worldName);
                EditWorldScreen.this.parent.confirmResult(false, 0);
            }
        });
        this.addButton(new ButtonWidget(6, this.width / 2 - 100, this.height / 4 + 96 + 5, I18n.translate("selectWorld.edit.backupFolder")) {
            @Override
            public void click(double d, double e) {
                WorldStorageSource worldStorageSource = EditWorldScreen.this.minecraft.getWorldStorageSource();
                Path path = worldStorageSource.getBackupDir();

                try {
                    Files.createDirectories(Files.exists(path) ? path.toRealPath() : path);
                } catch (IOException iOException) {
                    throw new RuntimeException(iOException);
                }

                Utils.getOS().openFile(path.toFile());
            }
        });
        this.addButton(
            new ButtonWidget(7, this.width / 2 - 100, this.height / 4 + 120 + 5, I18n.translate("selectWorld.edit.optimize")) {
                @Override
                public void click(double d, double e) {
                    EditWorldScreen.this.minecraft
                        .openScreen(
                            new C_16027341(
                                EditWorldScreen.this,
                                bl -> {
                                    if (bl) {
                                        EditWorldScreen.m_32128473(EditWorldScreen.this.minecraft.getWorldStorageSource(), EditWorldScreen.this.worldName);
                                    }

                                    EditWorldScreen.this.minecraft
                                        .openScreen(
                                            new OptimizeWorldScreen(
                                                EditWorldScreen.this.parent,
                                                EditWorldScreen.this.worldName,
                                                EditWorldScreen.this.minecraft.getWorldStorageSource()
                                            )
                                        );
                                },
                                I18n.translate("optimizeWorld.confirm.title"),
                                I18n.translate("optimizeWorld.confirm.description")
                            )
                        );
                }
            }
        );
        this.f_70498418 = this.addButton(
            new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 144 + 5, 98, 20, I18n.translate("selectWorld.edit.save")) {
                @Override
                public void click(double d, double e) {
                    EditWorldScreen.this.m_48983206();
                }
            }
        );
        this.addButton(new ButtonWidget(1, this.width / 2 + 2, this.height / 4 + 144 + 5, 98, 20, I18n.translate("gui.cancel")) {
            @Override
            public void click(double d, double e) {
                EditWorldScreen.this.parent.confirmResult(false, 0);
            }
        });
        buttonWidget.active = this.minecraft.getWorldStorageSource().getFile(this.worldName, "icon.png").isFile();
        WorldStorageSource worldStorageSource = this.minecraft.getWorldStorageSource();
        WorldData worldData = worldStorageSource.needsConversion(this.worldName);
        String string = worldData == null ? "" : worldData.getName();
        this.searchField = new TextFieldWidget(2, this.textRenderer, this.width / 2 - 100, 53, 200, 20);
        this.searchField.setFocused(true);
        this.searchField.setText(string);
        this.children.add(this.searchField);
    }

    @Override
    public void resize(Minecraft minecraft, int i, int j) {
        String string = this.searchField.getText();
        this.init(minecraft, i, j);
        this.searchField.setText(string);
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
    }

    private void m_48983206() {
        WorldStorageSource worldStorageSource = this.minecraft.getWorldStorageSource();
        worldStorageSource.rename(this.worldName, this.searchField.getText().trim());
        this.parent.confirmResult(true, 0);
    }

    public static void m_32128473(WorldStorageSource worldStorageSource, String string) {
        ToastGui toastGui = Minecraft.getInstance().getToasts();
        long l = 0L;
        IOException iOException = null;

        try {
            l = worldStorageSource.makeBackup(string);
        } catch (IOException iOException2) {
            iOException = iOException2;
        }

        Text text;
        Text text2;
        if (iOException != null) {
            text = new TranslatableText("selectWorld.edit.backupFailed");
            text2 = new LiteralText(iOException.getMessage());
        } else {
            text = new TranslatableText("selectWorld.edit.backupCreated", string);
            text2 = new TranslatableText("selectWorld.edit.backupSize", MathHelper.ceil(l / 1048576.0));
        }

        toastGui.add(new SystemToast(SystemToast.Type.WORLD_BACKUP, text, text2));
    }

    @Override
    public boolean charTyped(char c, int i) {
        if (this.searchField.charTyped(c, i)) {
            this.f_70498418.active = !this.searchField.getText().trim().isEmpty();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (this.searchField.keyPressed(i, j, k)) {
            this.f_70498418.active = !this.searchField.getText().trim().isEmpty();
            return true;
        }

        if (i != 257 && i != 335) {
            return false;
        }

        this.m_48983206();
        return true;
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("selectWorld.edit.title"), this.width / 2, 20, 16777215);
        this.drawString(this.textRenderer, I18n.translate("selectWorld.enterName"), this.width / 2 - 100, 40, 10526880);
        this.searchField.render(i, j, f);
        super.render(i, j, f);
    }
}

