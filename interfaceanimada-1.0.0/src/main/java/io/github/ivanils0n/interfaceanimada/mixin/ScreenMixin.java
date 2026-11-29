package io.github.ivanils0n.interfaceanimada.mixin;

import io.github.ivanils0n.interfaceanimada.Cena;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
abstract class ScreenMixin {
	// Sem o escurecido atrás da tela, para ver o personagem.
	@Inject(method = "extractTransparentBackground", at = @At("HEAD"), cancellable = true)
	private void interfaceanimada$semFundo(CallbackInfo ci) {
		if (Cena.naTela()) ci.cancel();
	}

}
