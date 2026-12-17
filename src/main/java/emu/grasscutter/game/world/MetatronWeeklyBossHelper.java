package emu.grasscutter.game.world;

import emu.grasscutter.game.entity.EntityAvatar;
import emu.grasscutter.game.entity.EntityMonster;
import emu.grasscutter.game.entity.GameEntity;
import emu.grasscutter.server.packet.send.PacketServerGlobalValueChangeNotify;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runtime compatibility workaround for the 7.3 weekly boss in scene 20412.
 *
 * <p>The 7.3 ability data expects the target avatar to expose
 * {@code GV_MONSTER_METATRON_STAGE01_THREAT}; the old ability config attached it locally, but in
 * the 7.3 resource set that attachment is gone. The boss therefore never finds a target. Re-send
 * the value to the scene's avatar entities and clear stale stage locks while the fight is active.
 */
public final class MetatronWeeklyBossHelper {
    private static final int SCENE_ID = 20412;
    private static final int BOSS_ID = 29170103;
    private static final long THREAT_INTERVAL_MS = 1000L;
    private static final long LOCK_INTERVAL_MS = 500L;

    private static final ConcurrentHashMap<Integer, Long> lastThreatMs = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Integer, Long> lastLockMs = new ConcurrentHashMap<>();

    private MetatronWeeklyBossHelper() {}

    public static void onTick(Scene scene) {
        if (scene == null || scene.getId() != SCENE_ID) {
            return;
        }
        long now = System.currentTimeMillis();

        long lastThreat = lastThreatMs.getOrDefault(SCENE_ID, 0L);
        if (now - lastThreat >= THREAT_INTERVAL_MS) {
            lastThreatMs.put(SCENE_ID, now);
            for (GameEntity entity : scene.getEntities().values()) {
                if (entity instanceof EntityAvatar avatar) {
                    PacketServerGlobalValueChangeNotify packet =
                            new PacketServerGlobalValueChangeNotify(
                                    avatar, "GV_MONSTER_METATRON_STAGE01_THREAT", 1f);
                    scene.broadcastPacket(packet);
                }
            }
        }

        long lastLock = lastLockMs.getOrDefault(SCENE_ID, 0L);
        if (now - lastLock >= LOCK_INTERVAL_MS) {
            lastLockMs.put(SCENE_ID, now);
            for (GameEntity entity : scene.getEntities().values()) {
                if (entity instanceof EntityMonster monster
                        && monster.getMonsterData() != null
                        && monster.getMonsterData().getId() == BOSS_ID) {
                    monster.setLockHP(false);
                    monster.clearLimbo();
                    monster.setModifierInvincible(false);
                }
            }
        }
    }
}
