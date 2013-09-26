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
    private static final AtomicInteger f_07414838 = new AtomicInteger(0);
    private static final Logger LOGGER = LogManager.getLogger();
    private final ScreenWithServerInfo f_72164228;
    private ServerInfoValueObject f_36271201;
    private List templateList = Collections.emptyList();
    private RealmsWorldTemplateScreen__TemplateListWidget f_31196654;
    private int f_36740770 = -1;
    private ButtonWidget f_93116856;

    public RealmsWorldTemplateScreen(ScreenWithServerInfo var1, ServerInfoValueObject var2) {
        this.f_72164228 = var1;
        this.f_36271201 = var2;
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.f_31196654 = new RealmsWorldTemplateScreen__TemplateListWidget(this);
        new RealmsWorldTemplateScreen__96161026(this, "MCO World Creator #" + f_07414838.incrementAndGet()).start();
        this.m_89572549();
    }

    private void m_89572549() {
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 6, this.height - 52, 153, 20, I18n.translate("gui.cancel")));
        this.buttons.add(this.f_93116856 = new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 153, 20, I18n.translate("mco.template.button.select")));
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 1) {
                this.m_66247036();
            } else if (var1.id == 0) {
                this.f_72164228.setServerInfo(null);
                this.minecraft.openScreen(this.f_72164228);
            } else {
                this.f_31196654.buttonClicked(var1);
            }
        }
    }

    private void m_66247036() {
        if (this.f_36740770 >= 0 && this.f_36740770 < this.templateList.size()) {
            this.f_72164228.setServerInfo(this.templateList.get(this.f_36740770));
            this.minecraft.openScreen(this.f_72164228);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.f_31196654.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, I18n.translate("mco.template.title"), this.width / 2, 20, 16777215);
        super.render(var1, var2, var3);
    }
}

