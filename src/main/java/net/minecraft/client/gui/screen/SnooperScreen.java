package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.GameOptions__Option;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class SnooperScreen extends Screen {
    private final Screen parent;
    private final GameOptions options;
    private final List snooperKeys = Lists.newArrayList();
    private final List snooperValues = Lists.newArrayList();
    private String title;
    private String[] description;
    private SnooperScreen__SnooperListWidget snooperList;
    private ButtonWidget snooperToggleButton;

    public SnooperScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.options = var2;
    }

    @Override
    public void init() {
        this.title = I18n.translate("options.snooper.title");
        String var1 = I18n.translate("options.snooper.desc");
        ArrayList var2 = Lists.newArrayList();

        for (String var4 : this.textRenderer.split(var1, this.width - 30)) {
            var2.add(var4);
        }

        this.description = var2.toArray(new String[var2.size()]);
        this.snooperKeys.clear();
        this.snooperValues.clear();
        this.buttons
            .add(
                this.snooperToggleButton = new ButtonWidget(
                    1, this.width / 2 - 152, this.height - 30, 150, 20, this.options.getAsString(GameOptions__Option.SNOOPER_ENABLED)
                )
            );
        this.buttons.add(new ButtonWidget(2, this.width / 2 + 2, this.height - 30, 150, 20, I18n.translate("gui.done")));
        boolean var6 = this.minecraft.getServer() != null && this.minecraft.getServer().getSnooper() != null;

        for (Entry var5 : new TreeMap(this.minecraft.getSnooper().getAll()).entrySet()) {
            this.snooperKeys.add((var6 ? "C " : "") + (String)var5.getKey());
            this.snooperValues.add(this.textRenderer.trim((String)var5.getValue(), this.width - 220));
        }

        if (var6) {
            for (Entry var9 : new TreeMap(this.minecraft.getServer().getSnooper().getAll()).entrySet()) {
                this.snooperKeys.add("S " + (String)var9.getKey());
                this.snooperValues.add(this.textRenderer.trim((String)var9.getValue(), this.width - 220));
            }
        }

        this.snooperList = new SnooperScreen__SnooperListWidget(this);
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.snooperList.handleMouse();
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 2) {
                this.options.save();
                this.options.save();
                this.minecraft.openScreen(this.parent);
            }

            if (var1.id == 1) {
                this.options.set(GameOptions__Option.SNOOPER_ENABLED, 1);
                this.snooperToggleButton.message = this.options.getAsString(GameOptions__Option.SNOOPER_ENABLED);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.snooperList.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 8, 16777215);
        int var4 = 22;

        for (String var8 : this.description) {
            this.drawCenteredString(this.textRenderer, var8, this.width / 2, var4, 8421504);
            var4 += this.textRenderer.fontHeight;
        }

        super.render(var1, var2, var3);
    }
}

