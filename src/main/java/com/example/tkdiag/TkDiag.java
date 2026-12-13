package com.example.tkdiag;

import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.slf4j.Logger;

import java.util.Set;

@Mod("tkdiag")
public class TkDiag {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Set<String> NOISE = Set.of("onFire", "inFire", "lava", "drown", "inWall", "starve");

    public TkDiag(IEventBus modBus) {
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) return;
        if (target instanceof Player) return;

        DamageSource src = event.getSource();
        if (NOISE.contains(src.getMsgId())) return;

        Entity attacker = src.getEntity();
        Entity direct = src.getDirectEntity();

        String line = "[TKDIAG] target=" + name(target)
                + " | amount=" + String.format("%.2f", event.getAmount())
                + " | msgId=" + src.getMsgId()
                + " | attacker=" + name(attacker)
                + " | direct=" + name(direct);

        LOGGER.info(line);
        for (Player p : target.level().players()) {
            p.sendSystemMessage(Component.literal(line));
        }
    }

    private static String name(Entity e) {
        return e == null ? "none" : e.getClass().getName();
    }
}
