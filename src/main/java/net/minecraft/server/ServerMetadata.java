package net.minecraft.server;

import net.minecraft.class_2082;
import net.minecraft.class_2085;
import net.minecraft.text.Text;

public class ServerMetadata {
    private Text description;
    private class_2082 field_8848;
    private class_2085 field_8849;
    private String favicon;

    public Text getDescription() {
        return this.description;
    }

    public void setDescription(Text var1) {
        this.description = var1;
    }

    public class_2082 method_8074() {
        return this.field_8848;
    }

    public void method_8072(class_2082 var1) {
        this.field_8848 = var1;
    }

    public class_2085 method_8075() {
        return this.field_8849;
    }

    public void method_8073(class_2085 var1) {
        this.field_8849 = var1;
    }

    public void setFavicon(String var1) {
        this.favicon = var1;
    }

    public String getFavicon() {
        return this.favicon;
    }
}

