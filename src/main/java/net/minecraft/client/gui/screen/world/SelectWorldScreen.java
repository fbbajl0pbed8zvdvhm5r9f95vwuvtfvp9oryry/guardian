package net.minecraft.client.gui.screen.world;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ConfirmationListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class SelectWorldScreen extends Screen implements ConfirmationListener {
    private static final Logger LOGGER = LogManager.getLogger();
    protected Screen parent;
    protected String title = "Select world";
    private String tooltip;
    private ButtonWidget deleteWorldButton;
    private ButtonWidget playSelectedWorldButton;
    private ButtonWidget renameWorldButton;
    private ButtonWidget recreateWorldButton;
    private WorldSelectionList worldList;

    public SelectWorldScreen(Screen screen) {
        this.parent = screen;
    }

    @Override
    public void init() {
        this.title = I18n.translate("selectWorld.title");
        this.worldList = new WorldSelectionList(this, this.minecraft, this.width, this.height, 32, this.height - 64, 36);
        this.addButtons();
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.worldList.handleMouse();
    }

    public void addButtons() {
        this.buttons
            .add(this.playSelectedWorldButton = new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 150, 20, I18n.translate("selectWorld.select")));
        this.buttons.add(new ButtonWidget(3, this.width / 2 + 4, this.height - 52, 150, 20, I18n.translate("selectWorld.create")));
        this.buttons.add(this.renameWorldButton = new ButtonWidget(4, this.width / 2 - 154, this.height - 28, 72, 20, I18n.translate("selectWorld.edit")));
        this.buttons.add(this.deleteWorldButton = new ButtonWidget(2, this.width / 2 - 76, this.height - 28, 72, 20, I18n.translate("selectWorld.delete")));
        this.buttons.add(this.recreateWorldButton = new ButtonWidget(5, this.width / 2 + 4, this.height - 28, 72, 20, I18n.translate("selectWorld.recreate")));
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 82, this.height - 28, 72, 20, I18n.translate("gui.cancel")));
        this.playSelectedWorldButton.active = false;
        this.deleteWorldButton.active = false;
        this.renameWorldButton.active = false;
        this.recreateWorldButton.active = false;
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.active) {
            WorldSelectionEntry worldSelectionEntry = this.worldList.getSelected();
            if (buttonWidget.id == 2) {
                if (worldSelectionEntry != null) {
                    worldSelectionEntry.delete();
                }
            } else if (buttonWidget.id == 1) {
                if (worldSelectionEntry != null) {
                    worldSelectionEntry.select();
                }
            } else if (buttonWidget.id == 3) {
                this.minecraft.openScreen(new CreateWorldScreen(this));
            } else if (buttonWidget.id == 4) {
                if (worldSelectionEntry != null) {
                    worldSelectionEntry.edit();
                }
            } else if (buttonWidget.id == 0) {
                this.minecraft.openScreen(this.parent);
            } else if (buttonWidget.id == 5 && worldSelectionEntry != null) {
                worldSelectionEntry.recreate();
            }
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.tooltip = null;
        this.worldList.render(i, j, f);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 20, 16777215);
        super.render(i, j, f);
        if (this.tooltip != null) {
            this.renderTooltip(Lists.newArrayList(Splitter.on("\n").split(this.tooltip)), i, j);
        }
    }

    @Override
    protected void mouseClicked(int i, int j, int k) {
        super.mouseClicked(i, j, k);
        this.worldList.mouseClicked(i, j, k);
    }

    @Override
    protected void mouseReleased(int i, int j, int k) {
        super.mouseReleased(i, j, k);
        this.worldList.mouseReleased(i, j, k);
    }

    public void setTooltip(String string) {
        this.tooltip = string;
    }

    public void updateButtons(@Nullable WorldSelectionEntry worldSelectionEntry) {
        boolean bl = worldSelectionEntry != null;
        this.playSelectedWorldButton.active = bl;
        this.deleteWorldButton.active = bl;
        this.renameWorldButton.active = bl;
        this.recreateWorldButton.active = bl;
    }
}

