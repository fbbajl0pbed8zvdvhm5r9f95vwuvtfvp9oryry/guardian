package net.minecraft.client.gui.screen.world;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.unmapped.C_01559903;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class SelectWorldScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final Screen parent;
    protected String title = "Select world";
    private String tooltip;
    private C_01559903 deleteWorldButton;
    private C_01559903 playSelectedWorldButton;
    private C_01559903 renameWorldButton;
    private C_01559903 recreateWorldButton;
    protected TextFieldWidget f_33034138;
    private WorldSelectionList worldList;

    public SelectWorldScreen(Screen screen) {
        this.parent = screen;
    }

    @Override
    public boolean mouseScrolled(double d, double e, double f) {
        return super.mouseScrolled(d, e, f);
    }

    @Override
    public void tick() {
        this.f_33034138.tick();
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.title = I18n.translate("selectWorld.title");
        this.f_33034138 = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 22, 200, 20, this.f_33034138);
        this.f_33034138.setResponder(string -> this.worldList.load(() -> string, false));
        this.worldList = new WorldSelectionList(
            this, this.minecraft, this.width, this.height, 48, this.height - 64, 36, () -> this.f_33034138.getText(), this.worldList
        );
        this.children.add(this.f_33034138);
        this.children.add(this.worldList);
        this.playSelectedWorldButton = this.addButton(new C_01559903(this.width / 2 - 154, this.height - 52, 150, 20, I18n.translate("selectWorld.select")) {
            @Override
            public void m_83430595() {
                WorldSelectionEntry worldSelectionEntry = SelectWorldScreen.this.worldList.getSelected();
                if (worldSelectionEntry != null) {
                    worldSelectionEntry.select();
                }
            }
        });
        this.addButton(new C_01559903(this.width / 2 + 4, this.height - 52, 150, 20, I18n.translate("selectWorld.create")) {
            @Override
            public void m_83430595() {
                SelectWorldScreen.this.minecraft.openScreen(new CreateWorldScreen(SelectWorldScreen.this));
            }
        });
        this.renameWorldButton = this.addButton(new C_01559903(this.width / 2 - 154, this.height - 28, 72, 20, I18n.translate("selectWorld.edit")) {
            @Override
            public void m_83430595() {
                WorldSelectionEntry worldSelectionEntry = SelectWorldScreen.this.worldList.getSelected();
                if (worldSelectionEntry != null) {
                    worldSelectionEntry.edit();
                }
            }
        });
        this.deleteWorldButton = this.addButton(new C_01559903(this.width / 2 - 76, this.height - 28, 72, 20, I18n.translate("selectWorld.delete")) {
            @Override
            public void m_83430595() {
                WorldSelectionEntry worldSelectionEntry = SelectWorldScreen.this.worldList.getSelected();
                if (worldSelectionEntry != null) {
                    worldSelectionEntry.delete();
                }
            }
        });
        this.recreateWorldButton = this.addButton(new C_01559903(this.width / 2 + 4, this.height - 28, 72, 20, I18n.translate("selectWorld.recreate")) {
            @Override
            public void m_83430595() {
                WorldSelectionEntry worldSelectionEntry = SelectWorldScreen.this.worldList.getSelected();
                if (worldSelectionEntry != null) {
                    worldSelectionEntry.recreate();
                }
            }
        });
        this.addButton(new C_01559903(this.width / 2 + 82, this.height - 28, 72, 20, I18n.translate("gui.cancel")) {
            @Override
            public void m_83430595() {
                SelectWorldScreen.this.minecraft.openScreen(SelectWorldScreen.this.parent);
            }
        });
        this.playSelectedWorldButton.active = false;
        this.deleteWorldButton.active = false;
        this.renameWorldButton.active = false;
        this.recreateWorldButton.active = false;
        this.m_79018430(this.f_33034138);
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        return super.keyPressed(i, j, k) ? true : this.f_33034138.keyPressed(i, j, k);
    }

    @Override
    public boolean charTyped(char c, int i) {
        return this.f_33034138.charTyped(c, i);
    }

    @Override
    public void render(int i, int j, float f) {
        this.tooltip = null;
        this.worldList.render(i, j, f);
        this.f_33034138.render(i, j, f);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 8, 16777215);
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
            this.worldList.getChildren().forEach(WorldSelectionEntry::close);
        }
    }
}

