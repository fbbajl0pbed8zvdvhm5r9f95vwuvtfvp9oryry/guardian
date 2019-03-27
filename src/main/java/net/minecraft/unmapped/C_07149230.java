package net.minecraft.unmapped;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_07149230<E extends LivingEntity> extends C_87953623<E> {
    private final Set<Pair<C_72847347<?>, C_10635490>> f_26804358;
    private final Set<C_72847347<?>> f_77537848;
    private final C_07149230.C_61213305 f_51271172;
    private final C_07149230.C_49069379 f_01347022;
    private final C_99486433<C_87953623<? super E>> f_68492065 = new C_99486433<>();

    public C_07149230(
        Set<Pair<C_72847347<?>, C_10635490>> set,
        Set<C_72847347<?>> set2,
        C_07149230.C_61213305 c_61213305,
        C_07149230.C_49069379 c_49069379,
        List<Pair<C_87953623<? super E>, Integer>> list
    ) {
        this.f_26804358 = set;
        this.f_77537848 = set2;
        this.f_51271172 = c_61213305;
        this.f_01347022 = c_49069379;
        list.forEach(pair -> this.f_68492065.m_76277077(pair.getFirst(), pair.getSecond()));
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return this.f_26804358;
    }

    @Override
    protected boolean m_37240958(ServerWorld serverWorld, E livingEntity, long l) {
        return this.f_68492065
            .m_38628687()
            .filter(c_87953623 -> c_87953623.m_02292951() == C_87953623.C_23805395.RUNNING)
            .anyMatch(c_87953623 -> c_87953623.m_37240958(serverWorld, livingEntity, l));
    }

    @Override
    protected boolean m_34518382(long l) {
        return false;
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, E livingEntity, long l) {
        this.f_51271172.m_76085140(this.f_68492065);
        this.f_01347022.m_73487076(this.f_68492065, serverWorld, livingEntity, l);
    }

    @Override
    protected void m_10071510(ServerWorld serverWorld, E livingEntity, long l) {
        this.f_68492065
            .m_38628687()
            .filter(c_87953623 -> c_87953623.m_02292951() == C_87953623.C_23805395.RUNNING)
            .forEach(c_87953623 -> c_87953623.m_26808060(serverWorld, livingEntity, l));
    }

    @Override
    protected void m_01223961(ServerWorld serverWorld, E livingEntity, long l) {
        this.f_68492065
            .m_38628687()
            .filter(c_87953623 -> c_87953623.m_02292951() == C_87953623.C_23805395.RUNNING)
            .forEach(c_87953623 -> c_87953623.m_42205324(serverWorld, livingEntity, l));
        this.f_77537848.forEach(livingEntity.m_14073201()::m_23697047);
    }

    @Override
    public String toString() {
        Set<? extends C_87953623<? super E>> set = this.f_68492065
            .m_38628687()
            .filter(c_87953623 -> c_87953623.m_02292951() == C_87953623.C_23805395.RUNNING)
            .collect(Collectors.toSet());
        return "(" + this.getClass().getSimpleName() + "): " + set;
    }

    enum C_49069379 {
        RUN_ONE {
            @Override
            public <E extends LivingEntity> void m_73487076(C_99486433<C_87953623<? super E>> c_99486433, ServerWorld serverWorld, E livingEntity, long l) {
                c_99486433.m_38628687()
                    .filter(c_87953623 -> c_87953623.m_02292951() == C_87953623.C_23805395.STOPPED)
                    .filter(c_87953623 -> c_87953623.m_40767729(serverWorld, livingEntity, l))
                    .findFirst();
            }
        },
        TRY_ALL {
            @Override
            public <E extends LivingEntity> void m_73487076(C_99486433<C_87953623<? super E>> c_99486433, ServerWorld serverWorld, E livingEntity, long l) {
                c_99486433.m_38628687()
                    .filter(c_87953623 -> c_87953623.m_02292951() == C_87953623.C_23805395.STOPPED)
                    .forEach(c_87953623 -> c_87953623.m_40767729(serverWorld, livingEntity, l));
            }
        };

        C_49069379() {
        }

        public abstract <E extends LivingEntity> void m_73487076(C_99486433<C_87953623<? super E>> c_99486433, ServerWorld serverWorld, E livingEntity, long l);
    }

    enum C_61213305 {
        ORDERED(c_99486433 -> {}),
        SHUFFLED(C_99486433::m_11746656);

        private final Consumer<C_99486433<?>> f_34689591;

        C_61213305(Consumer<C_99486433<?>> consumer) {
            this.f_34689591 = consumer;
        }

        public void m_76085140(C_99486433<?> c_99486433) {
            this.f_34689591.accept(c_99486433);
        }
    }
}

