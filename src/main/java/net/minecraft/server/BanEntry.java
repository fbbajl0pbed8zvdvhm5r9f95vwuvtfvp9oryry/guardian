package net.minecraft.server;

import com.google.gson.JsonObject;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public abstract class BanEntry extends ServerConfigEntry {
    public static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");
    protected final Date creationDate;
    protected final String source;
    protected final Date expiryDate;
    protected final String reason;

    public BanEntry(Object var1, Date var2, String var3, Date var4, String var5) {
        super(var1);
        this.creationDate = var2 == null ? new Date() : var2;
        this.source = var3 == null ? "(Unknown)" : var3;
        this.expiryDate = var4;
        this.reason = var5 == null ? "Banned by an operator." : var5;
    }

    protected BanEntry(Object var1, JsonObject var2) {
        super(var1, var2);

        Date var3;
        try {
            var3 = var2.has("created") ? DATE_FORMAT.parse(var2.get("created").getAsString()) : new Date();
        } catch (ParseException var7) {
            var3 = new Date();
        }

        this.creationDate = var3;
        this.source = var2.has("source") ? var2.get("source").getAsString() : "(Unknown)";

        Date var4;
        try {
            var4 = var2.has("expires") ? DATE_FORMAT.parse(var2.get("expires").getAsString()) : null;
        } catch (ParseException var6) {
            var4 = null;
        }

        this.expiryDate = var4;
        this.reason = var2.has("reason") ? var2.get("reason").getAsString() : "Banned by an operator.";
    }

    public Date getExpiryDate() {
        return this.expiryDate;
    }

    public String getReason() {
        return this.reason;
    }

    @Override
    boolean isInvalid() {
        return this.expiryDate == null ? false : this.expiryDate.before(new Date());
    }

    @Override
    protected void serialize(JsonObject var1) {
        var1.addProperty("created", DATE_FORMAT.format(this.creationDate));
        var1.addProperty("source", this.source);
        var1.addProperty("expires", this.expiryDate == null ? "forever" : DATE_FORMAT.format(this.expiryDate));
        var1.addProperty("reason", this.reason);
    }
}

