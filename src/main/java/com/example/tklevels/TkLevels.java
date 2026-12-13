package com.example.tklevels;

import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.slf4j.Logger;

@Mod("tklevels")
public class TkLevels {
    private static final Logger LOGGER = LogUtils.getLogger();

    public TkLevels(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, TkConfig.SPEC);
        NeoForge.EVENT_BUS.register(this);
    }

    public static double multiplierFor(int level) {
        int max = TkConfig.MAX_LEVEL.get();
        double fraction = Math.max(level, 1) / (double) max;
        if (!TkConfig.SCALE_PAST_MAX.get()) {
            fraction = Math.min(fraction, 1.0);
        }
        return Math.pow(fraction, TkConfig.CURVE.get());
    }

    @SubscribeEvent
    public void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!TkConfig.ENABLED.get()) return;

        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) return;

        DamageSource src = event.getSource();
        if (!src.getMsgId().equals(TkConfig.DAMAGE_ID.get())) return;
        if (!(src.getEntity() instanceof ServerPlayer player)) return;

        double mult = multiplierFor(player.experienceLevel);
        float before = event.getAmount();
        event.setAmount((float) (before * mult));

        if (TkConfig.DEBUG.get()) {
            LOGGER.info("[TKLEVELS] level={} mult={} damage {} -> {}",
                    player.experienceLevel, String.format("%.3f", mult), before, event.getAmount());
        }
    }
}
