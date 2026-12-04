package me.drex.villagerconfig.common.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import me.drex.villagerconfig.common.platform.PlatformHooks;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

import static net.minecraft.commands.Commands.literal;

public class VillagerConfigCommand {

    private static final PermissionCheck PERMISSION_CHECK = new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER);

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext commandBuildContext) {
        LiteralCommandNode<CommandSourceStack> root = dispatcher.register(
            literal("villagerconfig")
                .requires(Commands.hasPermission(PERMISSION_CHECK))
                .then(GenerateCommand.builder())
                .then(ReloadCommand.builder())
                .then(TestCommand.builder(commandBuildContext))
                .executes(VillagerConfigCommand::execute)
        );
        dispatcher.register(literal("vc").requires(Commands.hasPermission(PERMISSION_CHECK)).executes(VillagerConfigCommand::execute).redirect(root));
    }

    private static int execute(CommandContext<CommandSourceStack> context) {
        String version = PlatformHooks.PLATFORM_HELPER.getVersion();
        context.getSource().sendSuccess(() ->
                Component.empty()
                    .append(Component.literal("VillagerConfig").withStyle(ChatFormatting.BOLD))
                    .append("\n")
                    .append(Component.literal("Version: "))
                    .append(Component.literal(version).withStyle(version.contains("beta") ? ChatFormatting.GOLD : ChatFormatting.GREEN))
                    .append("\n")
                    .append(Component.literal("Author: "))
                    .append(Component.literal("DrexHD").withStyle(ChatFormatting.AQUA))
            , false);
        return 1;
    }

}