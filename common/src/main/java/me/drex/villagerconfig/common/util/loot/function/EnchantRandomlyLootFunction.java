package me.drex.villagerconfig.common.util.loot.function;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
//? if >= 26.3 {
import net.minecraft.core.registries.codec.RegistryCodecs;
//? } else {
//import net.minecraft.core.RegistryCodecs;
//? }
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class EnchantRandomlyLootFunction extends LootItemConditionalFunction {

    private static final Logger LOGGER = LogUtils.getLogger();

    public static final MapCodec<EnchantRandomlyLootFunction> CODEC = RecordCodecBuilder.mapCodec(
        instance -> commonFields(instance)
            .and(
                instance.group(
                    //? if >= 26.3 {
                    RegistryCodecs.holderSet(Registries.ENCHANTMENT).optionalFieldOf("include")
                    //? } else {
                    //RegistryCodecs.homogeneousList(Registries.ENCHANTMENT).optionalFieldOf("include")
                    //? }
                        .forGetter(enchantRandomlyFunction -> enchantRandomlyFunction.include),
                    //? if >= 26.3 {
                    RegistryCodecs.holderSet(Registries.ENCHANTMENT).optionalFieldOf("exclude")
                    //? } else {
                    //RegistryCodecs.homogeneousList(Registries.ENCHANTMENT).optionalFieldOf("exclude")
                    //? }
                        .forGetter(enchantRandomlyFunction -> enchantRandomlyFunction.exclude),
                    Codec.INT.optionalFieldOf("min_level", 0).forGetter(enchantRandomlyLootFunction -> enchantRandomlyLootFunction.minLevel),
                    Codec.INT.optionalFieldOf("max_level", Integer.MAX_VALUE).forGetter(enchantRandomlyLootFunction -> enchantRandomlyLootFunction.maxLevel)
                )
            )
            .apply(instance, EnchantRandomlyLootFunction::new)
    );

    private final Optional<HolderSet<Enchantment>> include;
    private final Optional<HolderSet<Enchantment>> exclude;
    private final int minLevel;
    private final int maxLevel;

    //? if >= 26.3 {
    EnchantRandomlyLootFunction(Optional<Holder<LootItemCondition>> conditions, Optional<HolderSet<Enchantment>> include, Optional<HolderSet<Enchantment>> exclude, int minLevel, int maxLevel) {
    //? } else {
    //EnchantRandomlyLootFunction(List<LootItemCondition> conditions, Optional<HolderSet<Enchantment>> include, Optional<HolderSet<Enchantment>> exclude, int minLevel, int maxLevel) {
    //? }
        super(conditions);
        this.include = include;
        this.exclude = exclude;
        this.minLevel = minLevel;
        this.maxLevel = maxLevel;
    }

    @Override
    public MapCodec<? extends LootItemConditionalFunction> codec() {
        return CODEC;
    }

    //? if >= 26.4 {
    @Override
    protected void validateCustom(net.minecraft.world.level.storage.loot.ValidationContext context) {
    }

    //? }
    @Override
    protected @NotNull ItemStack run(@NotNull ItemStack stack, LootContext context) {
        RandomSource randomSource = context.getRandom();
        boolean isBook = stack.is(Items.BOOK);
        HolderSet<Enchantment> excluded = exclude.orElse(HolderSet.direct());

        List<Holder<Enchantment>> list = this.include
            .map(HolderSet::stream)
            .orElseGet(() -> {
                var enchantments = context.getLevel()
                    .registryAccess()
                    .lookupOrThrow(Registries.ENCHANTMENT);
                return enchantments.listElements()
                    .map(h -> h);
            }).filter(holder -> isBook || holder.value().canEnchant(stack))
            .filter(reference -> !excluded.contains(reference)).toList();

        Optional<Holder<Enchantment>> optional = Util.getRandomSafe(list, randomSource);

        if (optional.isEmpty()) {
            LOGGER.warn("Couldn't find a compatible enchantment for {}", stack);
            return stack;
        } else {
            return enchantItem(stack, optional.get(), randomSource, context);
        }
    }

    private ItemStack enchantItem(ItemStack itemStack, Holder<Enchantment> holder, RandomSource randomSource, LootContext context) {
        Enchantment enchantment = holder.value();
        int minLevel = Math.clamp(this.minLevel, enchantment.getMinLevel(), enchantment.getMaxLevel());
        int maxLevel = Math.clamp(this.maxLevel, enchantment.getMinLevel(), enchantment.getMaxLevel());

        int level = Mth.nextInt(randomSource, minLevel, maxLevel);
        if (itemStack.is(Items.BOOK)) {
            itemStack = new ItemStack(Items.ENCHANTED_BOOK);
        }
        itemStack.enchant(holder, level);
        return itemStack;
    }

    public static class Builder
        extends LootItemConditionalFunction.Builder<Builder> {

        private Optional<HolderSet<Enchantment>> include = Optional.empty();
        private Optional<HolderSet<Enchantment>> exclude = Optional.empty();
        private int minLevel = 0;
        private int maxLevel = Integer.MAX_VALUE;

        public Builder include(HolderSet<Enchantment> enchantments) {
            this.include = Optional.of(enchantments);
            return this;
        }

        public Builder exclude(HolderSet<Enchantment> enchantments) {
            this.exclude = Optional.of(enchantments);
            return this;
        }

        public Builder minLevel(int minLevel) {
            this.minLevel = minLevel;
            return this;
        }

        public Builder maxLevel(int maxLevel) {
            this.maxLevel = maxLevel;
            return this;
        }

        @Override
        public @NotNull LootItemFunction build() {
            //? if >= 26.3 {
            return new EnchantRandomlyLootFunction(this.getCondition(), include, exclude, minLevel, maxLevel);
            //? } else {
            //return new EnchantRandomlyLootFunction(this.getConditions(), include, exclude, minLevel, maxLevel);
            //? }
        }

        @Override
        protected @NotNull Builder getThis() {
            return this;
        }
    }

}
