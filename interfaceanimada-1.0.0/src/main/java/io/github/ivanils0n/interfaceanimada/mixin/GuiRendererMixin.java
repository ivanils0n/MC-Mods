package io.github.ivanils0n.interfaceanimada.mixin;

import com.mojang.blaze3d.textures.GpuTextureView;
import io.github.ivanils0n.interfaceanimada.Painel;
import net.minecraft.client.gui.render.GuiRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Durante a cena, a GUI é desenhada na textura do painel 3D em vez da tela. */
@Mixin(GuiRenderer.class)
abstract class GuiRendererMixin {
	private static final String PASSO = "Lcom/mojang/blaze3d/systems/CommandEncoder;createRenderPass(Ljava/util/function/Supplier;Lcom/mojang/blaze3d/textures/GpuTextureView;Ljava/util/Optional;Lcom/mojang/blaze3d/textures/GpuTextureView;Ljava/util/OptionalDouble;)Lcom/mojang/blaze3d/systems/RenderPass;";

	@Inject(method = "draw", at = @At("HEAD"))
	private void interfaceanimada$inicio(CallbackInfo ci) {
		Painel.comecarGui();
	}

	@Inject(method = "draw", at = @At("RETURN"))
	private void interfaceanimada$fim(CallbackInfo ci) {
		Painel.fimGui();
	}

	@ModifyArg(method = "executeDrawRange", at = @At(value = "INVOKE", target = PASSO), index = 1)
	private GpuTextureView interfaceanimada$cor(GpuTextureView original) {
		return Painel.cor(original);
	}

	@ModifyArg(method = "executeDrawRange", at = @At(value = "INVOKE", target = PASSO), index = 3)
	private GpuTextureView interfaceanimada$profundidade(GpuTextureView original) {
		return Painel.profundidade(original);
	}
}
