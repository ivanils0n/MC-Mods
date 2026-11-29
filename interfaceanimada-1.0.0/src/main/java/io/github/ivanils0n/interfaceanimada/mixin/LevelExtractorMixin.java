package io.github.ivanils0n.interfaceanimada.mixin;

import io.github.ivanils0n.interfaceanimada.Cena;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * O jogo decide se desenha uma entidade pela posição de verdade (recorte da câmera e seções visíveis). Na cena o
 * personagem é desenhado em outro lugar (depois de caminhar até o bloco), então ele sumia quando o lugar de
 * verdade ficava fora da vista da câmera.
 */
@Mixin(LevelExtractor.class)
abstract class LevelExtractorMixin {
	@Inject(method = "isEntityVisible", at = @At("HEAD"), cancellable = true)
	private void interfaceanimada$semprePersonagem(Entity entity, Frustum frustum, double camX, double camY, double camZ, CallbackInfoReturnable<Boolean> cir) {
		if (Cena.ativo() && entity == Minecraft.getInstance().player) cir.setReturnValue(true);
	}
}
