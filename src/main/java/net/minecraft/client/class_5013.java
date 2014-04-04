package net.minecraft.client;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
class class_5013 extends class_5020 {
    private final String field_22610;
    private final class_5081 field_22611;
    private final long field_22612;

    public class_5013(class_5012 var1, long var2, String var4, class_5081 var5) {
        this.field_22609 = var1;
        this.field_22612 = var2;
        this.field_22610 = var4;
        this.field_22611 = var5;
    }

    @Override
    public void run() {
        String var1 = I18n.translate("mco.create.world.wait");
        this.method_22053(var1);
        Session var2 = class_5012.method_22033(this.field_22609).getSession();
        class_5058 var3 = new class_5058(var2.getSessionId(), var2.getUsername(), "1.7.6-pre2", MinecraftClient.getInstance().getNetworkProxy());

        try {
            if (this.field_22611 != null) {
                var3.method_22259(this.field_22612, this.field_22610, this.field_22611.field_22898);
            } else {
                var3.method_22259(this.field_22612, this.field_22610, "-1");
            }

            class_5012.method_22036(this.field_22609).setScreen(class_5012.method_22035(this.field_22609));
        } catch (class_5084 var5) {
            class_5012.method_22037().error("Couldn't create world");
            this.method_22051(var5.toString());
        } catch (UnsupportedEncodingException var6) {
            class_5012.method_22037().error("Couldn't create world");
            this.method_22051(var6.getLocalizedMessage());
        } catch (IOException var7) {
            class_5012.method_22037().error("Could not parse response creating world");
            this.method_22051(var7.getLocalizedMessage());
        } catch (Exception var8) {
            class_5012.method_22037().error("Could not create world");
            this.method_22051(var8.getLocalizedMessage());
        }
    }
}

