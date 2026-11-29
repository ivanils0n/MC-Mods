package io.github.ivanils0n.interfaceanimada;

import io.github.ivanils0n.interfaceanimada.mixin.LivroAccessor;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.*;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;

import java.util.Arrays;

import static io.github.ivanils0n.interfaceanimada.Corpo.*;

/**
 * A cena: ao abrir a tela de um bloco o personagem caminha até ele, faz a pose do bloco e a câmera gira até a frente;
 * no inventário ele fica pensando e segue o mouse com a cabeça. Funciona em primeira e terceira pessoa. Tudo só no
 * cliente: o jogador de verdade não se move.
 */
public final class Cena {
	public enum Pose { BANCADA, FORNO, BAU, BIGORNA, MAGIA, INVENTARIO }

	/** Câmera no fim do giro: ângulo em volta do jogador (180 = de frente), distância, altura e quanto desviar para o lado. */
	private record Angulo(double graus, double dist, double altura, double lado) {}

	private static Angulo angulo(Pose p) {
		return switch (p) {
			case BANCADA -> new Angulo(180, 2.7, -0.25, 0.8);   // do outro lado da mesa, um pouco abaixo
			case FORNO -> new Angulo(95, 2.5, -0.7, 0.6);       // baixa e de lado, com o fogo no quadro
			case BIGORNA -> new Angulo(100, 2.6, -0.15, 0.8);   // de lado, para ver a martelada
			case BAU -> new Angulo(125, 2.6, 0.35, 0.7);        // de lado e um pouco acima: ajoelhado olhando dentro do baú
			case MAGIA -> new Angulo(135, 2.8, -0.8, 0.8);      // de baixo para cima
			case INVENTARIO -> new Angulo(180, 2.1, -0.1, 0.7);
		};
	}

	/** Distância do centro do bloco até onde o personagem fica. */
	private static double perto(Pose p) {
		return switch (p) {
			case BANCADA -> 0.95;
			case FORNO -> 1.15;
			case BIGORNA -> 1.25;
			case BAU -> 1.0;
			default -> 1.4;
		};
	}

	private static final float ABRIR_S = 0.8F, FECHAR_S = 0.35F, POSE_S = 0.35F, REACAO_S = 0.75F, VELOCIDADE_ANDAR = 3.2F, AGACHA = 0.45F, AJOELHA = 0.37F, VIRAR_S = 0.9F, MAO_S = 0.75F;
	private static final RandomSource RANDOM = RandomSource.create();
	/** Marca o estado do jogador local no mundo (não o boneco da tela de inventário). */
	private static final RenderStateDataKey<Boolean> MEU = RenderStateDataKey.create(() -> "interfaceanimada:meu");

	private static Screen tela;
	private static Pose pose = Pose.BANCADA;
	private static BlockPos blocoPos;
	private static Vec3 bloco;           // centro do bloco
	private static Vec3 palco;           // onde os pés do personagem param (null: não anda)
	private static float andarS;         // duração da caminhada
	private static float progresso;      // giro da câmera 0..1
	private static float tempo;          // segundos desde que abriu
	private static float reacao = -1;    // segundos desde a última reação (-1: nenhuma)
	private static boolean impacto;      // a martelada da reação já bateu
	private static boolean guardando;    // no baú: o clique foi para guardar (item vindo do inventário)
	private static float maoT = -1;      // segundos desde que a mão foi pôr/tirar um item (-1: parada)
	// giro do inventário: yaw do corpo ao abrir, progresso do tempo e do corpo (0..1), total, yaw atual e quanto falta
	private static float giroAtraso, giroDur = VIRAR_S, giroDe, giroK = 1, giroCorpo = 1, giroTotal, giroAtual, giroFalta;
	private static int nivel;            // altura do bloco: 0 baixo (agacha/ajoelha/debruça), 1 no peito, 2 acima da cabeça
	private static Angulo angAtual = angulo(Pose.BANCADA); // ângulo escolhido para esta cena (desvia de paredes)
	private static float tremor;
	private static float livro;          // livro de receitas aberto 0..1 (suave)
	private static int ultimoFundido = -1;
	private static long ultimo;
	private static Vec3 camPos = Vec3.ZERO;
	private static final float[] alvo = new float[N], neutro = new float[N];
	/** Extraindo o boneco da tela de inventário. */
	public static boolean preview;

	private Cena() {}

	// ---------- abrir / fechar ----------

	static Pose poseDe(Screen s) {
		if (s instanceof InventoryScreen || s instanceof CreativeModeInventoryScreen) return Pose.INVENTARIO;
		if (s instanceof AbstractFurnaceScreen<?>) return Pose.FORNO;
		if (s instanceof ContainerScreen || s instanceof ShulkerBoxScreen || s instanceof HopperScreen || s instanceof DispenserScreen) return Pose.BAU;
		if (s instanceof AnvilScreen || s instanceof SmithingScreen || s instanceof GrindstoneScreen) return Pose.BIGORNA;
		if (s instanceof EnchantmentScreen || s instanceof BrewingStandScreen || s instanceof LecternScreen || s instanceof BeaconScreen) return Pose.MAGIA;
		return Pose.BANCADA;
	}

	/** Telas de bloco olhando para ele (não telas de entidades) e o inventário (sobrevivência e criativo). */
	static boolean quer(Screen s) {
		Minecraft mc = Minecraft.getInstance();
		if (!(s instanceof AbstractContainerScreen<?>) || mc.player == null || mc.level == null) return false;
		Pose p = poseDe(s);
		if (InterfaceAnimada.opcoes.desligadas.contains(p.name())) return false;
		return p == Pose.INVENTARIO || mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK;
	}

	/** No init da tela: começa a cena (uma vez por tela). A tela em si vai para o painel 3D ({@link Painel}). */
	public static void abriu(Screen s) {
		if (s != tela && quer(s)) {
			comecar(s);
			angAtual = escolherAngulo();
		}
	}

	private static void comecar(Screen s) {
		Minecraft mc = Minecraft.getInstance();
		nivel = 0;
		maoT = -1;
		giroDe = mc.player.yBodyRot;
		giroAtraso = 0;
		giroK = 0;
		camPos = mc.gameRenderer.mainCamera().position();
		Painel.pronto = false;
		boolean continua = tela != null && progresso > 0;
		tela = s;
		pose = poseDe(s);
		tempo = 0;
		reacao = -1;
		ultimoFundido = -1;
		palco = null;
		andarS = 0;
		if (!continua) {
			progresso = 0;
			livro = 0;
			Corpo.zerar();
		}
		if (pose == Pose.INVENTARIO || !(mc.hitResult instanceof BlockHitResult hit)) {
			blocoPos = null;
			bloco = null;
			return;
		}
		blocoPos = hit.getBlockPos();
		bloco = Vec3.atCenterOf(blocoPos);
		Vec3 pes = mc.player.position();
		double alto = bloco.y - pes.y;
		nivel = alto < 1.1 ? 0 : alto < 2.3 ? 1 : 2;
		Vec3 dir = new Vec3(pes.x - bloco.x, 0, pes.z - bloco.z);
		if (dir.lengthSqr() < 1e-4) return;
		dir = dir.normalize();
		double longe = perto(pose) + (nivel == 2 ? 0.6 : 0); // bloco alto: fica um pouco mais longe para olhar para cima
		Vec3 destino = new Vec3(bloco.x + dir.x * longe, pes.y, bloco.z + dir.z * longe);
		double d = destino.subtract(pes).horizontalDistance();
		// montado, nadando ou no ar: fica onde está (a caminhada seria só visual e ficaria estranha)
		if (!InterfaceAnimada.opcoes.andar || d < 0.4 || !livre(destino) || mc.player.isPassenger() || !mc.player.onGround() || mc.player.isInWater()) return;
		palco = destino;
		andarS = Math.min(1.6F, (float) d / VELOCIDADE_ANDAR);
	}

	/** O personagem cabe ali (pés e cabeça sem colisão). */
	private static boolean livre(Vec3 pes) {
		Minecraft mc = Minecraft.getInstance();
		BlockPos p = BlockPos.containing(pes);
		return mc.level.getBlockState(p).getCollisionShape(mc.level, p).isEmpty()
			&& mc.level.getBlockState(p.above()).getCollisionShape(mc.level, p.above()).isEmpty();
	}

	/** A tela aberta é a da cena. */
	public static boolean naTela() {
		Screen s = Minecraft.getInstance().gui.screen();
		return s != null && s == tela;
	}

	public static boolean ativo() {
		return progresso > 0;
	}

	/** Tecla de pular dentro da tela (menos quando digitando). */
	public static boolean tecla(Screen s, net.minecraft.client.input.KeyEvent e) {
		if (s != tela || !InterfaceAnimada.PULAR.matches(e) || s.getFocused() instanceof EditBox) return false;
		float v = InterfaceAnimada.opcoes.velocidade;
		progresso = 1;
		tempo = Math.max(tempo, andarS / v + POSE_S / v);
		if (pose == Pose.INVENTARIO) tempo = Math.max(tempo, (giroAtraso + giroDur) / v);
		return true;
	}

	// ---------- tempo ----------

	static float suave(float t) {
		t = Mth.clamp(t, 0, 1);
		return t * t * (3 - 2 * t);
	}

	static float progresso() {
		return progresso;
	}

	static float tempo() {
		return tempo;
	}

	/** Livro de receitas aberto (0..1, suave): o painel e o personagem abrem espaço para ele. */
	static float livro() {
		return livro;
	}

	/** Quanto da caminhada já foi (1 sem caminhada). */
	private static float andado() {
		return andarS <= 0 ? 1 : Mth.clamp(tempo * InterfaceAnimada.opcoes.velocidade / andarS, 0, 1);
	}

	/** Mistura da pose do bloco: começa ao chegar e some junto com a câmera ao fechar. */
	private static float misturaPose() {
		// inventário: as mãos vão para a cintura só na segunda metade do giro
		if (pose == Pose.INVENTARIO) return Math.min(suave(progresso), suave((tempo * InterfaceAnimada.opcoes.velocidade - giroAtraso - giroDur * 0.5F) / (giroDur * 0.5F)));
		float chegou = suave((tempo * InterfaceAnimada.opcoes.velocidade - andarS) / POSE_S);
		return Math.min(chegou, suave(progresso));
	}

	/** Deslocamento do personagem desenhado em relação ao de verdade. */
	private static Vec3 deslocamento(Vec3 real) {
		if (palco == null || !ativo()) return Vec3.ZERO;
		float s = suave(andado()) * (naTela() ? 1 : suave(progresso));
		return new Vec3((palco.x - real.x) * s, 0, (palco.z - real.z) * s);
	}

	/** Fase da reação 0..1, ou -1. */
	private static float fase() {
		return reacao < 0 ? -1 : reacao / REACAO_S;
	}

	// ---------- reações e partículas ----------

	static void reagir() {
		if (!naTela() || pose == Pose.INVENTARIO) return;
		reacao = 0;
		impacto = false;
		Minecraft mc = Minecraft.getInstance();
		if (bloco == null || !InterfaceAnimada.opcoes.particulas) return;
		switch (pose) {
			case MAGIA -> {
				nuvem(ParticleTypes.END_ROD, bloco.add(0, 1.2, 0), 8, 0.3, 0.08);
				for (int i = 0; i < 40; i++) mc.level.addParticle(ParticleTypes.ENCHANT, bloco.x, bloco.y + 1.2, bloco.z, RANDOM.nextGaussian() * 1.5, RANDOM.nextDouble() * 1.5, RANDOM.nextGaussian() * 1.5);
				if (InterfaceAnimada.opcoes.tremor) tremor = Math.max(tremor, 0.35F);
			}
			case FORNO -> nuvem(ParticleTypes.SMOKE, cabeca().add(frente().scale(0.35)), 6, 0.1, 0.03);
			default -> {}
		}
	}

	/** Clique num espaço: pegar o resultado (craft, bigorna, fornalha...) faz o personagem reagir; no baú, qualquer clique. */
	public static void clicou(Slot slot) {
		if (slot == null || !naTela()) return;
		guardando = slot.container instanceof net.minecraft.world.entity.player.Inventory;
		boolean resultado = slot.hasItem() && (slot.container instanceof ResultContainer || slot instanceof ResultSlot || slot instanceof FurnaceResultSlot);
		if (resultado && pose != Pose.BAU) {
			reagir();
			return;
		}
		// pôr ou tirar um item do bloco: a mão direita vai até ele (menos na bancada e no inventário)
		boolean comItem = slot.hasItem() || !Minecraft.getInstance().player.containerMenu.getCarried().isEmpty();
		if (comItem && pose != Pose.BANCADA && pose != Pose.INVENTARIO) maoT = 0;
	}

	/** A mão vai pôr (guardar) ou tirar um item do bloco (também usado no teste). */
	static void mao(boolean guardar) {
		guardando = guardar;
		maoT = 0;
	}

	/** Botões da tela (encantar). */
	public static void botao() {
		if (pose == Pose.MAGIA) reagir();
	}

	/** Uma vez por tick: partículas e fornalha terminando. */
	static void tick() {
		Minecraft mc = Minecraft.getInstance();
		if (!ativo() || mc.level == null || mc.player == null) return;
		if (naTela() && tela instanceof AbstractFurnaceScreen<?> f && f.getMenu() instanceof AbstractFurnaceMenu m) {
			int n = m.getSlot(2).getItem().getCount();
			if (ultimoFundido >= 0 && n > ultimoFundido) reagir();
			ultimoFundido = n;
		}
		if (!InterfaceAnimada.opcoes.particulas || bloco == null || misturaPose() < 0.5F) return;
		BlockState st = mc.level.getBlockState(blocoPos);
		switch (pose) {
			case FORNO -> {
				if (st.hasProperty(AbstractFurnaceBlock.LIT) && st.getValue(AbstractFurnaceBlock.LIT)) {
					Direction face = st.getValue(AbstractFurnaceBlock.FACING);
					Vec3 boca = bloco.add(face.getStepX() * 0.55, -0.2, face.getStepZ() * 0.55);
					if (RANDOM.nextInt(3) == 0) mc.level.addParticle(ParticleTypes.SMALL_FLAME, boca.x + RANDOM.nextGaussian() * 0.12, boca.y, boca.z + RANDOM.nextGaussian() * 0.12, 0, 0.01, 0);
					if (RANDOM.nextInt(5) == 0) mc.level.addParticle(ParticleTypes.SMOKE, bloco.x, bloco.y + 0.55, bloco.z, 0, 0.04, 0);
				}
			}
			case MAGIA -> {
				// das mãos para o bloco
				Vec3 maos = cabeca().add(frente().scale(0.45)).add(0, -0.25, 0);
				for (int i = 0; i < 2; i++) {
					Vec3 de = maos.add(RANDOM.nextGaussian() * 0.25, RANDOM.nextGaussian() * 0.2, RANDOM.nextGaussian() * 0.25);
					mc.level.addParticle(ParticleTypes.ENCHANT, bloco.x, bloco.y + 0.8, bloco.z, de.x - bloco.x, de.y - bloco.y - 0.8, de.z - bloco.z);
				}
			}
			default -> {}
		}
	}

	private static void nuvem(ParticleOptions p, Vec3 c, int n, double espalha, double vel) {
		Minecraft mc = Minecraft.getInstance();
		for (int i = 0; i < n; i++) {
			mc.level.addParticle(p, c.x + RANDOM.nextGaussian() * espalha, c.y + RANDOM.nextGaussian() * espalha * 0.5, c.z + RANDOM.nextGaussian() * espalha,
				RANDOM.nextGaussian() * vel, Math.abs(RANDOM.nextGaussian()) * vel, RANDOM.nextGaussian() * vel);
		}
	}

	/** A martelada bate na bigorna: som, faíscas e tremor. */
	private static void bater() {
		impacto = true;
		if (InterfaceAnimada.opcoes.tremor) tremor = Math.max(tremor, 0.6F);
		if (bloco == null) return;
		Minecraft mc = Minecraft.getInstance();
		mc.level.playLocalSound(blocoPos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.45F, 0.95F + RANDOM.nextFloat() * 0.3F, false);
		if (!InterfaceAnimada.opcoes.particulas) return;
		Vec3 topo = bloco.add(0, 0.5, 0);
		for (int i = 0; i < 12; i++) mc.level.addParticle(ParticleTypes.ELECTRIC_SPARK, topo.x, topo.y, topo.z, RANDOM.nextGaussian() * 0.25, RANDOM.nextDouble() * 0.3, RANDOM.nextGaussian() * 0.25);
		nuvem(ParticleTypes.CRIT, topo, 6, 0.15, 0.2);
	}

	/** O soco na bancada: som de madeira, partículas e um tremor leve. */
	private static void socou() {
		impacto = true;
		if (InterfaceAnimada.opcoes.tremor) tremor = Math.max(tremor, 0.25F);
		if (bloco == null) return;
		Minecraft mc = Minecraft.getInstance();
		mc.level.playLocalSound(blocoPos, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.8F, 0.8F + RANDOM.nextFloat() * 0.2F, false);
		if (InterfaceAnimada.opcoes.particulas) nuvem(ParticleTypes.HAPPY_VILLAGER, bloco.add(0, 0.6, 0), 8, 0.35, 0.05);
	}

	/** Olhos do personagem desenhado. */
	private static Vec3 cabeca() {
		Minecraft mc = Minecraft.getInstance();
		Vec3 p = palco != null ? palco : mc.player.position();
		return p.add(0, mc.player.getEyeHeight() - Corpo.atual[DESCE], 0);
	}

	/** Para onde o personagem olha (horizontal): para o bloco, ou para onde o jogador olha. */
	private static Vec3 frente() {
		Minecraft mc = Minecraft.getInstance();
		Vec3 p = palco != null ? palco : mc.player.position();
		if (bloco != null) {
			Vec3 d = new Vec3(bloco.x - p.x, 0, bloco.z - p.z);
			if (d.lengthSqr() > 1e-4) return d.normalize();
		}
		double rad = Math.toRadians(mc.player.getYRot());
		return new Vec3(-Math.sin(rad), 0, Math.cos(rad));
	}

	private static float yawPara(Vec3 d) {
		return (float) Math.toDegrees(Math.atan2(-d.x, d.z));
	}

	private static float pitchPara(Vec3 d) {
		return (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance()));
	}

	// ---------- câmera ----------

	/**
	 * Uma vez por quadro, depois da câmera vanilla (primeira ou terceira pessoa): avança o tempo, a mola do corpo e
	 * devolve {x, y, z, yaw, pitch}, ou null.
	 */
	public static float[] camera(Vec3 vanilla, float yaw0, float pitch0) {
		Minecraft mc = Minecraft.getInstance();
		long agora = System.nanoTime();
		float dt = ultimo == 0 ? 0 : Math.min(0.1F, (agora - ultimo) / 1e9F);
		ultimo = agora;
		float v = InterfaceAnimada.opcoes.velocidade;
		boolean aberta = naTela();
		if (!aberta && progresso <= 0) tela = null;
		progresso = Mth.clamp(progresso + (aberta ? dt * v / ABRIR_S : -dt / FECHAR_S), 0, 1);
		if (aberta) tempo += dt;
		if (reacao >= 0) reacao += dt;
		if (maoT >= 0 && (maoT += dt) > MAO_S) maoT = -1;
		if (fase() > 1) reacao = -1;
		tremor *= (float) Math.exp(-dt * 6);
		livro += ((livroAberto() ? 1 : 0) - livro) * Math.min(1, dt * 8);
		if (progresso <= 0 || mc.player == null) return null;

		float r = fase();
		boolean rapido = (pose == Pose.BIGORNA || pose == Pose.BANCADA) && r > 0.25F && r < 0.5F;
		atualizarGiro();
		Corpo.seguir(alvoCorpo(), dt, rapido ? 0.045F : 0.1F);
		if (pose == Pose.BIGORNA && r >= 0.4F && !impacto) bater();
		if (pose == Pose.BANCADA && r >= 0.42F && !impacto) socou();
		if (!cameraMovida()) {
			camPos = vanilla;
			return null;
		}

		float e = suave(progresso);
		Angulo a = angAtual;
		float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
		Vec3 olho = mc.player.getEyePosition(pt);
		Vec3 centro = olho.add(deslocamento(mc.player.getPosition(pt))).add(0, -Corpo.atual[DESCE], 0);
		Vec3 f = frente();
		// gira em volta do personagem de trás (0) até o ângulo da pose, se afastando aos poucos
		double ang = Math.toRadians(a.graus) * e, raio = a.dist * Math.min(1, e * 2); // afasta rápido, depois só gira
		Vec3 tras = f.scale(-raio);
		Vec3 off = new Vec3(tras.x * Math.cos(ang) - tras.z * Math.sin(ang), a.altura * e, tras.x * Math.sin(ang) + tras.z * Math.cos(ang));
		if (InterfaceAnimada.opcoes.respirar) off = off.add(0, 0.03 * Mth.sin(tempo * 1.3F) * e, 0);
		// em terceira pessoa a câmera sai de onde ela já está (atrás ou na frente), não dos olhos
		Vec3 pos = semParede(centro, centro.add(off)).add(vanilla.subtract(olho).scale(1 - e));
		// olha para o lado do personagem: ele fica de um lado do quadro e a tela do outro (mais ainda com o livro aberto)
		// com a câmera atrás do personagem (por cima do ombro) o lado do quadro inverte
		double atras = Math.cos(Math.toRadians(a.graus)) > 0.3 ? -1 : 1;
		Vec3 lateral = new Vec3(f.z, 0, -f.x).scale(a.lado * (1 + 0.9 * livro) * e * atras * (InterfaceAnimada.opcoes.direita ? 1 : -1));
		Vec3 d = centro.add(lateral).subtract(pos);
		float yaw = d.lengthSqr() < 1e-4 ? yaw0 : Mth.rotLerp(Math.min(1, e * 3), yaw0, yawPara(d));
		float pitch = Mth.lerp(e, pitch0, pitchPara(d));
		if (InterfaceAnimada.opcoes.respirar) yaw += 0.5F * Mth.sin(tempo * 0.7F) * e;
		if (tremor > 0.01F) {
			yaw += tremor * 3 * Mth.sin(tempo * 53);
			pitch += tremor * 3 * Mth.cos(tempo * 47);
		}
		camPos = pos;
		return new float[] {(float) pos.x, (float) pos.y, (float) pos.z, yaw, pitch};
	}

	/** A câmera da cena está ligada (opção de câmera diferente de desligada). */
	public static boolean cameraMovida() {
		return InterfaceAnimada.opcoes.camera != InterfaceAnimada.ModoCamera.DESLIGADA;
	}

	/**
	 * Giro do inventário (uma vez por quadro, antes do esqueleto): o corpo sai do yaw que tinha ao abrir e vai até ficar
	 * de frente para a câmera; começa um pouco depois da cabeça e passa um tiquinho do ponto antes de assentar.
	 */
	private static void atualizarGiro() {
		Minecraft mc = Minecraft.getInstance();
		if (pose != Pose.INVENTARIO || mc.player == null) return;
		// alvo fixo: para onde a câmera vai terminar (não a câmera no meio do caminho, que faria o giro correr atrás dela)
		float alvoYaw = yawPara(orbita(frente(), angAtual.graus, 1, 0)) + (InterfaceAnimada.opcoes.direita ? -12 : 12);
		giroDur = 0.4F + 0.4F * Math.min(1, Math.abs(Mth.wrapDegrees(alvoYaw - giroDe)) / 180); // meia-volta ~0,8 s, giros pequenos mais rápidos
		giroK = Mth.clamp((tempo * InterfaceAnimada.opcoes.velocidade - giroAtraso) / giroDur, 0, 1);
		float x = suave((giroK - 0.12F) / 0.88F), y = x - 1;
		giroCorpo = 1 + 2.2F * y * y * y + 1.2F * y * y; // sai devagar e passa ~5% do ponto no fim
		giroTotal = Mth.wrapDegrees(alvoYaw - giroDe);
		giroAtual = giroDe + giroTotal * giroCorpo;
		giroFalta = Mth.wrapDegrees(alvoYaw - giroAtual);
	}

	private static boolean livroAberto() {
		return naTela() && tela instanceof AbstractRecipeBookScreen<?> && ((LivroAccessor) tela).interfaceanimada$livro().isVisible();
	}

	/** Deslocamento da câmera em volta do personagem: de trás (0°) girando até o ângulo, na distância e altura dadas. */
	private static Vec3 orbita(Vec3 f, double graus, double dist, double altura) {
		double ang = Math.toRadians(graus);
		Vec3 tras = f.scale(-dist);
		return new Vec3(tras.x * Math.cos(ang) - tras.z * Math.sin(ang), altura, tras.x * Math.sin(ang) + tras.z * Math.cos(ang));
	}

	/**
	 * Ângulo da cena: o da pose, se nada atrapalha a vista do personagem; senão por cima do ombro (do lado do
	 * personagem no quadro, depois o outro), o lado oposto da pose e, por último, de cima.
	 */
	private static Angulo escolherAngulo() {
		Minecraft mc = Minecraft.getInstance();
		InterfaceAnimada.Opcoes o = InterfaceAnimada.opcoes;
		Angulo base = angulo(pose);
		if (mc.player == null || mc.level == null) return base;
		Vec3 pes = palco != null ? palco : mc.player.position();
		Vec3 cabeca = pes.add(0, mc.player.getEyeHeight() - (pose == Pose.FORNO ? AGACHA : (pose == Pose.BAU ? AJOELHA : 0)) * (nivel == 0 ? 1 : 0), 0);
		Vec3 f = frente(), direita = new Vec3(-f.z, 0, f.x);
		double lado = o.direita ? 1 : -1;
		// inventário (primeira pessoa ou terceira de costas): a câmera vai para trás e o personagem dá a volta até ficar de frente para ela
		if (pose == Pose.INVENTARIO && mc.options.getCameraType() != net.minecraft.client.CameraType.THIRD_PERSON_FRONT && (o.camera == InterfaceAnimada.ModoCamera.AUTO || o.camera == InterfaceAnimada.ModoCamera.POSE))
			base = new Angulo(0, 2.6, 0.1, 0.7);
		Angulo[] opcoes = switch (o.camera) {
			case POSE -> new Angulo[] {base};
			case OMBRO_DIREITO -> new Angulo[] {ombro(f, direita, 1)};
			case OMBRO_ESQUERDO -> new Angulo[] {ombro(f, direita, -1)};
			default -> new Angulo[] {base, ombro(f, direita, lado), ombro(f, direita, -lado),
				new Angulo(-base.graus, base.dist, base.altura, base.lado), new Angulo(base.graus, base.dist * 0.8, 1.5, base.lado * 0.8)};
		};
		// o modo escolhido, se nada atrapalha; senão procura em volta o ângulo com mais espaço livre
		Angulo melhor = null;
		double espaco = -1;
		for (int i = 0; i < opcoes.length + 24; i++) {
			Angulo a = i < opcoes.length ? opcoes[i] : new Angulo((i - opcoes.length) % 12 * 30, base.dist, (i - opcoes.length) < 12 ? 0.3 : 1.3, 0.7);
			a = new Angulo(a.graus, a.dist * o.distCamera, a.altura + o.alturaCamera, a.lado);
			Vec3 cam = cabeca.add(orbita(f, a.graus, a.dist, a.altura));
			double livre = Math.min(distLivre(cabeca, cam), distLivre(cabeca.add(0, -0.7, 0), cam));
			double total = cam.distanceTo(cabeca);
			if (livre >= total - 0.01) return a;
			if (livre > espaco) {
				espaco = livre;
				melhor = new Angulo(a.graus, livre * 0.9, a.altura * livre / total, a.lado);
			}
		}
		// tudo apertado: de cima, para a câmera nunca ficar dentro da cabeça do personagem
		return espaco >= 1.2 ? melhor : new Angulo(180, 0.6, 2.0, 0.4);
	}

	/** Por cima do ombro: atrás do personagem, um pouco para o lado (sinal 1 = direita dele) e acima. */
	private static Angulo ombro(Vec3 f, Vec3 direita, double sinal) {
		double g = orbita(f, 28, 1, 0).dot(direita) * sinal > 0 ? 28 : -28;
		return new Angulo(g, 1.9, 0.35, 0.9);
	}

	/** Quanto dá para ir de um ponto ao outro sem bater em nada (o bloco aberto não conta). */
	private static double distLivre(Vec3 de, Vec3 para) {
		Minecraft mc = Minecraft.getInstance();
		Vec3 dir = para.subtract(de);
		double total = dir.length();
		if (total < 1e-3) return total;
		dir = dir.scale(1 / total);
		Vec3 inicio = de;
		for (int i = 0; i < 3; i++) {
			BlockHitResult hit = mc.level.clip(new ClipContext(inicio, para, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
			if (hit.getType() == HitResult.Type.MISS) return total;
			if (blocoPos == null || !hit.getBlockPos().equals(blocoPos)) return Math.max(0, hit.getLocation().distanceTo(de) - 0.3);
			inicio = hit.getLocation().add(dir.scale(1.5));
			if (inicio.distanceTo(de) >= total) return total;
		}
		return total;
	}

	/** FOV: fecha um pouco no fim do giro. */
	public static float fov(float fov) {
		return ativo() && cameraMovida() && InterfaceAnimada.opcoes.zoom ? fov * (1 - 0.12F * suave(progresso)) : fov;
	}

	/** Não atravessa paredes; o bloco aberto (entre o personagem e a câmera) é ignorado. */
	private static Vec3 semParede(Vec3 de, Vec3 para) {
		Minecraft mc = Minecraft.getInstance();
		Vec3 dir = para.subtract(de);
		if (dir.lengthSqr() < 1e-6) return para;
		dir = dir.normalize();
		Vec3 inicio = de;
		for (int i = 0; i < 2; i++) {
			BlockHitResult hit = mc.level.clip(new ClipContext(inicio, para, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
			if (hit.getType() == HitResult.Type.MISS) return para;
			if (blocoPos == null || !hit.getBlockPos().equals(blocoPos)) return hit.getLocation().subtract(dir.scale(0.25));
			inicio = hit.getLocation().add(dir.scale(1.5));
		}
		return para;
	}

	/** Mouse com a tela no painel 3D: devolve a posição dentro da tela original (null: sem painel). */
	public static Vector2f mouse(double fracX, double fracY, int guiW, int guiH) {
		return Painel.emUso() && Painel.pronto ? Painel.mouse(fracX, fracY, guiW, guiH) : null;
	}

	// ---------- corpo ----------

	/**
	 * Alvo de cada junta neste quadro: em pé (com a caminhada por cima) misturado com a pose do bloco, que tem respiração,
	 * troca de peso entre as pernas, gestos parados e a reação. A mola em {@link Corpo} suaviza tudo.
	 */
	private static float[] alvoCorpo() {
		float t = tempo, r = fase(), p = misturaPose();
		float[] n = neutro, a = alvo;
		Arrays.fill(n, 0);
		Arrays.fill(a, 0);
		n[OD_Z] = 0.06F;
		n[OE_Z] = -0.06F;
		float anda = palco != null && andado() < 1 ? Math.min(1, (1 - andado()) * 6) * suave(progresso) : 0;
		if (anda > 0) {
			float ph = t * InterfaceAnimada.opcoes.velocidade * 9.5F, sn = Mth.sin(ph);
			n[QD_X] = 0.75F * sn * anda;
			n[QE_X] = -0.75F * sn * anda;
			n[JD] = (0.15F + 0.75F * Math.max(0, Mth.sin(ph - 1.6F))) * anda;
			n[JE] = (0.15F + 0.75F * Math.max(0, Mth.sin(ph + 1.54F))) * anda;
			n[OD_X] = -0.6F * sn * anda;
			n[OE_X] = 0.6F * sn * anda;
			n[CD] = n[CE] = 0.35F * anda;
			n[INCL] = 0.08F * anda;
			n[GIRO] = 0.08F * sn * anda;
			n[DESCE] = -0.03F * Math.abs(Mth.cos(ph)) * anda;
		}

		// respiração e peso trocando de perna (todas as poses)
		float resp = Mth.sin(t * 1.7F), peso = Mth.sin(t * 0.55F);
		a[INCL] = 0.02F * resp;
		a[OD_Z] = 0.03F * resp;
		a[OE_Z] = -0.03F * resp;
		a[LADO] = 0.03F * peso;
		a[QD_Z] = 0.03F * peso;
		a[QE_Z] = 0.03F * peso;
		a[JD] = 0.1F * Math.max(0, peso);
		a[JE] = 0.1F * Math.max(0, -peso);
		a[DESCE] = 0.01F * Math.abs(peso);
		a[CAB_Y] = 0.05F * Mth.sin(t * 0.7F) + 0.025F * Mth.sin(t * 1.9F); // a cabeça nunca fica parada de todo
		a[CAB_X] = 0.03F * Mth.sin(t * 1.1F + 0.5F);
		switch (pose) {
			case BANCADA -> {
				// inclinado com as mãos nas beiradas da mesa; a direita tamborila de vez em quando
				a[INCL] += 0.45F;
				a[OD_X] = -1.25F; a[OE_X] = -1.25F; a[OD_Z] += 0.38F; a[OE_Z] -= 0.38F;
				a[CD] = 0.3F + (Mth.sin(t * 0.8F) > 0.3F ? 0.25F * Math.max(0, Mth.sin(t * 11)) : 0); a[CE] = 0.3F;
				a[JD] += 0.15F; a[JE] += 0.15F; a[QD_X] = -0.12F; a[QE_X] = -0.12F; a[DESCE] += 0.04F;
				postura(a, true);
				if (r >= 0) socarMesa(a, r);
			}
			case FORNO -> {
				// agachado nos calcanhares, esfregando as mãos perto do fogo; quando funde, sopra as mãos
				a[DESCE] = AGACHA;
				a[QD_X] = -1.55F; a[QE_X] = -1.55F; a[QD_Y] = 0.25F; a[QE_Y] = -0.25F; a[QD_Z] = 0; a[QE_Z] = 0;
				a[JD] = 2.2F; a[JE] = 2.2F; a[LADO] = 0;
				a[INCL] += 0.35F;
				float esfrega = Mth.sin(t * 2.4F);
				a[OD_X] = -0.95F; a[OE_X] = -0.95F; a[CD] = 0.7F; a[CE] = 0.7F;
				a[OD_Y] = -0.15F + 0.22F * esfrega; a[OE_Y] = 0.15F - 0.22F * esfrega; a[OD_Z] += 0.1F; a[OE_Z] -= 0.1F;
				postura(a, true);
				if (r >= 0) {
					float k = Mth.sin(Mth.PI * r);
					a[OD_X] = Mth.lerp(k, a[OD_X], -1.35F); a[OE_X] = Mth.lerp(k, a[OE_X], -1.35F);
					a[CD] = Mth.lerp(k, a[CD], 2.0F); a[CE] = Mth.lerp(k, a[CE], 2.0F);
					a[OD_Y] = Mth.lerp(k, a[OD_Y], -0.55F); a[OE_Y] = Mth.lerp(k, a[OE_Y], 0.55F);
					a[INCL] = Mth.lerp(k, a[INCL], 0.15F);
				}
			}
			case BAU -> {
				// ajoelhado (joelho direito no chão, pé esquerdo à frente), mãos na beirada do baú olhando lá dentro
				a[DESCE] = AJOELHA;
				a[QD_X] = -0.1F; a[JD] = 1.55F; a[QE_X] = -1.5F; a[JE] = 1.55F; a[QD_Z] = 0.05F; a[QE_Z] = -0.05F; a[LADO] = 0;
				a[INCL] += 0.3F + 0.04F * Mth.sin(t * 1.1F);
				a[OD_X] = -1.15F; a[OE_X] = -1.15F; a[CD] = 0.35F; a[CE] = 0.35F; a[OD_Z] += 0.3F; a[OE_Z] -= 0.3F;
				postura(a, true);
			}
			case BIGORNA -> {
				// base firme com as pernas abertas, martelo erguido junto ao peito, a outra mão segurando a peça
				a[QD_Z] = 0.12F; a[QE_Z] = -0.12F; a[JD] += 0.25F; a[JE] += 0.25F; a[DESCE] += 0.05F;
				a[INCL] += 0.2F;
				a[OD_X] = -0.6F; a[CD] = 1.1F + 0.08F * Mth.sin(t * 2); a[OD_Z] += 0.04F;
				a[OE_X] = -0.75F; a[CE] = 0.7F; a[OE_Y] = 0.35F;
				postura(a, false);
				if (r >= 0) martelar(a, r);
			}
			case MAGIA -> {
				// flutuando de leve com os braços abertos ondulando como se puxasse as runas
				float o = Mth.sin(t * 1.5F), o2 = Mth.sin(t * 1.5F + Mth.PI);
				a[INCL] -= 0.08F; a[DESCE] = -0.04F - 0.03F * Mth.sin(t * 1.2F);
				a[OD_X] = -1.5F + 0.18F * o; a[OE_X] = -1.5F + 0.18F * o2; a[OD_Z] += 0.55F; a[OE_Z] -= 0.55F;
				a[CD] = 0.45F + 0.15F * Mth.sin(t * 1.5F + 1); a[CE] = 0.45F + 0.15F * Mth.sin(t * 1.5F + Mth.PI + 1);
				a[OD_Y] = 0.45F; a[OE_Y] = -0.45F; a[JD] += 0.05F; a[JE] += 0.05F;
				postura(a, false);
				if (r >= 0) {
					// ao encantar: abre os braços bem abertos, peito para fora, olhando para cima
					float k = Mth.sin(Mth.PI * Math.min(1, r * 1.3F));
					a[OD_X] = Mth.lerp(k, a[OD_X], -1.45F); a[OE_X] = Mth.lerp(k, a[OE_X], -1.45F);
					a[OD_Z] = Mth.lerp(k, a[OD_Z], 0.2F); a[OE_Z] = Mth.lerp(k, a[OE_Z], -0.2F);
					a[OD_Y] = Mth.lerp(k, a[OD_Y], 1.3F); a[OE_Y] = Mth.lerp(k, a[OE_Y], -1.3F); // braço para a frente abre girando em Y
					a[CD] = Mth.lerp(k, a[CD], 0.05F); a[CE] = Mth.lerp(k, a[CE], 0.05F);
					a[INCL] = Mth.lerp(k, a[INCL], -0.3F); a[DESCE] = Mth.lerp(k, a[DESCE], -0.18F); a[CAB_X] = -0.35F * k;
				}
			}
			case INVENTARIO -> {
				// mãos na cintura, apoiado numa perna, um pouco virado para a tela
				a[OD_X] = 0.35F; a[OD_Y] = -1.25F; a[OD_Z] = 0.7F; a[CD] = 1.5F;
				a[OE_X] = 0.35F; a[OE_Y] = 1.25F; a[OE_Z] = -0.7F; a[CE] = 1.5F;
				a[LADO] += 0.05F; a[QD_Z] += 0.05F; a[QE_Z] -= 0.03F; a[JE] += 0.28F; a[DESCE] += 0.02F;
				a[INCL] -= 0.04F; a[GIRO] = (InterfaceAnimada.opcoes.direita ? -0.08F : 0.08F);
				a[CAB_Z] = 0.05F * Mth.sin(t * 0.8F);
			}
		}
		if (maoT >= 0 && pose != Pose.INVENTARIO) maoNoBloco(a, maoT / MAO_S);
		for (int i = 0; i < N; i++) a[i] = Mth.lerp(p, n[i], a[i]);
		if (pose == Pose.INVENTARIO && giroK < 1) {
			// virando para a câmera: o pé do lado da curva sai primeiro e os passos acompanham o quanto o corpo já girou;
			// o tronco torce puxando o giro, o corpo inclina para dentro da curva e sobe/desce a cada passo, braços balançam
			float vel = Mth.sin(Mth.PI * Mth.clamp((giroK - 0.08F) / 0.92F, 0, 1)), sinal = Math.signum(giroTotal);
			float passos = Math.max(2, Math.abs(giroTotal) / 50F), ph = giroCorpo * passos * Mth.PI;
			float pd = Math.max(0, Mth.sin(ph)), pe = Math.max(0, -Mth.sin(ph));
			if (sinal < 0) { float tmp = pd; pd = pe; pe = tmp; }
			a[QD_X] -= 0.4F * pd * vel; a[JD] += 0.7F * pd * vel;
			a[QE_X] -= 0.4F * pe * vel; a[JE] += 0.7F * pe * vel;
			a[QD_Y] += sinal * 0.3F * vel * (pd - 0.5F * pe); a[QE_Y] += sinal * 0.3F * vel * (pe - 0.5F * pd);
			a[DESCE] += 0.035F * vel - 0.03F * (pd + pe) * vel;
			a[GIRO] = Mth.clamp(giroFalta * 0.012F, -0.6F, 0.6F);
			a[LADO] -= sinal * 0.08F * vel;
			float balanco = Mth.sin(ph);
			a[OD_X] = Mth.lerp(vel, a[OD_X], 0.35F * balanco); a[OE_X] = Mth.lerp(vel, a[OE_X], -0.35F * balanco);
			a[OD_Y] = Mth.lerp(vel, a[OD_Y], 0); a[OE_Y] = Mth.lerp(vel, a[OE_Y], 0);
			a[OD_Z] = Mth.lerp(vel, a[OD_Z], 0.15F); a[OE_Z] = Mth.lerp(vel, a[OE_Z], -0.15F);
			a[CD] = Mth.lerp(vel, a[CD], 0.35F + 0.15F * Math.max(0, balanco)); a[CE] = Mth.lerp(vel, a[CE], 0.35F + 0.15F * Math.max(0, -balanco));
		}
		return a;
	}

	/** Ângulo do ombro do personagem até o centro do bloco (radianos, positivo = para cima). */
	private static float elevacao() {
		Minecraft mc = Minecraft.getInstance();
		if (bloco == null || mc.player == null) return -0.4F;
		Vec3 pes = palco != null ? palco : mc.player.position();
		double ombro = pes.y + 1.4 - Corpo.atual[DESCE];
		return (float) Math.atan2(bloco.y - ombro, Math.max(0.3, new Vec3(bloco.x - pes.x, 0, bloco.z - pes.z).length()));
	}

	/**
	 * Bloco alto: sem agachar, ajoelhar ou debruçar. No peito (nível 1) fica em pé com as mãos na altura do bloco;
	 * acima da cabeça (nível 2) só fica em pé olhando para ele, com os braços soltos. Com bracos = false (bigorna,
	 * encantamento) os braços mantêm a pose da cena.
	 */
	private static void postura(float[] a, boolean bracos) {
		if (nivel == 0) return;
		a[DESCE] = 0.01F;
		a[QD_X] = a[QE_X] = a[QD_Y] = a[QE_Y] = 0;
		a[QD_Z] = 0.03F;
		a[QE_Z] = -0.03F;
		a[JD] = a[JE] = 0.06F;
		a[INCL] = nivel == 1 ? 0.06F : -0.12F;
		a[GIRO] = 0;
		if (!bracos) return;
		if (nivel == 1) {
			float x = -(Mth.HALF_PI + elevacao()) - a[INCL];
			a[OD_X] = a[OE_X] = x * 0.85F;
			a[CD] = a[CE] = 0.5F;
			a[OD_Z] = 0.25F;
			a[OE_Z] = -0.25F;
		} else {
			a[OD_X] = a[OE_X] = 0.05F;
			a[CD] = a[CE] = 0.15F;
			a[OD_Z] = 0.06F;
			a[OE_Z] = -0.06F;
		}
		a[OD_Y] = a[OE_Y] = 0;
	}

	/** Bancada: ergue o braço direito girando o tronco, soca a mesa (impacto em 42%) e volta. */
	private static void socarMesa(float[] a, float r) {
		if (r < 0.32F) {
			float k = suave(r / 0.32F);
			a[OD_X] = Mth.lerp(k, a[OD_X], -2.4F); a[CD] = Mth.lerp(k, a[CD], 1.3F); a[OD_Z] = Mth.lerp(k, a[OD_Z], 0.15F);
			a[INCL] = Mth.lerp(k, a[INCL], 0.25F); a[GIRO] = 0.25F * k; a[LADO] -= 0.05F * k;
		} else if (r < 0.5F) {
			a[OD_X] = -0.95F; a[CD] = 0.05F; a[OD_Z] = 0.2F;
			a[INCL] = 0.6F; a[GIRO] = -0.12F; a[JD] += 0.2F; a[JE] += 0.2F; a[DESCE] += 0.05F;
		}
	}

	/**
	 * Baú: pegar = a mão direita entra no baú, tira o item e leva ao "bolso" (quadril); guardar = o contrário. A outra
	 * mão continua apoiada na beirada.
	 */
	private static void maoNoBloco(float[] a, float r) {
		boolean dentroPrimeiro = !guardando;
		float k1 = suave(r / 0.35F), k2 = suave((r - 0.35F) / 0.35F), volta = 1 - suave((r - 0.7F) / 0.3F);
		float dentro = dentroPrimeiro ? k1 * (1 - k2) : k2, bolso = dentroPrimeiro ? k2 : k1 * (1 - k2);
		dentro *= volta;
		bolso *= volta;
		// no bloco: braço esticado na direção dele, tronco mais debruçado e girado
		a[OD_X] = Mth.lerp(dentro, a[OD_X], -(Mth.HALF_PI + elevacao()) - a[INCL]); a[CD] = Mth.lerp(dentro, a[CD], 0.05F); a[OD_Z] = Mth.lerp(dentro, a[OD_Z], 0.08F);
		a[INCL] += (nivel == 0 ? 0.2F : 0.05F) * dentro; a[GIRO] -= 0.2F * dentro; a[DESCE] += (nivel == 0 ? 0.04F : 0) * dentro;
		// no bolso: braço para trás junto ao quadril, cotovelo dobrado, tronco endireita
		a[OD_X] = Mth.lerp(bolso, a[OD_X], 0.15F); a[CD] = Mth.lerp(bolso, a[CD], 0.7F); a[OD_Z] = Mth.lerp(bolso, a[OD_Z], 0.18F);
		a[OD_Y] = Mth.lerp(bolso, a[OD_Y], -0.2F); a[INCL] -= 0.3F * bolso; a[GIRO] += 0.15F * bolso;
	}

	/** Bigorna: ergue o martelo jogando o tronco para trás, desce com tudo (o impacto é em 40%) e volta. */
	private static void martelar(float[] a, float r) {
		if (r < 0.3F) {
			float k = suave(r / 0.3F);
			a[INCL] = Mth.lerp(k, a[INCL], -0.1F); a[GIRO] = 0.25F * k;
			a[OD_X] = Mth.lerp(k, a[OD_X], -2.8F); a[CD] = Mth.lerp(k, a[CD], 1.4F); a[JD] -= 0.1F * k; a[JE] -= 0.1F * k;
		} else if (r < 0.45F) {
			a[INCL] = 0.5F; a[GIRO] = -0.15F; a[OD_X] = -0.7F; a[CD] = 0.15F;
			a[JD] += 0.25F; a[JE] += 0.25F; a[DESCE] += 0.07F;
		}
	}

	// ---------- personagem ----------

	/** O estado é do jogador local no mundo, com a cena ativa (o esqueleto e os membros com dobra valem para ele). */
	static boolean corpoAtivo(AvatarRenderState s) {
		return ativo() && Boolean.TRUE.equals(s.getData(MEU));
	}

	/** Antes do modelo: posição (caminhada, agachar, pulo), corpo virado para o bloco, cabeça e mãos vazias. */
	public static void estado(AvatarRenderState s) {
		Minecraft mc = Minecraft.getInstance();
		boolean meu = ativo() && !preview && mc.player != null && s.id == mc.player.getId();
		s.setData(MEU, meu);
		if (!meu) return;
		Vec3 off = deslocamento(new Vec3(s.x, s.y, s.z));
		s.x += off.x;
		s.z += off.z;
		s.y -= Corpo.atual[DESCE];
		s.shadowPieces.clear();
		s.isCrouching = false;
		float p = misturaPose(), andado = andado();
		Vec3 corpo = new Vec3(s.x, s.y, s.z);
		float yawCorpo = yawPara(frente());
		if (palco != null && andado < 1) {
			Vec3 ida = palco.subtract(mc.player.position());
			if (ida.horizontalDistance() > 0.05) yawCorpo = yawPara(ida); // vira para onde anda
		}
		s.walkAnimationSpeed = 0; // a caminhada é do esqueleto
		if (pose == Pose.INVENTARIO) s.bodyRot = naTela() ? giroAtual : Mth.rotLerp(suave(progresso), s.bodyRot, giroAtual); // giro encadeado
		else s.bodyRot = Mth.rotLerp(Math.max(p, suave(progresso)), s.bodyRot, yawCorpo);

		// cabeça: para a câmera, para o bloco (fornalha, bigorna e encantamento) ou para o mouse (inventário)
		Vec3 olhos = corpo.add(0, s.eyeHeight, 0);
		Vec3 olhar = bloco; // em todas as telas de bloco ele olha para o bloco, não para a tela
		if (olhar == null) olhar = camPos;
		Vec3 d = olhar.subtract(olhos);
		float yawCabeca = yawPara(d), pitchCabeca = pitchPara(d);
		if (pose == Pose.INVENTARIO && naTela()) {
			// segue o mouse: x no quadro gira a cabeça, y levanta/abaixa
			double mx = mc.mouseHandler.xpos() / mc.getWindow().getScreenWidth(), my = mc.mouseHandler.ypos() / mc.getWindow().getScreenHeight();
			double px = InterfaceAnimada.opcoes.direita ? 0.3 : 0.7;
			yawCabeca -= (float) ((mx - px) * 60);
			pitchCabeca += (float) ((my - 0.45) * 45);
		}
		float rel = Mth.clamp(Mth.wrapDegrees(yawCabeca - s.bodyRot), -75, 75);
		// no inventário a cabeça vira antes do corpo (puxa o giro)
		float cab = pose == Pose.INVENTARIO ? Math.min(suave(progresso * 2), Math.max(p, suave(giroK * 2.5F))) : p;
		s.yRot = Mth.rotLerp(cab, s.yRot, rel);
		s.xRot = Mth.lerp(cab, s.xRot, Mth.clamp(pitchCabeca, -60, 60));

		if (p > 0.3F) {
			// mãos livres para a pose (os itens não acompanhariam o cotovelo); na bigorna, o martelo é desenhado à parte
			s.rightHandItemState.clear();
			s.leftHandItemState.clear();
			s.rightArmPose = HumanoidModel.ArmPose.EMPTY;
			s.leftArmPose = HumanoidModel.ArmPose.EMPTY;
		}
	}

	/** Mostra o martelo na mão. */
	static boolean martelo(AvatarRenderState s) {
		return pose == Pose.BIGORNA && misturaPose() > 0.3F && corpoAtivo(s);
	}

	/** Depois do modelo vanilla (do corpo ou de uma armadura): aplica o esqueleto. */
	public static void posar(net.minecraft.client.model.HumanoidModel<?> m, AvatarRenderState s) {
		if (corpoAtivo(s)) Corpo.aplicar(m, s);
	}
}
