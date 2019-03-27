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
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_01559903;
import net.minecraft.unmapped.C_16027341;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldData;
import net.minecraft.world.storage.WorldStorageSource;
import org.apache.commons.io.FileUtils;

@Environment(EnvType.CLIENT)
public class EditWorldScreen extends Screen {
    private C_01559903 f_70498418;
    private final ConfirmationListener parent;
    private TextFieldWidget searchField;
    private final String worldName;

    public EditWorldScreen(ConfirmationListener confirmationListener, String string) {
        super(new TranslatableText("selectWorld.edit.title"));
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
        C_01559903 c_01559903 = this.addButton(
            new C_01559903(this.width / 2 - 100, this.height / 4 + 24 + 5, 200, 20, I18n.translate("selectWorld.edit.resetIcon"), c_01559903x -> {
                WorldStorageSource worldStorageSourcex = this.minecraft.getWorldStorageSource();
                FileUtils.deleteQuietly(worldStorageSourcex.getFile(this.worldName, "icon.png"));
                c_01559903x.active = false;
            })
        );
        this.addButton(new C_01559903(this.width / 2 - 100, this.height / 4 + 48 + 5, 200, 20, I18n.translate("selectWorld.edit.openFolder"), c_01559903x -> {
            WorldStorageSource worldStorageSourcex = this.minecraft.getWorldStorageSource();
            Utils.getOS().openFile(worldStorageSourcex.getFile(this.worldName, "icon.png").getParentFile());
        }));
        this.addButton(new C_01559903(this.width / 2 - 100, this.height / 4 + 72 + 5, 200, 20, I18n.translate("selectWorld.edit.backup"), c_01559903x -> {
            WorldStorageSource worldStorageSourcex = this.minecraft.getWorldStorageSource();
            m_32128473(worldStorageSourcex, this.worldName);
            this.parent.confirmResult(false, 0);
        }));
        this.addButton(
            new C_01559903(this.width / 2 - 100, this.height / 4 + 96 + 5, 200, 20, I18n.translate("selectWorld.edit.backupFolder"), c_01559903x -> {
                WorldStorageSource worldStorageSourcex = this.minecraft.getWorldStorageSource();
                Path path = worldStorageSourcex.getBackupDir();

                try {
                    Files.createDirectories(Files.exists(path) ? path.toRealPath() : path);
                } catch (IOException iOException) {
                    throw new RuntimeException(iOException);
                }

                Utils.getOS().openFile(path.toFile());
            })
        );
        this.addButton(
            new C_01559903(
                this.width / 2 - 100,
                this.height / 4 + 120 + 5,
                200,
                20,
                I18n.translate("selectWorld.edit.optimize"),
                c_01559903x -> this.minecraft.openScreen(new C_16027341(this, bl -> {
                    if (bl) {
                        m_32128473(this.minecraft.getWorldStorageSource(), this.worldName);
                    }

                    this.minecraft.openScreen(new OptimizeWorldScreen(this.parent, this.worldName, this.minecraft.getWorldStorageSource()));
                }, new TranslatableText("optimizeWorld.confirm.title"), new TranslatableText("optimizeWorld.confirm.description")))
            )
        );
        this.f_70498418 = this.addButton(
            new C_01559903(this.width / 2 - 100, this.height / 4 + 144 + 5, 98, 20, I18n.translate("selectWorld.edit.save"), c_01559903x -> this.m_48983206())
        );
        this.addButton(
            new C_01559903(
                this.width / 2 + 2, this.height / 4 + 144 + 5, 98, 20, I18n.translate("gui.cancel"), c_01559903x -> this.parent.confirmResult(false, 0)
            )
        );
        c_01559903.active = this.minecraft.getWorldStorageSource().getFile(this.worldName, "icon.png").isFile();
        WorldStorageSource worldStorageSource = this.minecraft.getWorldStorageSource();
        WorldData worldData = worldStorageSource.needsConversion(this.worldName);
        String string = worldData == null ? "" : worldData.getName();
        this.searchField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 53, 200, 20);
        this.searchField.setText(string);
        this.searchField.setResponder(stringx -> this.f_70498418.active = !stringx.trim().isEmpty());
        this.children.add(this.searchField);
        this.m_53778949(this.searchField);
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
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.f_89436361.getFormattedString(), this.width / 2, 20, 16777215);
        this.drawString(this.textRenderer, I18n.translate("selectWorld.enterName"), this.width / 2 - 100, 40, 10526880);
        this.searchField.render(i, j, f);
        super.render(i, j, f);
    }
}

