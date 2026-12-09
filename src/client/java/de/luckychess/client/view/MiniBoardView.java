package de.luckychess.client.view;

import java.util.ArrayList;
import java.util.List;

import de.luckychess.block.MiniChessboardBlock;
import de.luckychess.block.MiniChessboardBlockEntity;
import de.luckychess.chess.ChessGame;
import de.luckychess.chess.Move;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Zustand der Draufsicht auf ein Mini-Schachbrett (nur Client).
 * <p>
 * Solange die Ansicht aktiv ist, setzt {@code CameraMixin} die Kamera schräg über
 * das Brett. Hier stehen auch die Geometrie des Brettes und die Umrechnung
 * Mausposition → Feld.
 */
public final class MiniBoardView {
	private MiniBoardView() {}

	/** Feste Sichtweite (vertikales FOV in Grad) während der Draufsicht. */
	public static final float FOV = 60f;
	/** Neigung der Kamera (90 = senkrecht von oben). */
	public static final float PITCH = 62f;

	/** Höhe der Brettoberfläche im Block (2 Pixel). */
	public static final double SURFACE = 2.0 / 16.0;
	/** Kantenlänge eines Feldes: 14 Pixel Spielfläche / 8 Felder. */
	public static final double SQUARE = 14.0 / 16.0 / 8.0;

	private static BlockPos pos;
	private static boolean fromWhite = true;
	private static float distance = 1.3f;
	private static boolean hudWasHidden;

	/** Gewählte Figur (oder -1) und ihre erlaubten Züge. */
	public static int selected = -1;
	public static List<Move> selectedMoves = new ArrayList<>();
	/** Feld unter der Maus (oder -1). */
	public static int hovered = -1;

	public static boolean isActive() {
		return pos != null;
	}

	public static boolean isActive(BlockPos p) {
		return pos != null && pos.equals(p);
	}

	public static BlockPos pos() {
		return pos;
	}

	public static void open(BlockPos p, boolean viewAsWhite) {
		Minecraft mc = Minecraft.getInstance();
		pos = p.immutable();
		fromWhite = viewAsWhite;
		selected = -1;
		selectedMoves.clear();
		hovered = -1;
		// HUD (Hotbar, Fadenkreuz) während der Draufsicht ausblenden
		hudWasHidden = mc.gui.hud.isHidden();
		if (!hudWasHidden) mc.gui.hud.toggle();
	}

	public static void close() {
		if (pos == null) return;
		Minecraft mc = Minecraft.getInstance();
		if (!hudWasHidden && mc.gui.hud.isHidden()) mc.gui.hud.toggle();
		pos = null;
		selected = -1;
		selectedMoves.clear();
		hovered = -1;
	}

	public static void flipSide() {
		fromWhite = !fromWhite;
	}

	public static void zoom(double amount) {
		distance = (float) Math.max(0.6, Math.min(2.2, distance - amount * 0.08));
	}

	/** Block-Entity des aktiven Brettes (oder null, wenn es nicht mehr existiert). */
	public static MiniChessboardBlockEntity blockEntity() {
		Minecraft mc = Minecraft.getInstance();
		if (pos == null || mc.level == null) return null;
		return mc.level.getBlockEntity(pos) instanceof MiniChessboardBlockEntity be ? be : null;
	}

	public static ChessGame game() {
		MiniChessboardBlockEntity be = blockEntity();
		return be == null ? null : be.game();
	}

	// ------------------------------------------------------------------
	// Geometrie
	// ------------------------------------------------------------------

	/** Richtung, in der Weiß sitzt (FACING des Blocks). */
	public static Direction whiteSide(BlockState state) {
		return state.hasProperty(MiniChessboardBlock.FACING) ? state.getValue(MiniChessboardBlock.FACING) : Direction.NORTH;
	}

	/** Richtung von Reihe 1 nach Reihe 8. */
	public static Direction rankDir(BlockState state) {
		return whiteSide(state).getOpposite();
	}

	/** Richtung von Linie a nach Linie h. */
	public static Direction fileDir(BlockState state) {
		return rankDir(state).getClockWise();
	}

	/** Mittelpunkt eines Feldes relativ zur Block-Ecke (0..1). */
	public static Vec3 squareCenterLocal(BlockState state, int sq) {
		Direction f = fileDir(state), r = rankDir(state);
		double df = (Move.file(sq) - 3.5) * SQUARE, dr = (Move.rank(sq) - 3.5) * SQUARE;
		return new Vec3(0.5 + f.getStepX() * df + r.getStepX() * dr, SURFACE, 0.5 + f.getStepZ() * df + r.getStepZ() * dr);
	}

	private static Direction lookDir() {
		Minecraft mc = Minecraft.getInstance();
		BlockState state = mc.level.getBlockState(pos);
		Direction r = rankDir(state);
		return fromWhite ? r : r.getOpposite();
	}

	public static float yaw() {
		return lookDir().toYRot();
	}

	public static float pitch() {
		return PITCH;
	}

	/** Kameraposition: schräg hinter der eigenen Seite, über der Brettmitte. */
	public static Vec3 cameraPos() {
		Vec3 c = Vec3.atLowerCornerOf(pos).add(0.5, SURFACE, 0.5);
		Direction look = lookDir();
		double p = Math.toRadians(PITCH);
		double back = Math.cos(p) * distance, up = Math.sin(p) * distance;
		return c.add(-look.getStepX() * back, up, -look.getStepZ() * back);
	}

	/** Aktuelle Kamera des Spiels. */
	private static Camera camera() {
		return Minecraft.getInstance().gameRenderer.mainCamera();
	}

	/**
	 * Rechnet eine Mausposition (GUI-Koordinaten) in ein Feld um: Strahl von der
	 * Kamera durch den Bildpunkt, geschnitten mit der Brettebene. Benutzt die echten
	 * Kamera-Matrizen des Spiels, damit Klick und Bild immer übereinstimmen.
	 *
	 * @return Feld 0..63 oder -1
	 */
	public static int pick(double mouseX, double mouseY, int guiWidth, int guiHeight) {
		Minecraft mc = Minecraft.getInstance();
		if (pos == null || mc.level == null) return -1;
		float ndcX = (float) (mouseX / guiWidth * 2.0 - 1.0);
		float ndcY = (float) (1.0 - mouseY / guiHeight * 2.0);

		Camera cam = camera();
		Matrix4f inv = cam.getViewRotationProjectionMatrix(new Matrix4f()).invert();
		Vector4f p = inv.transform(new Vector4f(ndcX, ndcY, 0.5f, 1f));
		if (Math.abs(p.w) < 1e-9) return -1;
		Vec3 dir = new Vec3(p.x / p.w, p.y / p.w, p.z / p.w);
		Vec3 origin = cam.position();

		double planeY = pos.getY() + SURFACE;
		if (Math.abs(dir.y) < 1e-9) return -1;
		double t = (planeY - origin.y) / dir.y;
		if (t <= 0) return -1;
		Vec3 hit = origin.add(dir.scale(t));
		double lx = hit.x - pos.getX() - 0.5, lz = hit.z - pos.getZ() - 0.5;

		BlockState state = mc.level.getBlockState(pos);
		Direction f = fileDir(state), r = rankDir(state);
		double fileCoord = (lx * f.getStepX() + lz * f.getStepZ()) / SQUARE + 4.0;
		double rankCoord = (lx * r.getStepX() + lz * r.getStepZ()) / SQUARE + 4.0;
		if (fileCoord < 0 || fileCoord >= 8 || rankCoord < 0 || rankCoord >= 8) return -1;
		return Move.square((int) fileCoord, (int) rankCoord);
	}

	/** Umkehrung von {@link #pick}: Weltpunkt -> GUI-Koordinaten (für Tests/Overlays). */
	public static double[] project(Vec3 world, int guiWidth, int guiHeight) {
		Camera cam = camera();
		Vec3 d = world.subtract(cam.position());
		Vector4f c = cam.getViewRotationProjectionMatrix(new Matrix4f()).transform(new Vector4f((float) d.x, (float) d.y, (float) d.z, 1f));
		double ndcX = c.x / c.w, ndcY = c.y / c.w;
		return new double[]{(ndcX + 1) / 2 * guiWidth, (1 - ndcY) / 2 * guiHeight};
	}
}
