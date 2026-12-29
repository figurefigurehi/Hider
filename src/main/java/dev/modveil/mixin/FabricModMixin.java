package dev.modveil.mixin;

import dev.modveil.VeilConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.terraformersmc.modmenu.util.mod.fabric.FabricMod", remap = false)
public abstract class FabricModMixin {
    @Shadow
    public abstract String getId();

    @Inject(method = "isHidden", at = @At("HEAD"), cancellable = true)
    private void modveil$hidden(CallbackInfoReturnable<Boolean> cir) {
        VeilConfig.Entry e = VeilConfig.get(getId());
        if (e != null && e.hidden) cir.setReturnValue(true);
    }

    @Inject(method = {"getName", "getTranslatedName"}, at = @At("HEAD"), cancellable = true)
    private void modveil$name(CallbackInfoReturnable<String> cir) {
        VeilConfig.Entry e = VeilConfig.get(getId());
        if (e != null && e.name != null) cir.setReturnValue(e.name);
    }

    @Inject(method = {"getSummary", "getDescription", "getTranslatedSummary", "getTranslatedDescription"},
            at = @At("HEAD"), cancellable = true)
    private void modveil$description(CallbackInfoReturnable<String> cir) {
        VeilConfig.Entry e = VeilConfig.get(getId());
        if (e != null && e.description != null) cir.setReturnValue(e.description);
    }
}
