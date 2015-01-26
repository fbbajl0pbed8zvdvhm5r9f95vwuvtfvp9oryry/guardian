package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.TreeMap;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class SnooperScreen extends Screen {
    private final Screen parent;
    private final GameOptions options;
    private final List<String> snooperKeys = Lists.newArrayList();
    private final List<String> snooperValues = Lists.newArrayList();
    private String title;
    private String[] description;
    private SnooperScreen.SnooperListWidget snooperList;
    private ButtonWidget snooperToggleButton;

    public SnooperScreen(Screen screen, GameOptions gameOptions) {
        this.parent = screen;
        this.options = gameOptions;
    }

    @Override
    public void init() {
        this.title = I18n.translate("options.snooper.title");
        String string = I18n.translate("options.snooper.desc");
        List<String> list = Lists.newArrayList();

        for (String string2 : this.textRenderer.split(string, this.width - 30)) {
            list.add(string2);
        }

        this.description = list.toArray(new String[list.size()]);
        this.snooperKeys.clear();
        this.snooperValues.clear();
        this.buttons
            .add(
                this.snooperToggleButton = new ButtonWidget(
                    1, this.width / 2 - 152, this.height - 30, 150, 20, this.options.getAsString(GameOptions.Option.SNOOPER_ENABLED)
                )
            );
        this.buttons.add(new ButtonWidget(2, this.width / 2 + 2, this.height - 30, 150, 20, I18n.translate("gui.done")));
        boolean bl = this.minecraft.getServer() != null && this.minecraft.getServer().getSnooper() != null;

        for (Entry<String, String> entry : new TreeMap<>(this.minecraft.getSnooper().getAll()).entrySet()) {
            this.snooperKeys.add((bl ? "C " : "") + entry.getKey());
            this.snooperValues.add(this.textRenderer.trim(entry.getValue(), this.width - 220));
        }

        if (bl) {
            for (Entry<String, String> entry2 : new TreeMap<>(this.minecraft.getServer().getSnooper().getAll()).entrySet()) {
                this.snooperKeys.add("S " + entry2.getKey());
                this.snooperValues.add(this.textRenderer.trim(entry2.getValue(), this.width - 220));
            }
        }

        this.snooperList = new SnooperScreen.SnooperListWidget();
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.snooperList.handleMouse();
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.active) {
            if (buttonWidget.id == 2) {
                this.options.save();
                this.options.save();
                this.minecraft.openScreen(this.parent);
            }

            if (buttonWidget.id == 1) {
                this.options.set(GameOptions.Option.SNOOPER_ENABLED, 1);
                this.snooperToggleButton.message = this.options.getAsString(GameOptions.Option.SNOOPER_ENABLED);
            }
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.snooperList.render(i, j, f);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 8, 16777215);
        int k = 22;

        for (String string : this.description) {
            this.drawCenteredString(this.textRenderer, string, this.width / 2, k, 8421504);
            k += this.textRenderer.fontHeight;
        }

        super.render(i, j, f);
    }

    @Environment(EnvType.CLIENT)
    class SnooperListWidget extends ListWidget {
        public SnooperListWidget() {
            super(
                SnooperScreen.this.minecraft,
                SnooperScreen.this.width,
                SnooperScreen.this.height,
                80,
                SnooperScreen.this.height - 40,
                SnooperScreen.this.textRenderer.fontHeight + 1
            );
        }

        @Override
        protected int size() {
            return SnooperScreen.this.snooperKeys.size();
        }

        @Override
        protected void entryClicked(int i, boolean bl, int j, int k) {
        }

        @Override
        protected boolean isEntrySelected(int i) {
            return false;
        }

        @Override
        protected void renderBackground() {
        }

        @Override
        protected void renderEntry(int i, int j, int k, int l, int m, int n) {
            SnooperScreen.this.textRenderer.draw(SnooperScreen.this.snooperKeys.get(i), 10, k, 16777215);
            SnooperScreen.this.textRenderer.draw(SnooperScreen.this.snooperValues.get(i), 230, k, 16777215);
        }

        @Override
        protected int getScrollbarPosition() {
            return this.width - 10;
        }
    }
}

