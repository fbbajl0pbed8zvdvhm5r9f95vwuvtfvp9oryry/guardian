package net.minecraft.client;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class class_1505 extends Screen {
    private final Screen field_5889;
    private final class_1513 field_5890;
    private final int field_5891 = 0;
    private final int field_5892 = 1;
    private int field_5893;
    private String field_5894;

    public class_1505(Screen var1, class_1513 var2) {
        this.field_5889 = var1;
        this.field_5890 = var2;
    }

    @Override
    public void tick() {
    }

    @Override
    public void init() {
        this.method_5077(this.field_5890.field_5904);
        Keyboard.enableRepeatEvents(true);
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 120 + 12, I18n.method_5933("gui.cancel")));
    }

    private void method_5077(long var1) {
        class_1506 var3 = new class_1506(this.client.getSession());

        try {
            class_1518 var4 = var3.method_5093(var1);
            this.field_5893 = var4.field_5927;
            this.field_5894 = this.method_5078(var4.field_5926);
        } catch (class_1516 var5) {
            MinecraftClient.getInstance().getLogManager().severe(var5.toString());
        } catch (IOException var6) {
            MinecraftClient.getInstance().getLogManager().warn("Realms: could not parse response");
        }
    }

    private String method_5078(long var1) {
        GregorianCalendar var3 = new GregorianCalendar(TimeZone.getDefault());
        var3.setTimeInMillis(var1);
        return SimpleDateFormat.getDateTimeInstance().format(var3.getTime());
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 0) {
                this.client.setScreen(this.field_5889);
            } else if (var1.id == 1) {
            }
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.method_5933("mco.configure.world.subscription.title"), this.width / 2, 17, 16777215);
        this.drawWithShadow(this.textRenderer, I18n.method_5933("mco.configure.world.subscription.start"), this.width / 2 - 100, 53, 10526880);
        this.drawWithShadow(this.textRenderer, this.field_5894, this.width / 2 - 100, 66, 16777215);
        this.drawWithShadow(this.textRenderer, I18n.method_5933("mco.configure.world.subscription.daysleft"), this.width / 2 - 100, 85, 10526880);
        this.drawWithShadow(this.textRenderer, String.valueOf(this.field_5893), this.width / 2 - 100, 98, 16777215);
        super.render(var1, var2, var3);
    }
}

