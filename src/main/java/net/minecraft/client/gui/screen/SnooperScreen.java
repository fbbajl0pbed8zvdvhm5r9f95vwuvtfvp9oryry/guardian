package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_397;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.GameOption;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class SnooperScreen extends Screen {
    private final Screen parent;
    private final GameOptions options;
    private final List entryNames = Lists.newArrayList();
    private final List entryValues = Lists.newArrayList();
    private String title;
    private String[] description;
    private class_397 field_1291;
    private ButtonWidget enableButton;

    public SnooperScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.options = var2;
    }

    @Override
    public void init() {
        this.title = I18n.translate("options.snooper.title");
        String var1 = I18n.translate("options.snooper.desc");
        ArrayList var2 = Lists.newArrayList();

        for (String var4 : this.textRenderer.wrapLines(var1, this.width - 30)) {
            var2.add(var4);
        }

        this.description = var2.toArray(new String[var2.size()]);
        this.entryNames.clear();
        this.entryValues.clear();
        this.buttons
            .add(
                this.enableButton = new ButtonWidget(
                    1, this.width / 2 - 152, this.height - 30, 150, 20, this.options.getStringOption(GameOption.SNOOPER_ENABLED)
                )
            );
        this.buttons.add(new ButtonWidget(2, this.width / 2 + 2, this.height - 30, 150, 20, I18n.translate("gui.done")));
        boolean var6 = this.client.getServer() != null && this.client.getServer().getSnooper() != null;

        for (Entry var5 : new TreeMap(this.client.getSnooper().getAllInfo()).entrySet()) {
            this.entryNames.add((var6 ? "C " : "") + (String)var5.getKey());
            this.entryValues.add(this.textRenderer.trimToWidth((String)var5.getValue(), this.width - 220));
        }

        if (var6) {
            for (Entry var9 : new TreeMap(this.client.getServer().getSnooper().getAllInfo()).entrySet()) {
                this.entryNames.add("S " + (String)var9.getKey());
                this.entryValues.add(this.textRenderer.trimToWidth((String)var9.getValue(), this.width - 220));
            }
        }

        this.field_1291 = new class_397(this);
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.field_1291.handleMouse();
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 2) {
                this.options.save();
                this.options.save();
                this.client.setScreen(this.parent);
            }

            if (var1.id == 1) {
                this.options.setOption(GameOption.SNOOPER_ENABLED, 1);
                this.enableButton.message = this.options.getStringOption(GameOption.SNOOPER_ENABLED);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.field_1291.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 8, 16777215);
        int var4 = 22;

        for (String var8 : this.description) {
            this.drawCenteredString(this.textRenderer, var8, this.width / 2, var4, 8421504);
            var4 += this.textRenderer.fontHeight;
        }

        super.render(var1, var2, var3);
    }
}

