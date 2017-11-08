package net.minecraft.server;

import com.google.gson.JsonObject;
import java.util.Date;
import javax.annotation.Nullable;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public class IpBanEntry extends BanEntry<String> {
    public IpBanEntry(String string) {
        this(string, null, null, null, null);
    }

    public IpBanEntry(String string, @Nullable Date date, @Nullable String string2, @Nullable Date date2, @Nullable String string3) {
        super(string, date, string2, date2, string3);
    }

    @Override
    public Text getDisplayName() {
        return new LiteralText(this.getUser());
    }

    public IpBanEntry(JsonObject jsonObject) {
        super(deserialize(jsonObject), jsonObject);
    }

    private static String deserialize(JsonObject jsonObject) {
        return jsonObject.has("ip") ? jsonObject.get("ip").getAsString() : null;
    }

    @Override
    protected void serialize(JsonObject jsonObject) {
        if (this.getUser() != null) {
            jsonObject.addProperty("ip", this.getUser());
            super.serialize(jsonObject);
        }
    }
}

