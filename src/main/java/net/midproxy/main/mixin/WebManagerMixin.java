package net.midproxy.main.mixin;

import dev.eliux.monumentaitemdictionary.web.WebManager;
import net.midproxy.main.MidProxy;
import net.midproxy.main.config.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(WebManager.class)
public abstract class WebManagerMixin {

	@Inject(method = "manageRequestAsynchronous", at = @At(value = "HEAD"), cancellable = true, remap = false)
	private static void manageRequestAsynchronous(String targetUrl, Consumer<String> onSuccess, Runnable onFailure, CallbackInfo ci) {
		if (Config.INSTANCE.enabled) {
			MidProxy.manageRequestAsynchronousWithProxy(targetUrl, onSuccess, onFailure);
			ci.cancel();
		}
	}
}
