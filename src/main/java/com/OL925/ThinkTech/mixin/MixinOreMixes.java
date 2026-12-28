package com.OL925.ThinkTech.mixin;

import java.util.Arrays;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.OL925.ThinkTech.common.worldgen.ThTOreMixes;

import gregtech.api.enums.OreMixes;
import gregtech.common.OreMixBuilder;

@Mixin(value = OreMixes.class, remap = false)
public abstract class MixinOreMixes {

    @Shadow
    @Final
    @Mutable
    private static OreMixes[] $VALUES;

    @Invoker("<init>")
    private static OreMixes thinktech$newMix(String name, int ordinal, OreMixBuilder builder) {
        throw new AssertionError();
    }

    // Append before GT snapshots values() into OreMixes.VALUES for both worldgen and NEI.
    @Inject(
        method = "<clinit>",
        at = @At(value = "INVOKE", target = "Lgregtech/api/enums/OreMixes;values()[Lgregtech/api/enums/OreMixes;"),
        require = 1)
    private static void thinktech$addOreMixes(CallbackInfo ci) {
        int ordinal = $VALUES.length;
        OreMixes mix = thinktech$newMix("ThinkTechMethaneClathrate", ordinal, ThTOreMixes.methaneClathrateVein());
        $VALUES = Arrays.copyOf($VALUES, ordinal + 1);
        $VALUES[ordinal] = mix;
    }
}
