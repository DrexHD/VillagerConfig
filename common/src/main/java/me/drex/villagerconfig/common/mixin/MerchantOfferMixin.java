package me.drex.villagerconfig.common.mixin;

import com.mojang.serialization.Codec;
//? if < 26.4 {
/*import net.minecraft.util.Mth;
*///? }
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static me.drex.villagerconfig.common.config.ConfigManager.CONFIG;

@Mixin(MerchantOffer.class)
public abstract class MerchantOfferMixin {

    @Shadow
    @Final
    private ItemCost baseCostA;

    @Shadow @Final public static Codec<MerchantOffer> CODEC;

    @Redirect(
            method = "addToSpecialPriceDiff",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/item/trading/MerchantOffer;specialPriceDiff:I",
                    opcode = Opcodes.PUTFIELD
            )
    )
    public void adjustSpecialPrice(MerchantOffer tradeOffer, int increment) {
        int maxDiscount = (int) ((this.baseCostA.count()) * -(CONFIG.features.maxDiscount / 100));
        int maxRaise = (int) ((this.baseCostA.count()) * (CONFIG.features.maxRaise / 100));
        int value = tradeOffer.getSpecialPriceDiff() + increment;
        //? if >= 26.4 {
        tradeOffer.setSpecialPriceDiff(Math.clamp(value, maxDiscount, maxRaise));
        //? } else {
        /*tradeOffer.setSpecialPriceDiff(Mth.clamp(value, maxDiscount, maxRaise));
        *///? }
    }

    @Inject(
            method = "isOutOfStock",
            at = @At("HEAD"),
            cancellable = true
    )
    public void addOldTradeMechanics(CallbackInfoReturnable<Boolean> cir) {
        if (CONFIG.features.infiniteTrades) cir.setReturnValue(false);
    }

    @Inject(
            method = "getMaxUses",
            at = @At("HEAD"),
            cancellable = true
    )
    public void infiniteUses(CallbackInfoReturnable<Integer> cir) {
        if (CONFIG.features.infiniteTrades) cir.setReturnValue(Integer.MAX_VALUE);
    }

    @Inject(
            method = "updateDemand",
            at = @At("HEAD"),
            cancellable = true
    )
    public void noDemand(CallbackInfo ci) {
        if (CONFIG.features.infiniteTrades) ci.cancel();
    }

}
