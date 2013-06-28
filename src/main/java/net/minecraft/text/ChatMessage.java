package net.minecraft.text;

import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Formatting;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;

public class ChatMessage {
    private static final Gson gsonBuilder = new GsonBuilder().registerTypeAdapter(ChatMessage.class, new ChatMessageSerializer()).create();
    private Formatting color;
    private Boolean bold;
    private Boolean italic;
    private Boolean underlined;
    private Boolean obfuscated;
    private String text;
    private String translate;
    private List using;

    public ChatMessage() {
    }

    public ChatMessage(ChatMessage var1) {
        this.color = var1.color;
        this.bold = var1.bold;
        this.italic = var1.italic;
        this.underlined = var1.underlined;
        this.obfuscated = var1.obfuscated;
        this.text = var1.text;
        this.translate = var1.translate;
        this.using = var1.using == null ? null : Lists.newArrayList(var1.using);
    }

    public ChatMessage setColor(Formatting var1) {
        if (var1 != null && !var1.isColor()) {
            throw new IllegalArgumentException("Argument is not a valid color!");
        }

        this.color = var1;
        return this;
    }

    public Formatting getColor() {
        return this.color;
    }

    public ChatMessage setBold(Boolean var1) {
        this.bold = var1;
        return this;
    }

    public Boolean isBold() {
        return this.bold;
    }

    public ChatMessage setItalic(Boolean var1) {
        this.italic = var1;
        return this;
    }

    public Boolean isItalic() {
        return this.italic;
    }

    public ChatMessage setUnderlined(Boolean var1) {
        this.underlined = var1;
        return this;
    }

    public Boolean isUnderlined() {
        return this.underlined;
    }

    public ChatMessage setObfuscated(Boolean var1) {
        this.obfuscated = var1;
        return this;
    }

    public Boolean isObfuscated() {
        return this.obfuscated;
    }

    protected String getText() {
        return this.text;
    }

    protected String getTranslate() {
        return this.translate;
    }

    protected List getUsing() {
        return this.using;
    }

    public ChatMessage addUsing(ChatMessage var1) {
        if (this.text != null || this.translate != null) {
            this.using = Lists.newArrayList(new ChatMessage(this), var1);
            this.text = null;
            this.translate = null;
        } else if (this.using != null) {
            this.using.add(var1);
        } else {
            this.using = Lists.newArrayList(var1);
        }

        return this;
    }

    public ChatMessage addText(String var1) {
        if (this.text != null || this.translate != null) {
            this.using = Lists.newArrayList(new ChatMessage(this), createTextMessage(var1));
            this.text = null;
            this.translate = null;
        } else if (this.using != null) {
            this.using.add(createTextMessage(var1));
        } else {
            this.text = var1;
        }

        return this;
    }

    public ChatMessage addTranslate(String var1) {
        if (this.text != null || this.translate != null) {
            this.using = Lists.newArrayList(new ChatMessage(this), createTranslateMessage(var1));
            this.text = null;
            this.translate = null;
        } else if (this.using != null) {
            this.using.add(createTranslateMessage(var1));
        } else {
            this.translate = var1;
        }

        return this;
    }

    public ChatMessage addTranslate(String var1, Object... var2) {
        if (this.text != null || this.translate != null) {
            this.using = Lists.newArrayList(new ChatMessage(this), createTranslateMessage(var1, var2));
            this.text = null;
            this.translate = null;
        } else if (this.using != null) {
            this.using.add(createTranslateMessage(var1, var2));
        } else {
            this.translate = var1;
            this.using = Lists.newArrayList();

            for (Object var6 : var2) {
                if (var6 instanceof ChatMessage) {
                    this.using.add((ChatMessage)var6);
                } else {
                    this.using.add(createTextMessage(var6.toString()));
                }
            }
        }

        return this;
    }

    @Override
    public String toString() {
        return this.toString(false);
    }

    public String toString(boolean var1) {
        return this.toString(var1, null, false, false, false, false);
    }

    public String toString(boolean var1, Formatting var2, boolean var3, boolean var4, boolean var5, boolean var6) {
        StringBuilder var7 = new StringBuilder();
        Formatting var8 = this.color == null ? var2 : this.color;
        boolean var9 = this.bold == null ? var3 : this.bold;
        boolean var10 = this.italic == null ? var4 : this.italic;
        boolean var11 = this.underlined == null ? var5 : this.underlined;
        boolean var12 = this.obfuscated == null ? var6 : this.obfuscated;
        if (this.translate != null) {
            if (var1) {
                buildFormattingString(var7, var8, var9, var10, var11, var12);
            }

            if (this.using != null) {
                String[] var13 = new String[this.using.size()];

                for (int var14 = 0; var14 < this.using.size(); var14++) {
                    var13[var14] = ((ChatMessage)this.using.get(var14)).toString();
                }

                var7.append(CommonI18n.translate(this.translate, var13));
            } else {
                var7.append(CommonI18n.translate(this.translate));
            }
        } else if (this.text != null) {
            if (var1) {
                buildFormattingString(var7, var8, var9, var10, var11, var12);
            }

            var7.append(this.text);
        } else if (this.using != null) {
            for (ChatMessage var16 : this.using) {
                if (var1) {
                    buildFormattingString(var7, var8, var9, var10, var11, var12);
                }

                var7.append(var16.toString());
            }
        }

        return var7.toString();
    }

    private static void buildFormattingString(StringBuilder var0, Formatting var1, boolean var2, boolean var3, boolean var4, boolean var5) {
        if (var1 != null) {
            var0.append(var1);
        } else if (var2 || var3 || var4 || var5) {
            var0.append(Formatting.RESET);
        }

        if (var2) {
            var0.append(Formatting.BOLD);
        }

        if (var3) {
            var0.append(Formatting.ITALIC);
        }

        if (var4) {
            var0.append(Formatting.UNDERLINE);
        }

        if (var5) {
            var0.append(Formatting.OBFUSCATED);
        }
    }

    @Environment(EnvType.CLIENT)
    public static ChatMessage fromJson(String var0) {
        try {
            return gsonBuilder.fromJson(var0, ChatMessage.class);
        } catch (Throwable var4) {
            CrashReport var2 = CrashReport.create(var4, "Deserializing Message");
            CrashReportSection var3 = var2.addElement("Serialized Message");
            var3.add("JSON string", var0);
            throw new CrashException(var2);
        }
    }

    public static ChatMessage createTextMessage(String var0) {
        ChatMessage var1 = new ChatMessage();
        var1.addText(var0);
        return var1;
    }

    public static ChatMessage createTranslateMessage(String var0) {
        ChatMessage var1 = new ChatMessage();
        var1.addTranslate(var0);
        return var1;
    }

    public static ChatMessage createTranslateMessage(String var0, Object... var1) {
        ChatMessage var2 = new ChatMessage();
        var2.addTranslate(var0, var1);
        return var2;
    }

    public String toJson() {
        return gsonBuilder.toJson(this);
    }
}

