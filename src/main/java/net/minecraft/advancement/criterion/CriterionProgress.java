package net.minecraft.advancement.criterion;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSyntaxException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.network.PacketByteBuf;

public class CriterionProgress {
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");
    private final AdvancementProgress advancement;
    private Date obtained = null;

    public CriterionProgress(AdvancementProgress advancementProgress) {
        this.advancement = advancementProgress;
    }

    public boolean isComplete() {
        return this.obtained != null;
    }

    public void add() {
        this.obtained = new Date();
    }

    public void remove() {
        this.obtained = null;
    }

    public Date getDateObtained() {
        return this.obtained;
    }

    @Override
    public String toString() {
        return "CriterionProgress{obtained=" + (this.obtained == null ? "false" : this.obtained) + '}';
    }

    public void serialize(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeBoolean(this.obtained != null);
        if (this.obtained != null) {
            packetByteBuf.writeDate(this.obtained);
        }
    }

    public JsonElement toJson() {
        return this.obtained != null ? new JsonPrimitive(DATE_FORMAT.format(this.obtained)) : JsonNull.INSTANCE;
    }

    public static CriterionProgress deserialize(PacketByteBuf packetByteBuf, AdvancementProgress advancementProgress) {
        CriterionProgress criterionProgress = new CriterionProgress(advancementProgress);
        if (packetByteBuf.readBoolean()) {
            criterionProgress.obtained = packetByteBuf.readDate();
        }

        return criterionProgress;
    }

    public static CriterionProgress fromJson(AdvancementProgress advancementProgress, String string) {
        CriterionProgress criterionProgress = new CriterionProgress(advancementProgress);

        try {
            criterionProgress.obtained = DATE_FORMAT.parse(string);
            return criterionProgress;
        } catch (ParseException parseException) {
            throw new JsonSyntaxException("Invalid datetime: " + string, parseException);
        }
    }
}

