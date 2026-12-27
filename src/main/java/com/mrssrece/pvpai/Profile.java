package com.mrssrece.pvpai;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** config/pvpai/profile.json —— 行为参数，可手改，也可由 tools/train_from_video.py 写入。 */
public class Profile {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Profile INSTANCE;

	public double approachDist = 2.6D;
	public double offsetDist = 0.7D;
	public int hitIntervalTicks = 12;
	public int comboHits = 2;
	public double aimSpreadDeg = 2.0D;
	public double spinProb = 0.18D;
	public double jumpAttackProb = 0.30D;
	public double fleeHpRatio = 0.35D;
	public double recoverHpRatio = 0.70D;
	public double regenHpPerSec = 1.0D;
	public double strafeSpeed = 1.6D;
	public double chaseSpeed = 1.2D;
	public double fleeSpeed = 1.6D;
	public double fleeBreakDist = 10.0D;
	public int backoffTicks = 0;
	public String trainedFrom = "default";

	public static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("pvpai").resolve("profile.json");
	}

	public static Profile get() {
		if (INSTANCE == null) {
			INSTANCE = load();
		}
		return INSTANCE;
	}

	private static Profile load() {
		try {
			Path p = path();
			if (Files.exists(p)) {
				Profile loaded = GSON.fromJson(Files.readString(p), Profile.class);
				if (loaded != null) {
					loaded.clamp();
					return loaded;
				}
			}
		} catch (Exception e) {
			PvpAiMod.LOGGER.warn("[PvP AI] profile.json read failed: {}", e.toString());
		}
		Profile fresh = new Profile();
		fresh.save();
		return fresh;
	}

	public void save() {
		try {
			Path p = path();
			Files.createDirectories(p.getParent());
			Files.writeString(p, GSON.toJson(this));
		} catch (Exception e) {
			PvpAiMod.LOGGER.warn("[PvP AI] profile.json write failed: {}", e.toString());
		}
	}

	public void clamp() {
		approachDist = clamp(approachDist, 1.5D, 6.0D);
		comboHits = (int) clamp(comboHits, 1, 5);
		hitIntervalTicks = (int) clamp(hitIntervalTicks, 4, 40);
		aimSpreadDeg = clamp(aimSpreadDeg, 0.0D, 15.0D);
		spinProb = clamp(spinProb, 0.0D, 1.0D);
		jumpAttackProb = clamp(jumpAttackProb, 0.0D, 1.0D);
		fleeHpRatio = clamp(fleeHpRatio, 0.05D, 0.8D);
		recoverHpRatio = clamp(Math.max(recoverHpRatio, fleeHpRatio + 0.05D), 0.1D, 1.0D);
		regenHpPerSec = clamp(regenHpPerSec, 0.0D, 5.0D);
		fleeBreakDist = clamp(fleeBreakDist, 4.0D, 32.0D);
		backoffTicks = (int) clamp(backoffTicks, 0, 60);
	}

	private static double clamp(double v, double min, double max) {
		return Math.max(min, Math.min(max, v));
	}
}
