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
public class C_8068111 extends Screen {
    private static final Option[] f_3683941 = new Option[]{
        Option.NARRATOR, Option.SHOW_SUBTITLES, Option.TEXT_BACKGROUND_OPACITY, Option.TEXT_BACKGROUND, Option.CHAT_OPACITY, Option.AUTO_JUMP
    };
    private final Screen f_0237529;
    private final GameOptions f_8944486;
    private String f_9884148;
    private ButtonWidget f_9079906;

    public C_8068111(Screen screen, GameOptions gameOptions) {
        this.f_0237529 = screen;
        this.f_8944486 = gameOptions;
    }

    @Override
    protected void init() {
        this.f_9884148 = I18n.translate("options.accessibility.title");
        int i = 0;

        for (Option option : f_3683941) {
            int j = this.width / 2 - 155 + i % 2 * 160;
            int k = this.height / 6 + 24 * (i >> 1);
            ButtonWidget buttonWidget = option.createButton(this.minecraft.options, j, k, 150);
            this.addButton(buttonWidget);
            if (option == Option.NARRATOR) {
                this.f_9079906 = buttonWidget;
                buttonWidget.active = NarratorChatListener.INSTANCE.isActive();
            }

            i++;
        }

        this.addButton(new C_0818095(this.width / 2 - 100, this.height / 6 + 144, I18n.translate("gui.done")) {
            @Override
            public void m_9319498() {
                C_8068111.this.minecraft.openScreen(C_8068111.this.f_0237529);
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
        this.drawCenteredString(this.textRenderer, this.f_9884148, this.width / 2, 20, 16777215);
        super.render(i, j, f);
    }

    public void m_7659085() {
        this.f_9079906.setMessage(Option.NARRATOR.m_5005098(this.f_8944486));
    }
}

