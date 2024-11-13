package net.minecraft.client.render.item.property.select;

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
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ModelTransformationMode;
import net.minecraft.util.Util;

@Environment(EnvType.CLIENT)
public class LocalTimeProperty implements SelectProperty<String> {
    public static final String DEFAULT_FORMATTED_TIME = "";
    private static final long MILLIS_PER_SECOND = TimeUnit.SECONDS.toMillis(1L);
    private static final Codec<TimeZone> TIME_ZONE_CODEC = Codec.STRING.comapFlatMap(timeZone -> {
        TimeZone timeZone2 = TimeZone.getTimeZone(timeZone);
        return timeZone2.equals(TimeZone.UNKNOWN_ZONE) ? DataResult.error(() -> "Unknown timezone: " + timeZone) : DataResult.success(timeZone2);
    }, TimeZone::getID);
    public static final SelectProperty.Type<LocalTimeProperty, String> TYPE = SelectProperty.Type.create(
        RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Codec.STRING.fieldOf("pattern").forGetter(property -> property.pattern),
                    Codec.STRING.optionalFieldOf("locale", "").forGetter(property -> property.locale),
                    TIME_ZONE_CODEC.optionalFieldOf("time_zone").forGetter(property -> property.timeZone)
                )
                .apply(instance, LocalTimeProperty::create)
        ),
        Codec.STRING
    );
    private final String pattern;
    private final String locale;
    private final Optional<TimeZone> timeZone;
    private final DateFormat dateFormat;
    private long nextUpdateTime;
    private String currentTimeFormatted = "";

    private LocalTimeProperty(String pattern, Optional<TimeZone> timeZone, String locale, DateFormat dateFormat) {
        this.pattern = pattern;
        this.timeZone = timeZone;
        this.locale = locale;
        this.dateFormat = dateFormat;
    }

    public static LocalTimeProperty create(String pattern, String locale, Optional<TimeZone> timeZone) {
        ULocale uLocale = new ULocale(locale);
        Calendar calendar = timeZone.<Calendar>map(timeZonex -> Calendar.getInstance(timeZonex, uLocale)).orElseGet(() -> Calendar.getInstance(uLocale));
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern, uLocale);
        simpleDateFormat.setCalendar(calendar);
        return new LocalTimeProperty(pattern, timeZone, locale, simpleDateFormat);
    }

    @Nullable
    public String getValue(
        ItemStack itemStack, @Nullable ClientWorld clientWorld, @Nullable LivingEntity livingEntity, int i, ModelTransformationMode modelTransformationMode
    ) {
        long l = Util.getMeasuringTimeMs();
        if (l > this.nextUpdateTime) {
            this.currentTimeFormatted = this.formatCurrentTime();
            this.nextUpdateTime = l + MILLIS_PER_SECOND;
        }

        return this.currentTimeFormatted;
    }

    private String formatCurrentTime() {
        return this.dateFormat.format(new Date());
    }

    @Override
    public SelectProperty.Type<LocalTimeProperty, String> getType() {
        return TYPE;
    }
}

