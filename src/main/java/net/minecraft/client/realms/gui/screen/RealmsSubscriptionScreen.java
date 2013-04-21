package net.minecraft.client.realms.gui.screen;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.client.realms.dto.RealmsSubscriptionValueObject;
import net.minecraft.locale.Language;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class RealmsSubscriptionScreen extends Screen {
    private final Screen parent;
    private final RealmsServer server;
    private final int extendSubscriptionButtonId = 0;
    private final int cancelButtonId = 1;
    private int daysLeft;
    private String startDate;

    public RealmsSubscriptionScreen(Screen var1, RealmsServer var2) {
        this.parent = var1;
        this.server = var2;
    }

    @Override
    public void tick() {
    }

    @Override
    public void init() {
        this.init(this.server.id);
        Language var1 = Language.getInstance();
        Keyboard.enableRepeatEvents(true);
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 120 + 12, var1.translate("gui.cancel")));
    }

    private void init(long var1) {
        RealmsClient var3 = new RealmsClient(this.minecraft.getSession());

        try {
            RealmsSubscriptionValueObject var4 = var3.executeSubscriptions(var1);
            this.daysLeft = var4.daysLeft;
            this.startDate = this.getDateAsString(var4.startDate);
        } catch (RealmsException var5) {
        } catch (IOException var6) {
        }
    }

    private String getDateAsString(long var1) {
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
                this.minecraft.openScreen(this.parent);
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
        Language var4 = Language.getInstance();
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, var4.translate("mco.configure.world.subscription.title"), this.width / 2, 17, 16777215);
        this.drawString(this.textRenderer, var4.translate("mco.configure.world.subscription.start"), this.width / 2 - 100, 53, 10526880);
        this.drawString(this.textRenderer, this.startDate, this.width / 2 - 100, 66, 16777215);
        this.drawString(this.textRenderer, var4.translate("mco.configure.world.subscription.daysleft"), this.width / 2 - 100, 85, 10526880);
        this.drawString(this.textRenderer, String.valueOf(this.daysLeft), this.width / 2 - 100, 98, 16777215);
        super.render(var1, var2, var3);
    }
}

