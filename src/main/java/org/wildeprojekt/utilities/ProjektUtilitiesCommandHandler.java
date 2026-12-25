package org.wildeprojekt.utilities;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

// //allowwaterspread: Toggles water spread (wildeprojekt.utilities.allowwaterspread or bypass).
// /wputil reload: Reloads block-blacklist.json (wildeprojekt.utilities.bypass).

public class ProjektUtilitiesCommandHandler {

    private static boolean hasBypassPermission(ServerCommandSource source) {
        if (source.getPlayer() instanceof ServerPlayerEntity) {
            return ProjektUtilities.hasBypass((ServerPlayerEntity) source.getPlayer());
        }
        return source.hasPermissionLevel(2);
    }

    private static boolean hasAllowWaterSpreadPermission(ServerCommandSource source) {
        if (source.getPlayer() instanceof ServerPlayerEntity) {
            return ProjektUtilities.hasAllowWaterSpread((ServerPlayerEntity) source.getPlayer());
        }
        return source.hasPermissionLevel(2);
    }

    /**
     * Registers all ProjektUtilities commands on the provided dispatcher.
     */
    public static void ProjektUtilitiesCommands(CommandDispatcher<ServerCommandSource> dispatcher, CommandRegistryAccess registryAccess, CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("/allowwaterspread")
                .requires(ProjektUtilitiesCommandHandler::hasAllowWaterSpreadPermission)
                .executes(context -> toggleWaterSpread(context.getSource())));

        dispatcher.register(CommandManager.literal("wputil")
                .then(CommandManager.literal("reload")
                        .requires(ProjektUtilitiesCommandHandler::hasBypassPermission)
                        .executes(context -> {
                            ServerCommandSource source = context.getSource();
                            if (!InteractionGuard.reload()) {
                                CommandMessages.send(source, "wildeprojekt.command.blacklist.reload_failed");
                                return 0;
                            }
                            RestrictedItemEnforcer.enforceAll(source.getServer());
                            CommandMessages.send(source, "wildeprojekt.command.blacklist.reload_success",
                                    InteractionGuard.getBlacklistedBlockCount(),
                                    InteractionGuard.getBlacklistedItemCount(),
                                    InteractionGuard.getHardCodedGroupCount());
                            return 1;
                        })
                )
        );
    }

    private static int toggleWaterSpread(ServerCommandSource source) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) {
            return 0;
        }
        if (ProjektUtilities.waterSpreaders.contains(player)) {
            ProjektUtilities.waterSpreaders.remove(player);
            CommandMessages.send(source, "wildeprojekt.command.waterspread.disabled");
        } else {
            if (!ProjektUtilities.hasCompleteWorldEditSelection(player)) {
                CommandMessages.send(source, "wildeprojekt.command.waterspread.no_selection");
                return 0;
            }
            ProjektUtilities.waterSpreaders.add(player);
            CommandMessages.send(source, "wildeprojekt.command.waterspread.enabled");
        }
        return 1;
    }
}
