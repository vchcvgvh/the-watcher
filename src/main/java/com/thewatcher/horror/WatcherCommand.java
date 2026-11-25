package com.thewatcher.horror;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.Arrays;
import java.util.Collection;
import java.util.Locale;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/**
 * /watcher status                       - your dread and stage
 * /watcher stage <players> <0-4>        - jump straight to a stage
 * /watcher trigger <event>              - fire an event on yourself right now (for testing)
 */
public final class WatcherCommand {
    private WatcherCommand() {}

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(literal("watcher")
                .requires(src -> src.hasPermissionLevel(2))
                .then(literal("status").executes(ctx -> {
                    ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                    DreadState state = DreadState.get(ctx.getSource().getServer());
                    int dread = state.getDread(player.getUuid());
                    int stage = DreadState.stageFor(dread);
                    ctx.getSource().sendFeedback(() -> Text.literal(
                            "Dread: " + dread + "  |  Stage: " + stage + "/4"), false);
                    return stage;
                }))
                .then(literal("stage")
                        .then(argument("targets", EntityArgumentType.players())
                                .then(argument("stage", IntegerArgumentType.integer(0, 4))
                                        .executes(ctx -> {
                                            Collection<ServerPlayerEntity> players = EntityArgumentType.getPlayers(ctx, "targets");
                                            int stage = IntegerArgumentType.getInteger(ctx, "stage");
                                            DreadState state = DreadState.get(ctx.getSource().getServer());
                                            for (ServerPlayerEntity p : players) {
                                                state.setDread(p.getUuid(), DreadState.STAGE_THRESHOLDS[stage]);
                                            }
                                            ctx.getSource().sendFeedback(() -> Text.literal(
                                                    "Set " + players.size() + " player(s) to stage " + stage), true);
                                            return players.size();
                                        }))))
                .then(literal("trigger")
                        .then(argument("event", StringArgumentType.word())
                                .suggests((ctx, builder) -> CommandSource.suggestMatching(
                                        Arrays.stream(HorrorEvent.values()).map(e -> e.name().toLowerCase(Locale.ROOT)), builder))
                                .executes(ctx -> {
                                    ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                    String name = StringArgumentType.getString(ctx, "event").toUpperCase(Locale.ROOT);
                                    HorrorEvent event;
                                    try {
                                        event = HorrorEvent.valueOf(name);
                                    } catch (IllegalArgumentException e) {
                                        ctx.getSource().sendError(Text.literal("Unknown event: " + name.toLowerCase(Locale.ROOT)));
                                        return 0;
                                    }
                                    int stage = Math.max(event.minStage,
                                            DreadState.get(ctx.getSource().getServer()).getStage(player.getUuid()));
                                    boolean ok = event.run(player, stage);
                                    if (!ok) {
                                        ctx.getSource().sendError(Text.literal(
                                                "Couldn't run that here (no torches/doors nearby, no space, daytime, or one is already out?)"));
                                    }
                                    return ok ? 1 : 0;
                                }))));
    }
}
