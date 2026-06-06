package oas.work.extended_time.command;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import oas.work.extended_time.TimeManager;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@EventBusSubscriber
public class ExtendedTimeCommand {
    @SubscribeEvent
    public static void registerCommand(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("extendedtime")
                .requires(s -> s.hasPermission(4))

                // MANUAL SET
                .then(Commands.literal("set")
                        .then(Commands.argument("minutes", DoubleArgumentType.doubleArg(1.0))
                                .executes(context -> {
                                    double minutes = DoubleArgumentType.getDouble(context, "minutes");
                                    TimeManager.setDuration(minutes, context.getSource().getLevel(), false);
                                    context.getSource().sendSuccess(() -> Component.literal("§a[ExtendedTime]§r Time set: A full day now takes §e" + minutes + " real minutes§r."), true);
                                    return 1;
                                })
                        )
                )

                // PRESETS
                .then(Commands.literal("preset")
                        .then(Commands.literal("real_life")
                                .executes(context -> {
                                    TimeManager.setDuration(1440.0, context.getSource().getLevel(), false);
                                    context.getSource().sendSuccess(() -> Component.literal("§a[ExtendedTime]§r Preset loaded: §eLong Day (24 Hours)§r. (Use /extendedtime sync_realtime for real world sync)"), true);
                                    return 1;
                                })
                        )
                        .then(Commands.literal("long_day")
                                .executes(context -> {
                                    TimeManager.setDuration(60.0, context.getSource().getLevel(), false);
                                    context.getSource().sendSuccess(() -> Component.literal("§a[ExtendedTime]§r Preset loaded: §eLong Day (1 Hour)§r."), true);
                                    return 1;
                                })
                        )
                        .then(Commands.literal("half_day")
                                .executes(context -> {
                                    TimeManager.setDuration(720.0, context.getSource().getLevel(), false);
                                    context.getSource().sendSuccess(() -> Component.literal("§a[ExtendedTime]§r Preset loaded: §eHalf Day (12 Hours)§r."), true);
                                    return 1;
                                })
                        )
                        .then(Commands.literal("minecraft")
                                .executes(context -> {
                                    TimeManager.setDuration(-1, context.getSource().getLevel(), false);
                                    context.getSource().sendSuccess(() -> Component.literal("§e[ExtendedTime]§r Preset loaded: §fMinecraft Default (20 Minutes)§r."), true);
                                    return 1;
                                })
                        )
                )

                // SYNC REALTIME
                .then(Commands.literal("sync_realtime")
                        .executes(context -> {
                            TimeManager.syncWithRealTime(context.getSource().getLevel());
                            String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
                            context.getSource().sendSuccess(() -> Component.literal("§a[ExtendedTime]§r Синхронизировано! Сейчас §b" + time + "§r в игре. §c(Режим реального времени: сон отключен)§r"), true);
                            return 1;
                        })
                )

                // RESET
                .then(Commands.literal("reset")
                        .executes(context -> {
                            TimeManager.setDuration(-1, context.getSource().getLevel(), false);
                            context.getSource().sendSuccess(() -> Component.literal("§c[ExtendedTime]§r Time reset to Vanilla speed."), true);
                            return 1;
                        })
                )
        );
    }
}