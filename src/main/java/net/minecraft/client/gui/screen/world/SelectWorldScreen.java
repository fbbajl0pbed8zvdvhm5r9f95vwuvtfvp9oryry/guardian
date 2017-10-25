package net.minecraft.client.gui.screen.world;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class SelectWorldScreen extends Screen {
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
    public GuiEventListener getFocused() {
        return this.worldList;
    }

    @Override
    protected void init() {
        this.title = I18n.translate("selectWorld.title");
        this.worldList = new WorldSelectionList(this, this.minecraft, this.width, this.height, 32, this.height - 64, 36);
        this.addButtons();
    }

    public void addButtons() {
        this.playSelectedWorldButton = this.addButton(
            new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 150, 20, I18n.translate("selectWorld.select")) {
                @Override
                public void click(double d, double e) {
                    WorldSelectionEntry worldSelectionEntry = SelectWorldScreen.this.worldList.getSelected();
                    if (worldSelectionEntry != null) {
                        worldSelectionEntry.select();
                    }
                }
            }
        );
        this.addButton(new ButtonWidget(3, this.width / 2 + 4, this.height - 52, 150, 20, I18n.translate("selectWorld.create")) {
            @Override
            public void click(double d, double e) {
                SelectWorldScreen.this.minecraft.openScreen(new CreateWorldScreen(SelectWorldScreen.this));
            }
        });
        this.renameWorldButton = this.addButton(new ButtonWidget(4, this.width / 2 - 154, this.height - 28, 72, 20, I18n.translate("selectWorld.edit")) {
            @Override
            public void click(double d, double e) {
                WorldSelectionEntry worldSelectionEntry = SelectWorldScreen.this.worldList.getSelected();
                if (worldSelectionEntry != null) {
                    worldSelectionEntry.edit();
                }
            }
        });
        this.deleteWorldButton = this.addButton(new ButtonWidget(2, this.width / 2 - 76, this.height - 28, 72, 20, I18n.translate("selectWorld.delete")) {
            @Override
            public void click(double d, double e) {
                WorldSelectionEntry worldSelectionEntry = SelectWorldScreen.this.worldList.getSelected();
                if (worldSelectionEntry != null) {
                    worldSelectionEntry.delete();
                }
            }
        });
        this.recreateWorldButton = this.addButton(new ButtonWidget(5, this.width / 2 + 4, this.height - 28, 72, 20, I18n.translate("selectWorld.recreate")) {
            @Override
            public void click(double d, double e) {
                WorldSelectionEntry worldSelectionEntry = SelectWorldScreen.this.worldList.getSelected();
                if (worldSelectionEntry != null) {
                    worldSelectionEntry.recreate();
                }
            }
        });
        this.addButton(new ButtonWidget(0, this.width / 2 + 82, this.height - 28, 72, 20, I18n.translate("gui.cancel")) {
            @Override
            public void click(double d, double e) {
                SelectWorldScreen.this.minecraft.openScreen(SelectWorldScreen.this.parent);
            }
        });
        this.playSelectedWorldButton.active = false;
        this.deleteWorldButton.active = false;
        this.renameWorldButton.active = false;
        this.recreateWorldButton.active = false;
        this.children.add(this.worldList);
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

    @Override
    public void removed() {
        if (this.worldList != null) {
            this.worldList.children().forEach(WorldSelectionEntry::close);
        }
    }
}

