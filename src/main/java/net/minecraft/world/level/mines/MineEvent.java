package net.minecraft.world.level.mines;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;

public interface MineEvent {
    Codec<MineEvent> CODEC = BuiltInRegistries.MINE_EVENT_TYPE.byNameCodec().dispatch(MineEvent::codec, Function.identity());

    void tick(ServerLevel serverLevel);

    void end(ServerLevel serverLevel, boolean bl);

    BlockPos getPosition();

    MineEvent.Status getStatus();

    MapCodec<? extends MineEvent> codec();

    static MapCodec<? extends MineEvent> bootstrap(Registry<MapCodec<? extends MineEvent>> registry) {
        Registry.register(registry, "end_dragon_battle", EndDragonBattle.CODEC);
        Registry.register(registry, "raid", RaidEvent.CODEC);
        return Registry.register(registry, "battle", Battle.CODEC);
    }

    enum Status implements StringRepresentable {
        ACTIVE,
        WON,
        FAILED;

        public static final Codec<MineEvent.Status> CODEC = StringRepresentable.fromEnum(MineEvent.Status::values);

        @Override
        public String getSerializedName() {
            return this.name();
        }
    }
}

