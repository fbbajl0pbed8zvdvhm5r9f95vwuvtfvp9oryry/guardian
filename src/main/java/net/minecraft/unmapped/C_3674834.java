package net.minecraft.unmapped;

import com.google.common.base.Joiner;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.advancement.criterion.NbtPredicate;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.command.argument.EntitySelector;
import net.minecraft.command.argument.EntitySelectorParser;
import net.minecraft.command.argument.NbtPathArgument;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.BaseText;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.util.math.BlockPos;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class C_3674834 extends BaseText implements C_4273591 {
    private static final Logger f_4685650 = LogManager.getLogger();
    protected final boolean f_4272984;
    protected final String f_1508312;
    @Nullable
    protected final NbtPathArgument.NbtPath f_3414719;

    @Nullable
    private static NbtPathArgument.NbtPath m_4624629(String string) {
        try {
            return new NbtPathArgument().parse(new StringReader(string));
        } catch (CommandSyntaxException commandSyntaxException) {
            return null;
        }
    }

    public C_3674834(String string, boolean bl) {
        this(string, m_4624629(string), bl);
    }

    protected C_3674834(String string, @Nullable NbtPathArgument.NbtPath nbtPath, boolean bl) {
        this.f_1508312 = string;
        this.f_3414719 = nbtPath;
        this.f_4272984 = bl;
    }

    protected abstract Stream<NbtCompound> m_9605504(CommandSourceStack commandSourceStack) throws CommandSyntaxException;

    @Override
    public String getContent() {
        return "";
    }

    public String m_1080107() {
        return this.f_1508312;
    }

    public boolean m_0414146() {
        return this.f_4272984;
    }

    @Override
    public Text m_9861597(@Nullable CommandSourceStack commandSourceStack, @Nullable Entity entity) throws CommandSyntaxException {
        if (commandSourceStack != null && this.f_3414719 != null) {
            Stream<NbtCompound> stream = this.m_9605504(commandSourceStack);
            List<NbtElement> list = stream.<NbtElement>flatMap(nbtCompound -> {
                try {
                    return this.f_3414719.m_3916673(nbtCompound).stream();
                } catch (CommandSyntaxException commandSyntaxException) {
                    return Stream.empty();
                }
            }).collect(Collectors.toList());
            if (list.size() == 1) {
                String string = list.get(0).asString();
                if (this.f_4272984) {
                    try {
                        Text text = Text.Serializer.fromJson(string);
                        return TextUtils.m_2905418(commandSourceStack, text, entity);
                    } catch (Exception exception) {
                        f_4685650.warn("Failed to parse component: " + string, exception);
                        return new LiteralText(string);
                    }
                } else {
                    return new LiteralText(string);
                }
            } else {
                Stream<String> stream2 = list.stream().map(NbtElement::asString);
                if (this.f_4272984) {
                    Text text2 = new LiteralText("[");
                    stream2.flatMap(string -> {
                        try {
                            Text text = Text.Serializer.fromJson(string);
                            return Stream.of(TextUtils.m_2905418(commandSourceStack, text, entity));
                        } catch (Exception exception) {
                            f_4685650.warn("Failed to parse component: " + string, exception);
                            return Stream.of();
                        }
                    }).reduce((text, text2x) -> text.append(", ").append(text2x)).ifPresent(text2x -> text2x.forEach(text2::append));
                    text2.append("]");
                    return text2;
                } else {
                    return new LiteralText("[" + Joiner.on(", ").join(stream2.iterator()) + "]");
                }
            }
        } else {
            return new LiteralText("");
        }
    }

    public static class C_5489478 extends C_3674834 {
        private final BlockPos f_2095871;

        public C_5489478(String string, boolean bl, BlockPos blockPos) {
            super(string, bl);
            this.f_2095871 = blockPos;
        }

        private C_5489478(String string, @Nullable NbtPathArgument.NbtPath nbtPath, boolean bl, BlockPos blockPos) {
            super(string, nbtPath, bl);
            this.f_2095871 = blockPos;
        }

        public BlockPos m_0265484() {
            return this.f_2095871;
        }

        @Override
        public Text copy() {
            return new C_3674834.C_5489478(this.f_1508312, this.f_3414719, this.f_4272984, this.f_2095871);
        }

        @Override
        protected Stream<NbtCompound> m_9605504(CommandSourceStack commandSourceStack) {
            ServerWorld serverWorld = commandSourceStack.getWorld();
            if (serverWorld.isLoaded(this.f_2095871)) {
                BlockEntity blockEntity = serverWorld.getBlockEntity(this.f_2095871);
                if (blockEntity != null) {
                    return Stream.of(blockEntity.writeNbt(new NbtCompound()));
                }
            }

            return Stream.empty();
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (!(object instanceof C_3674834.C_5489478)) {
                return false;
            }

            C_3674834.C_5489478 c_5489478 = (C_3674834.C_5489478)object;
            return Objects.equals(this.f_2095871, c_5489478.f_2095871) && Objects.equals(this.f_1508312, c_5489478.f_1508312) && super.equals(object);
        }

        @Override
        public String toString() {
            return "BlockPosArgument{blockPos='"
                + this.f_2095871
                + '\''
                + "path='"
                + this.f_1508312
                + '\''
                + ", siblings="
                + this.siblings
                + ", style="
                + this.getStyle()
                + '}';
        }
    }

    public static class C_6192758 extends C_3674834 {
        private final String f_2226133;
        @Nullable
        private final EntitySelector f_3940206;

        public C_6192758(String string, boolean bl, String string2) {
            super(string, bl);
            this.f_2226133 = string2;
            this.f_3940206 = m_7355428(string2);
        }

        @Nullable
        private static EntitySelector m_7355428(String string) {
            try {
                EntitySelectorParser entitySelectorParser = new EntitySelectorParser(new StringReader(string));
                return entitySelectorParser.parse();
            } catch (CommandSyntaxException commandSyntaxException) {
                return null;
            }
        }

        private C_6192758(String string, @Nullable NbtPathArgument.NbtPath nbtPath, boolean bl, String string2, @Nullable EntitySelector entitySelector) {
            super(string, nbtPath, bl);
            this.f_2226133 = string2;
            this.f_3940206 = entitySelector;
        }

        public String m_7003646() {
            return this.f_2226133;
        }

        @Override
        public Text copy() {
            return new C_3674834.C_6192758(this.f_1508312, this.f_3414719, this.f_4272984, this.f_2226133, this.f_3940206);
        }

        @Override
        protected Stream<NbtCompound> m_9605504(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
            if (this.f_3940206 != null) {
                List<? extends Entity> list = this.f_3940206.findEntities(commandSourceStack);
                return list.stream().map(NbtPredicate::getNbtForComparison);
            } else {
                return Stream.empty();
            }
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (!(object instanceof C_3674834.C_6192758)) {
                return false;
            }

            C_3674834.C_6192758 c_6192758 = (C_3674834.C_6192758)object;
            return Objects.equals(this.f_2226133, c_6192758.f_2226133) && Objects.equals(this.f_1508312, c_6192758.f_1508312) && super.equals(object);
        }

        @Override
        public String toString() {
            return "EntityNbtComponent{selector='"
                + this.f_2226133
                + '\''
                + "path='"
                + this.f_1508312
                + '\''
                + ", siblings="
                + this.siblings
                + ", style="
                + this.getStyle()
                + '}';
        }
    }
}

