package me.drex.villagerconfig.common.util.loot.function;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
//? if >= 26.3 {
import net.minecraft.core.Holder;
//? }
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class SetDyeFunction extends LootItemConditionalFunction {

    public static final MapCodec<SetDyeFunction> CODEC = RecordCodecBuilder.mapCodec(
        instance -> commonFields(instance)
            .and(
                instance.group(
                    DyeColor.CODEC.listOf().optionalFieldOf("dye_colors").forGetter(setDyeFunction -> setDyeFunction.dyeColors),
                    Codec.BOOL.fieldOf("add").orElse(false).forGetter(setDyeFunction -> setDyeFunction.add)
                )
            )
            .apply(instance, SetDyeFunction::new)
    );

    private final Optional<List<DyeColor>> dyeColors;
    private final boolean add;

    //? if >= 26.3 {
    protected SetDyeFunction(Optional<Holder<LootItemCondition>> conditions, Optional<List<DyeColor>> dyeColors, boolean add) {
    //? } else {
    //protected SetDyeFunction(List<LootItemCondition> conditions, Optional<List<DyeColor>> dyeColors, boolean add) {
    //? }
        super(conditions);
        this.dyeColors = dyeColors;
        this.add = add;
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
    protected @NotNull ItemStack run(@NotNull ItemStack stack, @NotNull LootContext context) {
        if (!add) {
            stack.set(DataComponents.DYED_COLOR, null);
        }
        List<DyeColor> colors = dyeColors.orElse(ImmutableList.copyOf(DyeColor.values()));
        DyeColor color = colors.get(context.getRandom().nextInt(colors.size()));
        return DyedItemColor.applyDyes(stack, Collections.singletonList(color));
    }

    public static class Builder
        extends LootItemConditionalFunction.Builder<Builder> {
        private final Set<DyeColor> dyeColors = Sets.newHashSet();
        private final boolean add;

        public Builder() {
            this(false);
        }

        public Builder(boolean add) {
            this.add = add;
        }

        @Override
        protected @NotNull Builder getThis() {
            return this;
        }

        public Builder add(DyeColor dyeColor) {
            this.dyeColors.add(dyeColor);
            return this;
        }

        @Override
        public @NotNull SetDyeFunction build() {
            //? if >= 26.3 {
            return new SetDyeFunction(this.getCondition(), this.dyeColors.isEmpty() ? Optional.empty() : Optional.of(ImmutableList.copyOf(this.dyeColors)), add);
            //? } else {
            //return new SetDyeFunction(this.getConditions(), this.dyeColors.isEmpty() ? Optional.empty() : Optional.of(ImmutableList.copyOf(this.dyeColors)), add);
            //? }
        }

    }

}
