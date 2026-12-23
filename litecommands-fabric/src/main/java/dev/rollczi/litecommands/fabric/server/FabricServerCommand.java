package dev.rollczi.litecommands.fabric.server;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import dev.rollczi.litecommands.command.CommandRoute;
import dev.rollczi.litecommands.fabric.FabricCommand;
import dev.rollczi.litecommands.fabric.LiteFabricSettings;
import dev.rollczi.litecommands.permission.PermissionService;
import dev.rollczi.litecommands.platform.PlatformInvocationListener;
import dev.rollczi.litecommands.platform.PlatformSenderFactory;
import dev.rollczi.litecommands.platform.PlatformSuggestionListener;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.server.level.ServerPlayer;

public class FabricServerCommand extends FabricCommand<CommandSourceStack> {

    public FabricServerCommand(PlatformSenderFactory<CommandSourceStack> senderFactory, LiteFabricSettings settings, CommandRoute<CommandSourceStack> baseRoute, PlatformInvocationListener<CommandSourceStack> invocationHook, PlatformSuggestionListener<CommandSourceStack> suggestionHook, PermissionService permissionService) {
        super(senderFactory, settings, baseRoute, invocationHook, suggestionHook, permissionService);
    }

    @Override
    protected ArgumentType<String> argumentType() {
        return StringArgument.greedyString();
    }

    @Override
    protected Predicate<CommandSourceStack> requirement(Predicate<CommandSourceStack> requirement) {
        return PermissionPredicates.custom(context -> {
            CommandSourceStack source = context.get(PermissionContext.COMMAND_SOURCE_STACK);
            return source != null && requirement.test(source);
        }, false);
    }

    @Override
    protected SuggestionProvider<CommandSourceStack> suggestionProvider() {
        return SuggestionProviders.serverOnly((server, context, builder) -> {
            if (context.getSource().entity() instanceof ServerPlayer player) {
                return this.suggests(player.createCommandSourceStack(), context.getInput(), builder);
            }

            return Suggestions.empty();
        });
    }

}
