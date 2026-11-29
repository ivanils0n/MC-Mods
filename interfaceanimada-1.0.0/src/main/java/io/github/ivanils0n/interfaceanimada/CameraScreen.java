package io.github.ivanils0n.interfaceanimada;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Opções da câmera da cena: modo, distância, altura e efeitos. */
final class CameraScreen extends Screen {
	private static final float[] DISTANCIAS = {0.75F, 1F, 1.25F, 1.5F};
	private static final float[] ALTURAS = {-0.5F, -0.25F, 0F, 0.25F, 0.5F};
	private final Screen pai;

	CameraScreen(Screen pai) {
		super(Component.translatable("interfaceanimada.camera.titulo"));
		this.pai = pai;
	}

	@Override
	protected void init() {
		InterfaceAnimada.Opcoes o = InterfaceAnimada.opcoes;
		int esq = width / 2 - 155, dir = width / 2 + 5, y = 40;
		Button modo = botao(width / 2 - 155, y, 310, () -> Component.translatable("interfaceanimada.camera.modo",
			Component.translatable("interfaceanimada.camera.modo." + o.camera.name().toLowerCase(Locale.ROOT))), () -> {
			InterfaceAnimada.ModoCamera[] m = InterfaceAnimada.ModoCamera.values();
			o.camera = m[(o.camera.ordinal() + 1) % m.length];
		});
		modo.setTooltip(Tooltip.create(Component.translatable("interfaceanimada.camera.modo.dica")));
		y += 24;
		botao(esq, y, 150, () -> Component.translatable("interfaceanimada.camera.distancia", o.distCamera + "x"), () -> o.distCamera = proximo(DISTANCIAS, o.distCamera));
		botao(dir, y, 150, () -> Component.translatable("interfaceanimada.camera.altura", (o.alturaCamera > 0 ? "+" : "") + o.alturaCamera), () -> o.alturaCamera = proximo(ALTURAS, o.alturaCamera));
		y += 24;
		chave(esq, y, "tremor", () -> o.tremor, v -> o.tremor = v);
		chave(dir, y, "respirar", () -> o.respirar, v -> o.respirar = v);
		y += 24;
		chave(esq, y, "zoom", () -> o.zoom, v -> o.zoom = v);
		addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).bounds(width / 2 - 100, height - 28, 200, 20).build());
	}

	private static float proximo(float[] valores, float atual) {
		int i = 0;
		while (i < valores.length && valores[i] <= atual + 1e-3F) i++;
		return valores[i % valores.length];
	}

	private Button botao(int x, int y, int w, Supplier<Component> texto, Runnable acao) {
		return addRenderableWidget(Button.builder(texto.get(), b -> {
			acao.run();
			b.setMessage(texto.get());
		}).bounds(x, y, w, 20).build());
	}

	private void chave(int x, int y, String nome, Supplier<Boolean> get, Consumer<Boolean> set) {
		botao(x, y, 150, () -> Component.translatable("interfaceanimada.opcoes." + nome).append(": ").append(get.get() ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF),
			() -> set.accept(!get.get()));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
		super.extractRenderState(g, mx, my, pt);
		g.centeredText(font, title, width / 2, 16, 0xFFFFFFFF);
	}

	@Override
	public void onClose() {
		InterfaceAnimada.salvar();
		minecraft.gui.setScreen(pai);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
