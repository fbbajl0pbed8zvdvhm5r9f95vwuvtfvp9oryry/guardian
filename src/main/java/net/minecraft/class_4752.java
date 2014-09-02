package net.minecraft;

import java.net.Authenticator;
import java.net.PasswordAuthentication;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class class_4752 extends Authenticator {
    public class_4752(String var1, String var2) {
        this.field_11836 = var1;
        this.field_11837 = var2;
    }

    @Override
    protected PasswordAuthentication getPasswordAuthentication() {
        return new PasswordAuthentication(this.field_11836, this.field_11837.toCharArray());
    }
}

