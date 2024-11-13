package net.minecraft.client.renderer.item.properties.select;

import com.ibm.icu.text.DateFormat;
import com.ibm.icu.text.SimpleDateFormat;
import com.ibm.icu.util.Calendar;
import com.ibm.icu.util.TimeZone;
import com.ibm.icu.util.ULocale;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Date;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public class LocalTime implements SelectItemModelProperty<String> {
    public static final String ROOT_LOCALE = "";
    private static final long UPDATE_INTERVAL_MS = TimeUnit.SECONDS.toMillis(1L);
    private static final Codec<TimeZone> TIME_ZONE_CODEC = Codec.STRING.comapFlatMap(string -> {
        TimeZone timeZone = TimeZone.getTimeZone(string);
        return timeZone.equals(TimeZone.UNKNOWN_ZONE) ? DataResult.error(() -> "Unknown timezone: " + string) : DataResult.success(timeZone);
    }, TimeZone::getID);
    public static final SelectItemModelProperty.Type<LocalTime, String> TYPE = SelectItemModelProperty.Type.create(
        RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Codec.STRING.fieldOf("pattern").forGetter(localTime -> localTime.format),
                    Codec.STRING.optionalFieldOf("locale", "").forGetter(localTime -> localTime.localeId),
                    TIME_ZONE_CODEC.optionalFieldOf("time_zone").forGetter(localTime -> localTime.timeZone)
                )
                .apply(instance, LocalTime::create)
        ),
        Codec.STRING
    );
    private final String format;
    private final String localeId;
    private final Optional<TimeZone> timeZone;
    private final DateFormat parsedFormat;
    private long nextUpdateTimeMs;
    private String lastResult = "";

    private LocalTime(String string, Optional<TimeZone> optional, String string2, DateFormat dateFormat) {
        this.format = string;
        this.timeZone = optional;
        this.localeId = string2;
        this.parsedFormat = dateFormat;
    }

    public static LocalTime create(String string, String string2, Optional<TimeZone> optional) {
        ULocale uLocale = new ULocale(string2);
        Calendar calendar = optional.<Calendar>map(timeZone -> Calendar.getInstance(timeZone, uLocale)).orElseGet(() -> Calendar.getInstance(uLocale));
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(string, uLocale);
        simpleDateFormat.setCalendar(calendar);
        return new LocalTime(string, optional, string2, simpleDateFormat);
    }

    @Nullable
    public String get(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity, int i, ItemDisplayContext itemDisplayContext) {
        long l = Util.getMillis();
        if (l > this.nextUpdateTimeMs) {
            this.lastResult = this.update();
            this.nextUpdateTimeMs = l + UPDATE_INTERVAL_MS;
        }

        return this.lastResult;
    }

    private String update() {
        return this.parsedFormat.format(new Date());
    }

    @Override
    public SelectItemModelProperty.Type<LocalTime, String> type() {
        return TYPE;
    }
}

