package net.minecraft.client.realms.gui.screen;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.realms.dto.ServerInfoValueObject;
import net.minecraft.client.resource.language.I18n;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class RealmsWorldTemplateScreen extends Screen {
    private static final AtomicInteger f_6141306 = new AtomicInteger(0);
    private static final Logger LOGGER = LogManager.getLogger();
    private final ScreenWithServerInfo f_7362971;
    private ServerInfoValueObject f_5574412;
    private List templateList = Collections.emptyList();
    private RealmsWorldTemplateScreen__TemplateListWidget f_1152273;
    private int f_3548521 = -1;
    private ButtonWidget f_0968233;

    public RealmsWorldTemplateScreen(ScreenWithServerInfo var1, ServerInfoValueObject var2) {
        this.f_7362971 = var1;
        this.f_5574412 = var2;
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.f_1152273 = new RealmsWorldTemplateScreen__TemplateListWidget(this);
        new RealmsWorldTemplateScreen__5685165(this, "MCO World Creator #" + f_6141306.incrementAndGet()).start();
        this.m_3739624();
    }

    private void m_3739624() {
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 6, this.height - 52, 153, 20, I18n.translate("gui.cancel")));
        this.buttons.add(this.f_0968233 = new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 153, 20, I18n.translate("mco.template.button.select")));
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 1) {
                this.m_3704058();
            } else if (var1.id == 0) {
                this.f_7362971.setServerInfo(null);
                this.minecraft.openScreen(this.f_7362971);
            } else {
                this.f_1152273.buttonClicked(var1);
            }
        }
    }

    private void m_3704058() {
        if (this.f_3548521 >= 0 && this.f_3548521 < this.templateList.size()) {
            this.f_7362971.setServerInfo(this.templateList.get(this.f_3548521));
            this.minecraft.openScreen(this.f_7362971);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.f_1152273.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, I18n.translate("mco.template.title"), this.width / 2, 20, 16777215);
        super.render(var1, var2, var3);
    }
}

