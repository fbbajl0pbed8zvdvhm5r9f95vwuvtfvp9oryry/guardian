package net.minecraft.server;

import com.google.gson.JsonObject;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.annotation.Nullable;
import net.minecraft.text.Text;

public abstract class BanEntry<T> extends StoredUserEntry<T> {
    public static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");
    protected final Date startDate;
    protected final String source;
    protected final Date expirationDate;
    protected final String reason;

    public BanEntry(T object, @Nullable Date date, @Nullable String string, @Nullable Date date2, @Nullable String string2) {
        super(object);
        this.startDate = date == null ? new Date() : date;
        this.source = string == null ? "(Unknown)" : string;
        this.expirationDate = date2;
        this.reason = string2 == null ? "Banned by an operator." : string2;
    }

    protected BanEntry(T object, JsonObject jsonObject) {
        super(object, jsonObject);

        Date date;
        try {
            date = jsonObject.has("created") ? DATE_FORMAT.parse(jsonObject.get("created").getAsString()) : new Date();
        } catch (ParseException parseException) {
            date = new Date();
        }

        this.startDate = date;
        this.source = jsonObject.has("source") ? jsonObject.get("source").getAsString() : "(Unknown)";

        Date date3;
        try {
            date3 = jsonObject.has("expires") ? DATE_FORMAT.parse(jsonObject.get("expires").getAsString()) : null;
        } catch (ParseException parseException2) {
            date3 = null;
        }

        this.expirationDate = date3;
        this.reason = jsonObject.has("reason") ? jsonObject.get("reason").getAsString() : "Banned by an operator.";
    }

    public String getSource() {
        return this.source;
    }

    public Date getExpirationDate() {
        return this.expirationDate;
    }

    public String getReason() {
        return this.reason;
    }

    public abstract Text getDisplayName();

    @Override
    boolean hasExpired() {
        return this.expirationDate == null ? false : this.expirationDate.before(new Date());
    }

    @Override
    protected void serialize(JsonObject jsonObject) {
        jsonObject.addProperty("created", DATE_FORMAT.format(this.startDate));
        jsonObject.addProperty("source", this.source);
        jsonObject.addProperty("expires", this.expirationDate == null ? "forever" : DATE_FORMAT.format(this.expirationDate));
        jsonObject.addProperty("reason", this.reason);
    }
}

