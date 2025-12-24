package oas.work.extended_time;

import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;

import java.time.LocalTime;

@EventBusSubscriber
public class TimeManager {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static double targetDayDurationInMinutes = -1;
    private static double timeAccumulator = 0; // Accumulateur pour fluidité
    private static long lastDayCount = -1;
    private static long realTimeStartOfDay = 0;

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        double savedMinutes = TimeConfig.load();
        targetDayDurationInMinutes = savedMinutes;
        
        if (targetDayDurationInMinutes > 0) {
            ServerLevel level = event.getServer().overworld();
            if (level != null) {
                level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, event.getServer());
            }
            LOGGER.info("[ExtendedTime] Config loaded: {} minutes.", targetDayDurationInMinutes);
        }
    }

    // Synchronisation avec l'heure réelle du PC (Server-Side)
    public static void syncWithRealTime(ServerLevel level) {
        // On force 24h (1440 min)
        setDuration(1440.0, level);

        LocalTime now = LocalTime.now();
        int secondsSinceMidnight = now.toSecondOfDay();
        double ticksPerSecond = 24000.0 / 86400.0;
        
        // Calcul des ticks bruts
        double rawTicks = secondsSinceMidnight * ticksPerSecond;
        
        // Offset Minecraft : Minuit = 18000 ticks (donc -6000)
        long mcTime = (long) (rawTicks - 6000);
        if (mcTime < 0) mcTime += 24000;

        level.setDayTime(mcTime);
        LOGGER.info("[ExtendedTime] SYNCED: Real time is {}. Set MC time to {} ticks.", now, mcTime);
    }

    public static void setDuration(double minutes, ServerLevel level) {
        targetDayDurationInMinutes = minutes;
        TimeConfig.save(minutes);

        GameRules rules = level.getGameRules();
        if (targetDayDurationInMinutes > 0) {
            rules.getRule(GameRules.RULE_DAYLIGHT).set(false, level.getServer());
            lastDayCount = level.getDayTime() / 24000L;
            realTimeStartOfDay = System.currentTimeMillis();
            LOGGER.info("[ExtendedTime] ENABLED: {} minutes.", minutes);
        } else {
            rules.getRule(GameRules.RULE_DAYLIGHT).set(true, level.getServer());
            LOGGER.info("[ExtendedTime] DISABLED (Vanilla).");
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (targetDayDurationInMinutes <= 0) return;

        ServerLevel level = event.getServer().overworld();
        if (level == null) return;

        // Force la Gamerule à FALSE
        GameRules rules = level.getGameRules();
        if (rules.getBoolean(GameRules.RULE_DAYLIGHT)) {
            rules.getRule(GameRules.RULE_DAYLIGHT).set(false, event.getServer());
        }

        // Calcul de l'incrément
        double totalTicksForOneDay = targetDayDurationInMinutes * 60 * 20;
        double increment = 24000.0 / totalTicksForOneDay;

        timeAccumulator += increment;

        // Application tick par tick (Smooth Server)
        if (timeAccumulator >= 1.0) {
            long timeToAdd = (long) timeAccumulator;
            level.setDayTime(level.getDayTime() + timeToAdd);
            timeAccumulator -= timeToAdd;
        }

        // Logger Debug
        long currentDayCount = level.getDayTime() / 24000L;
        if (currentDayCount > lastDayCount) {
            long now = System.currentTimeMillis();
            long durationMs = now - realTimeStartOfDay;
            LOGGER.info("[ExtendedTime] Day Finished. Real duration: {} minutes.", String.format("%.2f", durationMs / 60000.0));
            lastDayCount = currentDayCount;
            realTimeStartOfDay = now;
        }
    }
}