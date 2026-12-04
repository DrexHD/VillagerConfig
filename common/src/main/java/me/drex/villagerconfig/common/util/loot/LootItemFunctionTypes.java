package me.drex.villagerconfig.common.util.loot;

import com.mojang.serialization.MapCodec;
import me.drex.villagerconfig.common.util.loot.function.EnchantRandomlyLootFunction;
import me.drex.villagerconfig.common.util.loot.function.SetDyeFunction;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;

import static me.drex.villagerconfig.common.VillagerConfig.MOD_ID;

public class LootItemFunctionTypes {

    //? if >= 26.3 {
    //? if >= 26.4 {
    public static void init(WritableRegistry<MapCodec<? extends LootItemFunction>> registry) {
    //? } else {
    /*public static void init(Registry<MapCodec<? extends LootItemFunction>> registry) {
    *///? }
        Registry.register(registry, Identifier.fromNamespaceAndPath(MOD_ID, "set_dye"), SetDyeFunction.CODEC);
        Registry.register(registry, Identifier.fromNamespaceAndPath(MOD_ID, "enchant_randomly"), EnchantRandomlyLootFunction.CODEC);
    }
    //? } else {
    /*
    public static void init() {
        register("set_dye", SetDyeFunction.CODEC);
        register("enchant_randomly", EnchantRandomlyLootFunction.CODEC);
    }

    private static MapCodec<? extends LootItemFunction> register(String string, MapCodec<? extends LootItemFunction> mapCodec) {
        return Registry.register(BuiltInRegistries.LOOT_FUNCTION_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, string), mapCodec);
    }
    */
    //? }

}
