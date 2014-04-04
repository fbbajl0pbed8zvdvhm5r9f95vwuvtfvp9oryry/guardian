package net.minecraft.client;

import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.net.URI;
import java.text.DateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5044;
import net.minecraft.class_5047;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Session;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class class_5002 extends Screen {
    private static final Logger field_22552 = LogManager.getLogger();
    private static final Identifier field_22553 = new Identifier("textures/gui/widgets.png");
    private final class_5009 field_22554;
    private final long field_22555;
    private final boolean field_22556;
    private List field_22557 = Collections.emptyList();
    private String field_22558 = null;
    private class_5004 field_22559;
    private int field_22560 = -1;
    private ButtonWidget field_22561;
    private ButtonWidget field_22562;

    public class_5002(class_5009 var1, long var2, boolean var4) {
        this.field_22554 = var1;
        this.field_22555 = var2;
        this.field_22556 = var4;
    }

    @Override
    public void method_21947() {
        Keyboard.enableRepeatEvents(true);
        this.field_22537.clear();
        this.field_22559 = new class_5004(this);
        class_5047.field_22791.submit(new class_5003(this));
        this.method_21980();
    }

    private void method_21974() {
        if (this.field_22557.size() > 1) {
            for (int var1 = 0; var1 < this.field_22557.size() - 1; var1++) {
                class_5065 var2 = (class_5065)this.field_22557.get(var1);
                class_5065 var3 = (class_5065)this.field_22557.get(var1 + 1);
                if (!var2.field_22845.isEmpty() && !var3.field_22845.isEmpty()) {
                    for (String var5 : var2.field_22845.keySet()) {
                        if (var3.field_22845.containsKey(var5)) {
                            if (!((String)var2.field_22845.get(var5)).equals(var3.field_22845.get(var5))) {
                                var2.field_22846.put(var5, var2.field_22845.get(var5));
                            }
                        } else {
                            var2.field_22846.put(var5, var2.field_22845.get(var5));
                        }
                    }
                }
            }
        }
    }

    private void method_21980() {
        this.field_22537
            .add(this.field_22561 = new ButtonWidget(2, this.field_22535 / 2 + 6, this.field_22536 - 52, 153, 20, I18n.translate("mco.backup.button.download")));
        this.field_22537
            .add(
                this.field_22562 = new ButtonWidget(1, this.field_22535 / 2 - 154, this.field_22536 - 52, 153, 20, I18n.translate("mco.backup.button.restore"))
            );
        this.field_22537.add(new ButtonWidget(0, this.field_22535 / 2 - 74, this.field_22536 - 52 + 25, 153, 20, I18n.translate("gui.back")));
        this.field_22562.field_22511 = !this.field_22556;
    }

    @Override
    public void method_21936() {
        super.method_21936();
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 1) {
                this.method_21981();
            } else if (var1.id == 0) {
                this.field_22534.setScreen(this.field_22554);
            } else if (var1.id == 2) {
                this.method_21982();
            } else {
                this.field_22559.method_22064(var1);
            }
        }
    }

    @Override
    protected void method_21924(char var1, int var2) {
        if (var2 == 1) {
            this.field_22534.setScreen(this.field_22554);
        }
    }

    private void method_21981() {
        if (this.field_22560 >= 0 && this.field_22560 < this.field_22557.size()) {
            Date var1 = ((class_5065)this.field_22557.get(this.field_22560)).field_22843;
            String var2 = DateFormat.getDateTimeInstance(3, 3).format(var1);
            String var3 = this.method_21962(System.currentTimeMillis() - var1.getTime());
            String var4 = I18n.translate("mco.configure.world.restore.question.line1", var2, var3);
            String var5 = I18n.translate("mco.configure.world.restore.question.line2");
            this.field_22534.setScreen(new class_5017(this, class_5018.WARNING, var4, var5, 1));
        }
    }

    private void method_21982() {
        String var1 = I18n.translate("mco.configure.world.restore.download.question.line1");
        String var2 = I18n.translate("mco.configure.world.restore.download.question.line2");
        this.field_22534.setScreen(new class_5017(this, class_5018.INFO, var1, var2, 2));
    }

    private void method_21983() {
        Session var1 = this.field_22534.getSession();
        class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.6-pre2", MinecraftClient.getInstance().getNetworkProxy());

        try {
            String var3 = var2.method_22289(this.field_22555);
            Clipboard var4 = Toolkit.getDefaultToolkit().getSystemClipboard();
            var4.setContents(new StringSelection(var3), null);
            this.method_21963(var3);
            this.field_22534.setScreen(this);
        } catch (class_5084 var5) {
            field_22552.error("Couldn't download world data");
            this.field_22534.setScreen(new class_5044(var5, this));
        }
    }

    private void method_21963(String var1) {
        try {
            URI var2 = new URI(var1);
            Class var3 = Class.forName("java.awt.Desktop");
            Object var4 = var3.getMethod("getDesktop").invoke(null);
            var3.getMethod("browse", URI.class).invoke(var4, var2);
        } catch (Throwable var5) {
            field_22552.error("Couldn't open link");
        }
    }

    @Override
    public void method_22355(boolean var1, int var2) {
        if (var1 && var2 == 1) {
            this.method_21984();
        } else if (var1 && var2 == 2) {
            this.method_21983();
        } else {
            this.field_22534.setScreen(this);
        }
    }

    private void method_21984() {
        class_5065 var1 = (class_5065)this.field_22557.get(this.field_22560);
        class_5005 var2 = new class_5005(this, var1, null);
        class_5019 var3 = new class_5019(this.field_22534, this.field_22554, var2);
        var3.method_22044();
        this.field_22534.setScreen(var3);
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.field_22558 = null;
        this.method_21946();
        this.field_22559.method_22059(var1, var2, var3);
        this.method_21881(this.field_22540, I18n.translate("mco.backup.title"), this.field_22535 / 2, 20, 16777215);
        super.method_21925(var1, var2, var3);
        if (this.field_22558 != null) {
            this.method_21965(this.field_22558, var1, var2);
        }
    }

    private String method_21962(Long var1) {
        if (var1 < 0L) {
            return "right now";
        } else {
            long var2 = var1 / 1000L;
            if (var2 < 60L) {
                return (var2 == 1L ? "1 second" : var2 + " seconds") + " ago";
            } else if (var2 < 3600L) {
                long var7 = var2 / 60L;
                return (var7 == 1L ? "1 minute" : var7 + " minutes") + " ago";
            } else if (var2 < 86400L) {
                long var6 = var2 / 3600L;
                return (var6 == 1L ? "1 hour" : var6 + " hours") + " ago";
            } else {
                long var4 = var2 / 86400L;
                return (var4 == 1L ? "1 day" : var4 + " days") + " ago";
            }
        }
    }

    protected void method_21965(String var1, int var2, int var3) {
        if (var1 != null) {
            int var4 = var2 + 12;
            int var5 = var3 - 12;
            int var6 = this.field_22540.getStringWidth(var1);
            this.method_21879(var4 - 3, var5 - 3, var4 + var6 + 3, var5 + 8 + 3, -1073741824, -1073741824);
            this.field_22540.method_956(var1, var4, var5, -1);
        }
    }
}

