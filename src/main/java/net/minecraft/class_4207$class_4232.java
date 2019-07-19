package net.minecraft;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Position;

@Environment(EnvType.CLIENT)
public class class_4207$class_4232 {
    public final UUID field_18923;
    public final int field_18924;
    public final String field_19328;
    public final String field_18925;
    public final int field_19329;
    public final Position field_18926;
    public final String field_19372;
    public final Path field_19330;
    public final boolean field_19373;
    public final List<String> field_18927 = Lists.newArrayList();
    public final List<String> field_18928 = Lists.newArrayList();
    public final List<String> field_19374 = Lists.newArrayList();
    public final List<String> field_19375 = Lists.newArrayList();
    public final Set<BlockPos> field_18930 = Sets.newHashSet();

    public class_4207$class_4232(UUID uUID, int i, String string, String string2, int j, Position position, String string3, @Nullable Path path, boolean bl) {
        this.field_18923 = uUID;
        this.field_18924 = i;
        this.field_19328 = string;
        this.field_18925 = string2;
        this.field_19329 = j;
        this.field_18926 = position;
        this.field_19372 = string3;
        this.field_19330 = path;
        this.field_19373 = bl;
    }

    private boolean method_19718(BlockPos blockPos) {
        return this.field_18930.stream().anyMatch(blockPos::equals);
    }

    public UUID method_19716() {
        return this.field_18923;
    }
}

