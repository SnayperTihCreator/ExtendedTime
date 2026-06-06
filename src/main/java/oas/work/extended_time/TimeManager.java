package oas.work.extended_time;

import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.SleepFinishedTimeEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;

import java.time.LocalTime;

@EventBusSubscriber(modid = ExtendedTimeMod.MODID)
public class TimeManager {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static double targetDayDurationInMinutes = -1;
    private static double timeAccumulator = 0;
    private static long lastDayCount = -1;
    private static long realTimeStartOfDay = 0;
    private static boolean isRealTimeMode = false;

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        TimeConfig.ConfigResult config = TimeConfig.load();
        targetDayDurationInMinutes = config.minutes;
        isRealTimeMode = config.isRealTime;

        if (targetDayDurationInMinutes > 0) {
            ServerLevel level = event.getServer().overworld();
            setDuration(targetDayDurationInMinutes, level, isRealTimeMode);
            LOGGER.info("[ExtendedTime] Config loaded: {} minutes. RealTime: {}", targetDayDurationInMinutes, isRealTimeMode);
        }
    }

    public static void syncWithRealTime(ServerLevel level) {
        isRealTimeMode = true;
        setDuration(1440.0, level, true);

        long mcTime = getRealTimeTicks();
        long currentDay = level.getDayTime() / 24000L;
        long realTimeAbsolute = currentDay * 24000L + mcTime;
        level.setDayTime(realTimeAbsolute);

        lastDayCount = currentDay;
        realTimeStartOfDay = System.currentTimeMillis();
        timeAccumulator = 0;

        LOGGER.info("[ExtendedTime] Synced with real time. RealTimeMode enabled.");
    }

    public static void setDuration(double minutes, ServerLevel level, boolean realTimeMode) {
        targetDayDurationInMinutes = minutes;
        isRealTimeMode = realTimeMode;
        TimeConfig.save(minutes, realTimeMode);

        GameRules rules = level.getGameRules();
        if (targetDayDurationInMinutes > 0) {
            // КРИТИЧЕСКИ ВАЖНО: Оставляем TRUE!
            // Если поставить false, ваниль полностью отключит проверку сна и SleepFinishedTimeEvent не вызывается.
            rules.getRule(GameRules.RULE_DAYLIGHT).set(true, level.getServer());
            // Устанавливаем процент спящих, чтобы один игрок мог пропустить ночь
            rules.getRule(GameRules.RULE_PLAYERS_SLEEPING_PERCENTAGE).set(0, level.getServer());

            lastDayCount = level.getDayTime() / 24000L;
            realTimeStartOfDay = System.currentTimeMillis();
            timeAccumulator = 0;
            LOGGER.info("[ExtendedTime] Enabled: {} minutes per day. RealTime: {}", minutes, realTimeMode);
        } else {
            rules.getRule(GameRules.RULE_DAYLIGHT).set(true, level.getServer());
            rules.getRule(GameRules.RULE_PLAYERS_SLEEPING_PERCENTAGE).set(100, level.getServer());
            isRealTimeMode = false;
            LOGGER.info("[ExtendedTime] Disabled (vanilla day cycle).");
        }
    }

    public static void setDuration(double minutes, ServerLevel level) {
        setDuration(minutes, level, false);
    }

    @SubscribeEvent
    public static void onSleepFinished(SleepFinishedTimeEvent event) {
        LOGGER.info("[ExtendedTime] Sleeping finished.");
        if (targetDayDurationInMinutes <= 0) return;

        ServerLevel level = (ServerLevel) event.getLevel();

        if (isRealTimeMode) {
            // Режим реального времени: не даем пропустить ночь
            long mcTime = getRealTimeTicks();
            long currentDay = level.getDayTime() / 24000L;
            long realTimeAbsolute = currentDay * 24000L + mcTime;

            level.setDayTime(realTimeAbsolute);
            event.setTimeAddition(0); // Отменяем ванильный пропуск ночи

            for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
                player.sendSystemMessage(Component.literal("§c[ExtendedTime] Вы включили режим реального времени! Ночь пропустить нельзя, ждите утра в реальной жизни."));
            }

            lastDayCount = realTimeAbsolute / 24000L;
            realTimeStartOfDay = System.currentTimeMillis();
            timeAccumulator = 0;
            LOGGER.info("[ExtendedTime] Sleep prevented in RealTime mode.");
            return;
        }

        long timeAddition = event.getNewTime();
        long newTime = level.getDayTime() + timeAddition;

        long oldDayCount = level.getDayTime() / 24000L;
        long newDayCount = newTime / 24000L;

        // Если во время сна сменился день, логируем это
        if (newDayCount > oldDayCount) {
            long now = System.currentTimeMillis();
            long realDuration = now - realTimeStartOfDay;
            if (realDuration > 1000) {
                LOGGER.info("[ExtendedTime] Day finished (via sleep). Real duration: {} minutes.",
                        String.format("%.2f", realDuration / 60000.0));
            }
        }

        // Обновляем счетчики мода, чтобы они соответствовали новому времени
        lastDayCount = newDayCount;
        realTimeStartOfDay = System.currentTimeMillis();
        timeAccumulator = 0;

        LOGGER.info("[ExtendedTime] Sleep finished. Vanilla will skip {} ticks. New time: {}.", timeAddition, newTime);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (targetDayDurationInMinutes <= 0) return;

        ServerLevel level = event.getServer().overworld();

        if (isRealTimeMode) {
            // Синхронизация с реальным временем раз в секунду (20 тиков)
            if (level.getGameTime() % 20 == 0) {
                long mcTime = getRealTimeTicks();
                long currentDay = level.getDayTime() / 24000L;
                long realTimeAbsolute = currentDay * 24000L + mcTime;

                if (Math.abs(level.getDayTime() - realTimeAbsolute) > 5) {
                    level.setDayTime(realTimeAbsolute);
                }
            }
            return;
        }

        // Кастомный режим (растянутый день)
        double totalTicksForOneDay = targetDayDurationInMinutes * 60 * 20;
        double increment = 24000.0 / totalTicksForOneDay;

        // Так как RULE_DAYLIGHT = true, ваниль УЖЕ добавил 1.0 тик в tickTime() перед этим событием.
        // Нам нужно, чтобы время увеличилось на increment.
        // Значит, мы должны добавить разницу: (increment - 1.0).
        double change = increment - 1.0;
        timeAccumulator += change;

        if (Math.abs(timeAccumulator) >= 1.0) {
            long timeToAdd = (long) timeAccumulator;
            level.setDayTime(level.getDayTime() + timeToAdd);
            timeAccumulator -= timeToAdd;
        }

        long currentDayCount = level.getDayTime() / 24000L;
        if (currentDayCount > lastDayCount) {
            long now = System.currentTimeMillis();
            long realDuration = now - realTimeStartOfDay;
            if (realDuration > 1000) {
                LOGGER.info("[ExtendedTime] Day finished. Real duration: {} minutes.",
                        String.format("%.2f", realDuration / 60000.0));
            }
            lastDayCount = currentDayCount;
            realTimeStartOfDay = now;
        }
    }

    private static long getRealTimeTicks() {
        LocalTime now = LocalTime.now();
        int secondsSinceMidnight = now.toSecondOfDay();
        double ticksPerSecond = 24000.0 / 86400.0;
        double rawTicks = secondsSinceMidnight * ticksPerSecond;
        long mcTime = (long) (rawTicks - 6000);
        if (mcTime < 0) mcTime += 24000;
        return mcTime;
    }
}