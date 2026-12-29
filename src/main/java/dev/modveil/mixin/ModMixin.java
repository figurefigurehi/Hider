package dev.modveil.mixin;

import dev.modveil.VeilConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.terraformersmc.modmenu.util.mod.Mod", remap = false)
public interface ModMixin {
    @Shadow
    String getId();

    @Inject(method = "getTranslatedName", at = @At("HEAD"), cancellable = true)
    private void modveil$translatedName(CallbackInfoReturnable<String> cir) {
        VeilConfig.Entry e = VeilConfig.get(getId());
        if (e != null && e.name != null) cir.setReturnValue(e.name);
    }

    @Inject(method = {"getTranslatedSummary", "getTranslatedDescription"}, at = @At("HEAD"), cancellable = true)
    private void modveil$translatedDescription(CallbackInfoReturnable<String> cir) {
        VeilConfig.Entry e = VeilConfig.get(getId());
        if (e != null && e.description != null) cir.setReturnValue(e.description);
    }
}
