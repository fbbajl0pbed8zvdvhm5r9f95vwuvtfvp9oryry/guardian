package net.minecraft.client;

import java.net.Authenticator;
import java.net.PasswordAuthentication;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class class_1620 extends Authenticator {
    public class_1620(String var1, String var2) {
        this.field_6377 = var1;
        this.field_6378 = var2;
    }

    @Override
    protected PasswordAuthentication getPasswordAuthentication() {
        return new PasswordAuthentication(this.field_6377, this.field_6378.toCharArray());
    }
}

