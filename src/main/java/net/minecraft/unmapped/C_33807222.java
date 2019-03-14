package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.Option;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class C_33807222 extends Screen {
    private static final Option[] f_36035301 = new Option[]{
        Option.NARRATOR, Option.SHOW_SUBTITLES, Option.TEXT_BACKGROUND_OPACITY, Option.TEXT_BACKGROUND, Option.CHAT_OPACITY, Option.AUTO_JUMP
    };
    private final Screen f_34567718;
    private final GameOptions f_38770007;
    private String f_98632791;
    private ButtonWidget f_36177372;

    public C_33807222(Screen screen, GameOptions gameOptions) {
        this.f_34567718 = screen;
        this.f_38770007 = gameOptions;
    }

    @Override
    protected void init() {
        this.f_98632791 = I18n.translate("options.accessibility.title");
        int i = 0;

        for (Option option : f_36035301) {
            int j = this.width / 2 - 155 + i % 2 * 160;
            int k = this.height / 6 + 24 * (i >> 1);
            ButtonWidget buttonWidget = option.createButton(this.minecraft.options, j, k, 150);
            this.addButton(buttonWidget);
            if (option == Option.NARRATOR) {
                this.f_36177372 = buttonWidget;
                buttonWidget.active = NarratorChatListener.INSTANCE.isActive();
            }

            i++;
        }

        this.addButton(new C_01559903(this.width / 2 - 100, this.height / 6 + 144, I18n.translate("gui.done")) {
            @Override
            public void m_83430595() {
                C_33807222.this.minecraft.openScreen(C_33807222.this.f_34567718);
            }
        });
    }

    @Override
    public void removed() {
        this.minecraft.options.save();
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.f_98632791, this.width / 2, 20, 16777215);
        super.render(i, j, f);
    }

    public void m_19845886() {
        this.f_36177372.setMessage(Option.NARRATOR.m_98884569(this.f_38770007));
    }
}

