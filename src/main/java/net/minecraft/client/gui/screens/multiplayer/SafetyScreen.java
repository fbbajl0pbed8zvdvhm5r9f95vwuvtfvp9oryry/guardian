package net.minecraft.client.gui.screens.multiplayer;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;

@Environment(EnvType.CLIENT)
public class SafetyScreen extends Screen {
    private final Screen previous;
    private final Component title;
    private final Component content;
    private final Component check;
    private final Component proceed;
    private final Component back;
    private Checkbox stopShowing;
    private final List<String> lines;

    public SafetyScreen(Screen screen) {
        super(NarratorChatListener.NO_TITLE);
        this.title = (new TranslatableComponent("multiplayerWarning.header", new Object[0])).withStyle(ChatFormatting.BOLD);
        this.content = new TranslatableComponent("multiplayerWarning.message", new Object[0]);
        this.check = new TranslatableComponent("multiplayerWarning.check", new Object[0]);
        this.proceed = new TranslatableComponent("gui.proceed", new Object[0]);
        this.back = new TranslatableComponent("gui.back", new Object[0]);
        this.lines = Lists.newArrayList();
        this.previous = screen;
    }

    protected void init() {
        super.init();
        this.lines.clear();
        this.lines.addAll(this.font.split(this.content.getColoredString(), this.width - 50));
        int var10000 = this.lines.size() + 1;
        this.font.getClass();
        int i = var10000 * 9;
        this.addButton(new Button(this.width / 2 - 155, 100 + i, 150, 20, this.proceed.getColoredString(), (button) -> {
            if (this.stopShowing.selected()) {
                this.minecraft.options.skipMultiplayerWarning = true;
                this.minecraft.options.save();
            }

            this.minecraft.setScreen(new JoinMultiplayerScreen(this.previous));
        }));
        this.addButton(new Button(this.width / 2 - 155 + 160, 100 + i, 150, 20, this.back.getColoredString(), (button) -> {
            this.minecraft.setScreen(this.previous);
        }));
        this.stopShowing = new Checkbox(this.width / 2 - 155 + 80, 76 + i, 150, 20, this.check.getColoredString(), false);
        this.addButton(this.stopShowing);
    }

    public String getNarrationMessage() {
        return this.title.getString() + "\n" + this.content.getString();
    }

    public void render(int i, int j, float f) {
        this.renderDirtBackground(0);
        this.drawCenteredString(this.font, this.title.getColoredString(), this.width / 2, 30, 16777215);
        int k = 70;

        for(Iterator var5 = this.lines.iterator(); var5.hasNext(); k += 9) {
            String string = (String)var5.next();
            this.drawCenteredString(this.font, string, this.width / 2, k, 16777215);
            this.font.getClass();
        }

        super.render(i, j, f);
    }
}

