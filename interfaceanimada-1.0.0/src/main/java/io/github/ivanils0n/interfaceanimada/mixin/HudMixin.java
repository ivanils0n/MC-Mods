package io.github.ivanils0n.interfaceanimada.mixin;

import io.github.ivanils0n.interfaceanimada.Painel;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
abstract class HudMixin {
	// Sem barra de itens/corações durante a cena: a GUI inteira vai para o painel 3D.
	@Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
	private void interfaceanimada$semHud(CallbackInfo ci) {
		if (Painel.emUso()) ci.cancel();
	}
}
