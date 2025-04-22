package net.minecraft.client.resource.waypoint;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public record WaypointStyleAsset(int nearDistance, int farDistance, List<Identifier> sprites, List<Identifier> spriteLocations) {
    public static final int DEFAULT_NEAR_DISTANCE = 128;
    public static final int DEFAULT_FAR_DISTANCE = 332;
    private static final Codec<Integer> DISTANCE_CODEC = Codec.intRange(0, 60000000);
    public static final Codec<WaypointStyleAsset> CODEC = RecordCodecBuilder.<WaypointStyleAsset>create(
            instance -> instance.group(
                    DISTANCE_CODEC.optionalFieldOf("near_distance", 128).forGetter(WaypointStyleAsset::nearDistance),
                    DISTANCE_CODEC.optionalFieldOf("far_distance", 332).forGetter(WaypointStyleAsset::farDistance),
                    Codecs.nonEmptyList(Identifier.CODEC.listOf()).fieldOf("sprites").forGetter(WaypointStyleAsset::sprites)
                )
                .apply(instance, WaypointStyleAsset::new)
        )
        .validate(WaypointStyleAsset::validate);

    public WaypointStyleAsset(int nearDistance, int farDistance, List<Identifier> sprites) {
        this(nearDistance, farDistance, sprites, sprites.stream().map(id -> id.withPrefixedPath("hud/locator_bar_dot/")).toList());
    }

    private DataResult<WaypointStyleAsset> validate() {
        return this.nearDistance >= this.farDistance
            ? DataResult.error(() -> "Far distance (" + this.farDistance + ") cannot be closer or equal to near distance (" + this.nearDistance + ")")
            : DataResult.success(this);
    }

    public Identifier getSpriteForDistance(float distance) {
        if (distance <= this.nearDistance) {
            return this.spriteLocations.getFirst();
        }

        if (distance >= this.farDistance) {
            return this.spriteLocations.getLast();
        }

        int i = MathHelper.lerp((distance - this.nearDistance) / (this.farDistance - this.nearDistance), 0, this.spriteLocations.size());
        return this.spriteLocations.get(i);
    }
}

