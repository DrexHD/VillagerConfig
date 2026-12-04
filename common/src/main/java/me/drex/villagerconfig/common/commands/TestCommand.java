package me.drex.villagerconfig.common.commands;

//? if < 26.4 {
/*import com.mojang.brigadier.arguments.IntegerArgumentType;
*///? }
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.drex.villagerconfig.common.VillagerConfig;
import me.drex.villagerconfig.common.data.TradeTable;
import me.drex.villagerconfig.common.mixin.VillagerAccessor;
import me.drex.villagerconfig.common.platform.PlatformHooks;
import me.drex.villagerconfig.common.protocol.ClientboundMerchantXpPacket;
import me.drex.villagerconfig.common.util.CustomVillagerData;
import me.drex.villagerconfig.common.util.TestMerchantMenu;
import me.drex.villagerconfig.common.util.TradeProvider;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceArgument;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntitySpawnReason;
//? if > 26.1 {
import net.minecraft.world.entity.EntityTypes;
//? } else {
//import net.minecraft.world.entity.EntityType;
//? }
import net.minecraft.world.entity.npc.villager.*;
import net.minecraft.world.entity.npc.villager.*;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.trading.MerchantOffers;

import java.util.OptionalInt;

public class TestCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> builder(CommandBuildContext commandBuildContext) {
        return Commands.literal("test")
            .then(Commands.literal("villager")
                .then(
                    Commands.argument("profession", resource(commandBuildContext, Registries.VILLAGER_PROFESSION))
                        .executes(context ->
                            testVillager(
                                context.getSource(),
                                plains(commandBuildContext, context.getSource()),
                                ResourceArgument.getResource(context, "profession", Registries.VILLAGER_PROFESSION),
                                -1
                            )
                        )
                        .then(
                            Commands.argument("type", resource(commandBuildContext, Registries.VILLAGER_TYPE))
                                .executes(context ->
                                    testVillager(
                                        context.getSource(),
                                        ResourceArgument.getResource(context, "type", Registries.VILLAGER_TYPE),
                                        ResourceArgument.getResource(context, "profession", Registries.VILLAGER_PROFESSION)
                                        , -1
                                    )
                                )
                                .then(
                                    Commands.argument("level", integer(1))
                                        .executes(context ->
                                            testVillager(
                                                context.getSource(),
                                                ResourceArgument.getResource(context, "type", Registries.VILLAGER_TYPE),
                                                ResourceArgument.getResource(context, "profession", Registries.VILLAGER_PROFESSION)
                                                , getInteger(context, "level")
                                            )
                                        )
                                )
                        )
                )
            ).then(
                Commands.literal(TradeProvider.WANDERING_TRADER_ID.getPath())
                    .executes(context -> testWanderingTrader(context.getSource()))
            );
    }

    private static ArgumentType<Integer> integer(int min) {
        //? if >= 26.4 {
        return net.minecraft.commands.arguments.IntegerArgument.integer(min);
        //? } else {
        /*return IntegerArgumentType.integer(min);
        *///? }
    }

    private static int getInteger(CommandContext<CommandSourceStack> context, String name) {
        //? if >= 26.4 {
        return net.minecraft.commands.arguments.IntegerArgument.getInteger(context, name);
        //? } else {
        /*return IntegerArgumentType.getInteger(context, name);
        *///? }
    }

    private static <T> ArgumentType<?> resource(CommandBuildContext commandBuildContext, ResourceKey<? extends Registry<T>> key) {
        //? if >= 26.4 {
        return ResourceArgument.resource(key);
        //? } else {
        /*return ResourceArgument.resource(commandBuildContext, key);
        *///? }
    }

    private static Holder<VillagerType> plains(CommandBuildContext commandBuildContext, CommandSourceStack source) {
        //? if >= 26.4 {
        return source.getServer().registryAccess().lookupOrThrow(Registries.VILLAGER_TYPE).getOrThrow(VillagerType.PLAINS);
        //? } else {
        /*return commandBuildContext.getOrThrow(VillagerType.PLAINS);
        *///? }
    }

    private static int testVillager(CommandSourceStack source, Holder<VillagerType> villagerType, Holder.Reference<VillagerProfession> professionHolder, int level) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        //? if > 26.1 {
        Villager fakeVillager = EntityTypes.VILLAGER.create(source.getLevel(), EntitySpawnReason.COMMAND);
        //? } else {
        //Villager fakeVillager = EntityType.VILLAGER.create(source.getLevel(), EntitySpawnReason.COMMAND);
        //? }
        assert fakeVillager != null;
        fakeVillager.setPos(player.position());
        VillagerData villagerData = Villager.createDefaultVillagerData();
        villagerData = villagerData.withProfession(professionHolder).withType(villagerType);

        fakeVillager.setVillagerData(villagerData);

        if (level < 0) {
            TradeTable tradeTable = VillagerConfig.TRADE_MANAGER.getTrade(professionHolder.key().identifier());
            if (tradeTable != null) {
                level = tradeTable.maxLevel();
            } else {
                level = VillagerData.MAX_VILLAGER_LEVEL;
            }
        }

        // initialize first level
        fakeVillager.getOffers();

        for (int i = 0; i < level - 1; i++) {
            ((VillagerAccessor) fakeVillager).invokeIncreaseMerchantCareer(source.getLevel());
        }
        openMenu(fakeVillager, fakeVillager.getVillagerData().level(), player);
        return 1;
    }

    private static int testWanderingTrader(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        //? if > 26.1 {
        WanderingTrader fakeTrader = EntityTypes.WANDERING_TRADER.create(source.getLevel(), EntitySpawnReason.COMMAND);
        //? } else {
        //WanderingTrader fakeTrader = EntityType.WANDERING_TRADER.create(source.getLevel(), EntitySpawnReason.COMMAND);
        //? }
        fakeTrader.setPos(player.position());
        fakeTrader.getOffers();
        openMenu(fakeTrader, 1, player);
        return 1;
    }

    private static void openMenu(AbstractVillager abstractVillager, int level, ServerPlayer player) {
        OptionalInt optionalInt = player.openMenu(new SimpleMenuProvider((ix, inventory, playerx) -> new TestMerchantMenu(ix, inventory, abstractVillager), abstractVillager.getDisplayName()));
        if (optionalInt.isPresent()) {
            MerchantOffers merchantOffers = abstractVillager.getOffers();
            if (!merchantOffers.isEmpty()) {
                player.sendMerchantOffers(optionalInt.getAsInt(), merchantOffers, level, abstractVillager.getVillagerXp(), abstractVillager.showProgressBar(), abstractVillager.canRestock());
                if (abstractVillager instanceof Villager villager) {
                    ClientboundMerchantXpPacket packet = new ClientboundMerchantXpPacket(optionalInt.getAsInt(), CustomVillagerData.getMaxLevel(villager), CustomVillagerData.getNextLevelXpThresholds(villager));
                    PlatformHooks.PLATFORM_HELPER.sendPacket(player, packet);
                }
            }
        }
    }

}
