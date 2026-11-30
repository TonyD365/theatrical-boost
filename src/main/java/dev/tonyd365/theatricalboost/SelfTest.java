package dev.tonyd365.theatricalboost;

import dev.imabad.theatrical.blockentities.light.BaseDMXConsumerLightBlockEntity;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

/** {@code -Pselftest=true}: seven lit movers with pillars in their beams; times and photographs every quality, then quits. */
final class SelfTest {
    private static final Object[][] CASES = {{"original", Config.Quality.OFF, false}, {"shader-full", Config.Quality.FULL, true},
        {"half", Config.Quality.HALF, true}, {"quarter", Config.Quality.QUARTER, true}};
    private static int stage, tick, run, y;

    private SelfTest() {
    }

    static void register() {
        if (Boolean.getBoolean("theatricalboost.selftest")) {
            ClientTickEvents.END_CLIENT_TICK.register(SelfTest::tick);
        }
    }

    private static void log(String s) {
        TheatricalBoost.LOGGER.info("selftest: {}", s);
    }

    private static void tick(Minecraft mc) {
        tick++;
        mc.options.pauseOnLostFocus = false;
        if (stage == 0 && mc.screen instanceof TitleScreen && tick > 40) {
            stage = 1;
            LevelSettings st = new LevelSettings("tb", GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel("tb-" + System.currentTimeMillis(), st, new WorldOptions(1L, false, false),
                    reg -> reg.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions());
            return;
        }
        var server = mc.getSingleplayerServer();
        if (stage == 0 || server == null || mc.player == null) {
            return;
        }
        if (stage == 1) {
            stage = 2;
            tick = 0;
            server.execute(() -> build(server.overworld()));
            mc.options.hideGui = true;
            mc.options.bobView().set(false);
        } else if (stage == 2 && tick >= 60) {
            stage = 3;
            tick = 0;
            TheatricalBoost.CONFIG.quality = (Config.Quality) CASES[run][1];
            boolean shader = (Boolean) CASES[run][2];
            if (run == 0 || shader != TheatricalBoost.CONFIG.shader) {
                TheatricalBoost.CONFIG.shader = shader;
                mc.reloadResourcePacks();
            }
        } else if (stage == 3 && mc.getOverlay() == null) {
            if (tick == 60) {
                HalfBeams.timing = true;
                HalfBeams.ns = HalfBeams.timed = 0;
            } else if (tick == 130) {
                HalfBeams.timing = false;
                log(String.format("%s: %.2f ms, %d beams, picture %dx%d of %dx%d, cheaper shader %s, %d frames, fps %d", CASES[run][0],
                        HalfBeams.ns / 1e6 / Math.max(1, HalfBeams.timed), HalfBeams.lastBeams, HalfBeams.lastWidth, HalfBeams.lastHeight,
                        mc.getMainRenderTarget().width, mc.getMainRenderTarget().height, BeamShader.patched, HalfBeams.timed, mc.getFps()));
                Screenshot.grab(mc.gameDirectory, "tb-" + CASES[run][0] + ".png", mc.getMainRenderTarget(), m -> log(m.getString()));
            } else if (tick > 140) {
                tick = 60;
                stage = 2;
                if (++run == CASES.length) {
                    log("done");
                    mc.stop();
                }
            }
        } else if (stage == 3) {
            tick = 0;
        }
    }

    private static void build(ServerLevel level) {
        level.setDayTime(18000);
        level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, level.getServer());
        y = level.getHeight(Heightmap.Types.WORLD_SURFACE, 0, 0);
        var block = BuiltInRegistries.BLOCK.get(new ResourceLocation("theatricalextralights", "moving_beam"));
        for (int i = 0; i < 7; i++) {
            BlockPos p = new BlockPos((i - 3) * 3, y, 4);
            level.setBlockAndUpdate(p, block.defaultBlockState());
            final int n = i;
            level.getServer().tell(new net.minecraft.server.TickTask(level.getServer().getTickCount() + 20, () -> {
                if (level.getBlockEntity(p) instanceof BaseDMXConsumerLightBlockEntity be) {
                    byte[] dmx = new byte[512];
                    int[] v = {255, 255, 120 + n * 20, 255 - n * 30, 255, 128, 100 + n * 9};
                    for (int k = 0; k < 7; k++) {
                        dmx[Math.max(0, be.getChannelStart()) + k] = (byte) v[k];
                    }
                    be.consume(dmx);
                    log("fixture " + be.getClass().getSimpleName() + " start " + be.getChannelStart() + " intensity " + be.getIntensity());
                } else {
                    log("no fixture at " + p);
                }
            }));
        }
        for (int x = -9; x <= 9; x += 3) {
            for (int h = 0; h < 4; h++) {
                level.setBlockAndUpdate(new BlockPos(x + h - 1, y + 5, 4), Blocks.OAK_FENCE.defaultBlockState());
            }
        }
        level.setBlockAndUpdate(new BlockPos(2, y, -1), Blocks.OAK_LEAVES.defaultBlockState());
        level.setBlockAndUpdate(new BlockPos(-1, y + 2, -2), Blocks.STONE_STAIRS.defaultBlockState());
        var p = level.getServer().getPlayerList().getPlayers().get(0);
        p.teleportTo(level, 0.5, y + 1, -6, 0F, -22F);
        p.getAbilities().flying = true;
        p.onUpdateAbilities();
    }
}
