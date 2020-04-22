package net.minecraft;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.debug.NameGenerator;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Position;

@Environment(EnvType.CLIENT)
public class class_4703$class_5243 {
    public final UUID field_24322;
    public final int field_24323;
    public final Position field_24324;
    @Nullable
    public final Path field_24325;
    @Nullable
    public final BlockPos field_24326;
    @Nullable
    public final BlockPos field_24327;
    public final int field_24328;
    public final List<String> field_24329 = Lists.newArrayList();
    public final Set<BlockPos> field_24330 = Sets.newHashSet();

    public class_4703$class_5243(UUID uUID, int i, Position position, Path path, BlockPos blockPos, BlockPos blockPos2, int j) {
        this.field_24322 = uUID;
        this.field_24323 = i;
        this.field_24324 = position;
        this.field_24325 = path;
        this.field_24326 = blockPos;
        this.field_24327 = blockPos2;
        this.field_24328 = j;
    }

    public boolean method_27649(BlockPos blockPos) {
        return this.field_24326 != null && this.field_24326.equals(blockPos);
    }

    public UUID method_27648() {
        return this.field_24322;
    }

    public String method_27650() {
        return NameGenerator.name(this.field_24322);
    }

    @Override
    public String toString() {
        return this.method_27650();
    }

    public boolean method_27651() {
        return this.field_24327 != null;
    }
}

