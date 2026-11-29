package io.github.ivanils0n.interfaceanimada;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * A tela da cena num painel 3D: a GUI inteira é desenhada numa textura do tamanho da janela (em vez da tela) e essa
 * textura vira um painel levemente curvo e virado para o personagem, no mundo, ao lado dele. O mouse é levado para a
 * tela original lançando um raio da câmera até o painel.
 */
public final class Painel {
	static final Identifier ID = Identifier.fromNamespaceAndPath("interfaceanimada", "painel");
	private static final int COLUNAS = 24;
	private static final float DIST = 1F, TAMANHO = 0.82F;

	/**
	 * Por cima de tudo (sem teste de profundidade), mas gravando a profundidade: o que vem depois no quadro (nuvens,
	 * chuva, partículas) fica atrás do painel em vez de atravessá-lo.
	 */
	private static final RenderPipeline PIPELINE = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.TEXT_SNIPPET)
		.withLocation(Identifier.fromNamespaceAndPath("interfaceanimada", "pipeline/painel"))
		.withVertexShader("core/text")
		.withFragmentShader("core/text")
		.withShaderDefine("IS_SEE_THROUGH") // shader sem luz e sem neblina (o formato não tem lightmap)
		.withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, true))
		.build());
	private static final RenderType TIPO = RenderType.create("interfaceanimada_painel", RenderSetup.builder(PIPELINE).withTexture("Sampler0", ID).createRenderSetup());

	private static Textura textura;
	private static GpuTexture prof;
	private static GpuTextureView profView;
	/** A GUI deste quadro vai para a textura. */
	private static boolean desenhando;
	/** A textura tem a tela da cena atual (até lá o painel não aparece). */
	static boolean pronto;

	// câmera do último quadro (mundo): frente, cima, direita e fov vertical
	private static final Vector3f frente = new Vector3f(0, 0, 1), cima = new Vector3f(0, 1, 0), direita = new Vector3f(1, 0, 0);
	private static float fov = 70;
	private static boolean temCamera;
	/** Malha do quadro no espaço da câmera (borda de cima e de baixo de cada coluna), usada no desenho e no mouse. */
	private static final Vector3f[] topo = new Vector3f[COLUNAS + 1], base = new Vector3f[COLUNAS + 1];

	static {
		for (int i = 0; i <= COLUNAS; i++) {
			topo[i] = new Vector3f();
			base[i] = new Vector3f();
		}
	}

	private Painel() {}

	/** Carrega a classe (registra o pipeline no começo do jogo). */
	static void iniciar() {}

	private static final class Textura extends AbstractTexture {
		Textura(GpuTexture t, GpuTextureView v) {
			texture = t;
			textureView = v;
			sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
		}
	}

	/** Fim do Camera.update: guarda a câmera e monta a malha do painel deste quadro. */
	public static void camera(Vector3fc f, Vector3fc u, Vector3fc esquerda, float fovVertical) {
		frente.set(f);
		cima.set(u);
		direita.set(esquerda).negate();
		fov = fovVertical;
		temCamera = true;
		if (!Cena.ativo()) return;
		float aspecto = aspecto();
		for (int i = 0; i <= COLUNAS; i++) {
			float s = (float) i / COLUNAS;
			ponto(s, 0, aspecto, topo[i]);
			ponto(s, 1, aspecto, base[i]);
		}
	}

	/** O painel está em uso: a GUI vai para ele e o HUD some. */
	public static boolean emUso() {
		return Cena.naTela() && Cena.ativo() && temCamera;
	}

	// ---------- GUI para a textura ----------

	/** Começo do GuiRenderer.draw: prepara (e limpa) a textura se a GUI deste quadro vai para o painel. */
	public static void comecarGui() {
		RenderTarget main = Minecraft.getInstance().gameRenderer.mainRenderTarget();
		int w = main.width, h = main.height;
		desenhando = emUso() && w > 0 && h > 0; // janela minimizada: nada a fazer
		if (!desenhando) return;
		GpuDevice device = RenderSystem.getDevice();
		if (textura == null || textura.getTexture().getWidth(0) != w || textura.getTexture().getHeight(0) != h) {
			GpuTexture t = device.createTexture(() -> "Interface Animada painel", 13, GpuFormat.RGBA8_UNORM, w, h, 1, 1);
			textura = new Textura(t, device.createTextureView(t));
			Minecraft.getInstance().getTextureManager().register(ID, textura); // fecha a anterior
			if (prof != null) {
				profView.close();
				prof.close();
			}
			prof = device.createTexture(() -> "Interface Animada painel profundidade", 9, GpuFormat.D32_FLOAT, w, h, 1, 1);
			profView = device.createTextureView(prof);
		}
		device.createCommandEncoder().clearColorAndDepthTextures(textura.getTexture(), GuiRenderer.CLEAR_COLOR, prof, 0.0);
		pronto = true;
	}

	public static void fimGui() {
		desenhando = false;
	}

	public static GpuTextureView cor(GpuTextureView original) {
		return desenhando ? textura.getTextureView() : original;
	}

	public static GpuTextureView profundidade(GpuTextureView original) {
		return desenhando ? profView : original;
	}

	// ---------- geometria ----------

	/** Ponto do painel (s, t da textura, t = 0 em cima) no espaço da câmera: x à direita, y para cima, z para a frente. */
	private static void ponto(float s, float t, float aspecto, Vector3f saida) {
		float e = Cena.suave(Math.min(1, Cena.progresso() * 1.4F)), livro = Cena.livro(), tempo = Cena.tempo();
		float lado = InterfaceAnimada.opcoes.direita ? 1 : -1;
		float hh = DIST * (float) Math.tan(Math.toRadians(fov) / 2), hw = hh * aspecto;
		float tam = TAMANHO * (1 - 0.08F * livro); // com o livro aberto a tela fica mais larga: o painel encolhe um pouco
		float largura = 2 * hw * tam, altura = 2 * hh * tam;
		float xl = (s - 0.5F) * largura, yl = (0.5F - t) * altura + 0.006F * Mth.sin(tempo * 1.3F); // flutua de leve
		boolean curvo = InterfaceAnimada.opcoes.painel3d;
		// curva leve: as bordas vêm um pouco na direção da câmera
		float zl = curvo ? -xl * xl / (2 * 1.8F * largura) : 0;
		// borda do lado do personagem mais longe (menor); ao abrir vem de fora, mais virado e mais longe
		float giroBase = curvo ? 20 * (1 - 0.5F * livro) + 0.8F * Mth.sin(tempo * 0.6F) : 0;
		float giro = (float) Math.toRadians(-lado * (giroBase + (1 - e) * 55));
		float xc = lado * ((0.36F - 0.24F * livro) * hw + (1 - e) * 1.6F * hw), zc = DIST + (1 - e) * 0.6F;
		float cos = Mth.cos(giro), sin = Mth.sin(giro);
		saida.set(xc + cos * xl - sin * zl, yl, zc + sin * xl + cos * zl);
	}

	private static float aspecto() {
		RenderTarget main = Minecraft.getInstance().gameRenderer.mainRenderTarget();
		return (float) main.width / Math.max(1, main.height);
	}

	/** Coleta do mundo: o painel como geometria com a textura da GUI. */
	static void desenhar(LevelRenderContext ctx) {
		if (!pronto || !temCamera || textura == null || !Cena.ativo()) return;
		int alfa = (int) (255 * Cena.suave(Math.min(1, Cena.progresso() * 2)));
		if (alfa <= 0) return;
		Vector3f[] cimaMundo = new Vector3f[COLUNAS + 1], baixoMundo = new Vector3f[COLUNAS + 1];
		for (int i = 0; i <= COLUNAS; i++) {
			cimaMundo[i] = mundo(topo[i]);
			baixoMundo[i] = mundo(base[i]);
		}
		itemForaDoPainel(ctx);
		ctx.submitNodeCollector().submitCustomGeometry(ctx.poseStack(), TIPO, (pose, vc) -> {
			for (int i = 0; i < COLUNAS; i++) {
				float s0 = (float) i / COLUNAS, s1 = (float) (i + 1) / COLUNAS;
				vertice(vc, pose, cimaMundo[i], s0, 0, alfa);
				vertice(vc, pose, baixoMundo[i], s0, 1, alfa);
				vertice(vc, pose, baixoMundo[i + 1], s1, 1, alfa);
				vertice(vc, pose, cimaMundo[i + 1], s1, 0, alfa);
			}
		});
	}

	private static void vertice(VertexConsumer vc, PoseStack.Pose pose, Vector3f p, float s, float t, int alfa) {
		vc.addVertex(pose, p).setUv(s, 1 - t).setColor(255, 255, 255, alfa); // textura de render tem o y de baixo para cima
	}

	/** Espaço da câmera para mundo relativo à câmera. */
	private static Vector3f mundo(Vector3f c) {
		return new Vector3f(direita).mul(c.x).add(new Vector3f(cima).mul(c.y)).add(new Vector3f(frente).mul(c.z));
	}

	/** O contrário do mouse: ponto da GUI (fração 0..1) para a fração da janela onde ele aparece no painel (usado no teste). */
	static Vector2f naJanela(float s, float t) {
		float aspecto = aspecto();
		float hh = (float) Math.tan(Math.toRadians(fov) / 2), hw = hh * aspecto;
		Vector3f p = new Vector3f();
		ponto(s, t, aspecto, p);
		return new Vector2f((p.x / (p.z * hw) + 1) / 2, (1 - p.y / (p.z * hh)) / 2);
	}

	// ---------- mouse ----------

	/** O último mouse caiu fora do painel; raio = onde ele cruza o plano do painel (espaço da câmera). */
	private static boolean fora;
	private static final Vector3f raio = new Vector3f();
	private static final net.minecraft.client.renderer.item.ItemStackRenderState itemNaMao = new net.minecraft.client.renderer.item.ItemStackRenderState();

	/**
	 * Mouse (fração da janela, 0..1) para a posição na GUI original: raio da câmera contra cada coluna da malha do
	 * quadro. Fora do painel, segue pelo plano da coluna mais perto (a posição fica fora da tela, mas contínua: o
	 * boneco do inventário continua seguindo o mouse e o item carregado é desenhado no mundo por {@link #desenhar}).
	 */
	static Vector2f mouse(double fx, double fy, int guiW, int guiH) {
		float hh = (float) Math.tan(Math.toRadians(fov) / 2), hw = hh * aspecto();
		float dx = (float) (fx * 2 - 1) * hw, dy = (float) (1 - fy * 2) * hh;
		Vector3f eu = new Vector3f(), ev = new Vector3f(), n = new Vector3f(), rel = new Vector3f();
		int melhor = -1;
		float melhorU = 0, melhorV = 0, melhorDist = Float.MAX_VALUE, melhorK = 0;
		for (int i = 0; i < COLUNAS; i++) {
			Vector3f a = topo[i];
			topo[i + 1].sub(a, eu);
			base[i].sub(a, ev);
			eu.cross(ev, n);
			float den = n.x * dx + n.y * dy + n.z;
			if (Math.abs(den) < 1e-6F) continue;
			float k = n.dot(a) / den;
			if (k <= 0) continue;
			rel.set(dx * k, dy * k, k).sub(a);
			float u = rel.dot(eu) / eu.lengthSquared(), v = rel.dot(ev) / ev.lengthSquared();
			float foraU = u < 0 ? -u : Math.max(0, u - 1), foraV = v < 0 ? -v : Math.max(0, v - 1);
			float dist = foraU * eu.length() + foraV * ev.length();
			if (dist < melhorDist) {
				melhorDist = dist;
				melhor = i;
				melhorU = u;
				melhorV = v;
				melhorK = k;
			}
			if (dist == 0) break;
		}
		if (melhor < 0) {
			fora = true;
			raio.set(dx, dy, 1).mul(DIST);
			return new Vector2f(-10000, -10000);
		}
		fora = melhorDist > 0;
		raio.set(dx * melhorK, dy * melhorK, melhorK);
		return new Vector2f((melhor + melhorU) / COLUNAS * guiW, melhorV * guiH);
	}

	/** Item preso no mouse fora do painel: desenhado de frente para a câmera onde o ponteiro cruza o plano do painel. */
	private static void itemForaDoPainel(LevelRenderContext ctx) {
		Minecraft mc = Minecraft.getInstance();
		if (!fora || mc.player == null || !emUso()) return;
		net.minecraft.world.item.ItemStack item = mc.player.containerMenu.getCarried();
		if (item.isEmpty()) return;
		mc.getItemModelResolver().updateForTopItem(itemNaMao, item, net.minecraft.world.item.ItemDisplayContext.GUI, mc.level, mc.player, 0);
		Vector3f p = mundo(raio);
		float hh = DIST * (float) Math.tan(Math.toRadians(fov) / 2);
		float tam = 2 * hh * TAMANHO * 16F / Math.max(1, mc.getWindow().getGuiScaledHeight()) * (raio.z / DIST); // um espaço de inventário
		PoseStack pose = ctx.poseStack();
		pose.pushPose();
		pose.translate(p.x, p.y, p.z);
		pose.mulPose(new org.joml.Matrix4f(new org.joml.Matrix3f(direita, cima, new Vector3f(frente).negate())));
		pose.scale(tam, tam, tam);
		itemNaMao.submit(pose, ctx.submitNodeCollector(), 0xF000F0, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0);
		pose.popPose();
	}
}
