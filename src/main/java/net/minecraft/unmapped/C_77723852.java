package net.minecraft.unmapped;

import com.google.common.base.Joiner;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.advancement.criterion.NbtPredicate;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.command.argument.BlockPosArgument;
import net.minecraft.command.argument.Coordinates;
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

public abstract class C_77723852 extends BaseText implements C_38850284 {
    private static final Logger f_87947674 = LogManager.getLogger();
    protected final boolean f_28420764;
    protected final String f_19190636;
    @Nullable
    protected final NbtPathArgument.NbtPath f_59736873;

    @Nullable
    private static NbtPathArgument.NbtPath m_24771055(String string) {
        try {
            return new NbtPathArgument().parse(new StringReader(string));
        } catch (CommandSyntaxException commandSyntaxException) {
            return null;
        }
    }

    public C_77723852(String string, boolean bl) {
        this(string, m_24771055(string), bl);
    }

    protected C_77723852(String string, @Nullable NbtPathArgument.NbtPath nbtPath, boolean bl) {
        this.f_19190636 = string;
        this.f_59736873 = nbtPath;
        this.f_28420764 = bl;
    }

    protected abstract Stream<NbtCompound> m_19640441(CommandSourceStack commandSourceStack) throws CommandSyntaxException;

    @Override
    public String getContent() {
        return "";
    }

    public String m_13463680() {
        return this.f_19190636;
    }

    public boolean m_65782461() {
        return this.f_28420764;
    }

    @Override
    public Text m_26995187(@Nullable CommandSourceStack commandSourceStack, @Nullable Entity entity, int i) throws CommandSyntaxException {
        if (commandSourceStack != null && this.f_59736873 != null) {
            Stream<String> stream = this.m_19640441(commandSourceStack).flatMap(nbtCompound -> {
                try {
                    return this.f_59736873.m_62053170(nbtCompound).stream();
                } catch (CommandSyntaxException commandSyntaxException) {
                    return Stream.empty();
                }
            }).map(NbtElement::asString);
            return this.f_28420764 ? stream.flatMap(string -> {
                try {
                    Text text = Text.Serializer.fromJson(string);
                    return Stream.of(TextUtils.m_58513138(commandSourceStack, text, entity, i));
                } catch (Exception exception) {
                    f_87947674.warn("Failed to parse component: " + string, exception);
                    return Stream.of();
                }
            }).reduce((text, text2) -> text.append(", ").append(text2)).orElse(new LiteralText("")) : new LiteralText(Joiner.on(", ").join(stream.iterator()));
        } else {
            return new LiteralText("");
        }
    }

    public static class C_19214540 extends C_77723852 {
        private final String f_66659166;
        @Nullable
        private final Coordinates f_66282246;

        public C_19214540(String string, boolean bl, String string2) {
            super(string, bl);
            this.f_66659166 = string2;
            this.f_66282246 = this.m_49491894(this.f_66659166);
        }

        @Nullable
        private Coordinates m_49491894(String string) {
            try {
                return BlockPosArgument.blockPos().parse(new StringReader(string));
            } catch (CommandSyntaxException commandSyntaxException) {
                return null;
            }
        }

        private C_19214540(String string, @Nullable NbtPathArgument.NbtPath nbtPath, boolean bl, String string2, @Nullable Coordinates coordinates) {
            super(string, nbtPath, bl);
            this.f_66659166 = string2;
            this.f_66282246 = coordinates;
        }

        @Nullable
        public String m_05535296() {
            return this.f_66659166;
        }

        @Override
        public Text copy() {
            return new C_77723852.C_19214540(this.f_19190636, this.f_59736873, this.f_28420764, this.f_66659166, this.f_66282246);
        }

        @Override
        protected Stream<NbtCompound> m_19640441(CommandSourceStack commandSourceStack) {
            if (this.f_66282246 != null) {
                ServerWorld serverWorld = commandSourceStack.getWorld();
                BlockPos blockPos = this.f_66282246.getBlockPos(commandSourceStack);
                if (serverWorld.isLoaded(blockPos)) {
                    BlockEntity blockEntity = serverWorld.getBlockEntity(blockPos);
                    if (blockEntity != null) {
                        return Stream.of(blockEntity.writeNbt(new NbtCompound()));
                    }
                }
            }

            return Stream.empty();
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (!(object instanceof C_77723852.C_19214540)) {
                return false;
            }

            C_77723852.C_19214540 c_19214540 = (C_77723852.C_19214540)object;
            return Objects.equals(this.f_66659166, c_19214540.f_66659166) && Objects.equals(this.f_19190636, c_19214540.f_19190636) && super.equals(object);
        }

        @Override
        public String toString() {
            return "BlockPosArgument{pos='"
                + this.f_66659166
                + '\''
                + "path='"
                + this.f_19190636
                + '\''
                + ", siblings="
                + this.siblings
                + ", style="
                + this.getStyle()
                + '}';
        }
    }

    public static class C_21689447 extends C_77723852 {
        private final String f_02843569;
        @Nullable
        private final EntitySelector f_12012065;

        public C_21689447(String string, boolean bl, String string2) {
            super(string, bl);
            this.f_02843569 = string2;
            this.f_12012065 = m_27600342(string2);
        }

        @Nullable
        private static EntitySelector m_27600342(String string) {
            try {
                EntitySelectorParser entitySelectorParser = new EntitySelectorParser(new StringReader(string));
                return entitySelectorParser.parse();
            } catch (CommandSyntaxException commandSyntaxException) {
                return null;
            }
        }

        private C_21689447(String string, @Nullable NbtPathArgument.NbtPath nbtPath, boolean bl, String string2, @Nullable EntitySelector entitySelector) {
            super(string, nbtPath, bl);
            this.f_02843569 = string2;
            this.f_12012065 = entitySelector;
        }

        public String m_40376430() {
            return this.f_02843569;
        }

        @Override
        public Text copy() {
            return new C_77723852.C_21689447(this.f_19190636, this.f_59736873, this.f_28420764, this.f_02843569, this.f_12012065);
        }

        @Override
        protected Stream<NbtCompound> m_19640441(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
            if (this.f_12012065 != null) {
                List<? extends Entity> list = this.f_12012065.findEntities(commandSourceStack);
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

            if (!(object instanceof C_77723852.C_21689447)) {
                return false;
            }

            C_77723852.C_21689447 c_21689447 = (C_77723852.C_21689447)object;
            return Objects.equals(this.f_02843569, c_21689447.f_02843569) && Objects.equals(this.f_19190636, c_21689447.f_19190636) && super.equals(object);
        }

        @Override
        public String toString() {
            return "EntityNbtComponent{selector='"
                + this.f_02843569
                + '\''
                + "path='"
                + this.f_19190636
                + '\''
                + ", siblings="
                + this.siblings
                + ", style="
                + this.getStyle()
                + '}';
        }
    }
}

