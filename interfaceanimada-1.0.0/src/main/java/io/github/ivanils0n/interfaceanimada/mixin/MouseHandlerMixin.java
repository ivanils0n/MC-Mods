package io.github.ivanils0n.interfaceanimada.mixin;

import com.mojang.blaze3d.platform.Window;
import io.github.ivanils0n.interfaceanimada.Cena;
import net.minecraft.client.MouseHandler;
import org.joml.Vector2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Com a tela no painel 3D, o mouse vai para as coordenadas da tela original (cliques e destaque batem). */
@Mixin(MouseHandler.class)
abstract class MouseHandlerMixin {
	@Shadow private double xpos;
	@Shadow private double ypos;

	@Inject(method = "getScaledXPos(Lcom/mojang/blaze3d/platform/Window;)D", at = @At("RETURN"), cancellable = true)
	private void interfaceanimada$x(Window w, CallbackInfoReturnable<Double> cir) {
		Vector2f v = interfaceanimada$mouse(w);
		if (v != null) cir.setReturnValue((double) v.x);
	}

	@Inject(method = "getScaledYPos(Lcom/mojang/blaze3d/platform/Window;)D", at = @At("RETURN"), cancellable = true)
	private void interfaceanimada$y(Window w, CallbackInfoReturnable<Double> cir) {
		Vector2f v = interfaceanimada$mouse(w);
		if (v != null) cir.setReturnValue((double) v.y);
	}

	private Vector2f interfaceanimada$mouse(Window w) {
		return Cena.mouse(xpos / w.getScreenWidth(), ypos / w.getScreenHeight(), w.getGuiScaledWidth(), w.getGuiScaledHeight());
	}
}
