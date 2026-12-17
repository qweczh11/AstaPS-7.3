package emu.grasscutter.server.packet.recv;

import emu.grasscutter.game.activity.leylinechallenge.LeyLineChallengeCombat;
import emu.grasscutter.net.packet.*;
import emu.grasscutter.server.game.GameSession;

@Opcodes(PacketOpcodes.PlayerQuitDungeonReq)
public class HandlerPlayerQuitDungeonReq extends PacketHandler {

    @Override
    public void handle(GameSession session, byte[] header, byte[] payload) throws Exception {
        var player = session.getPlayer();
        var scene = player.getScene();
        // The 7.3 weekly boss room (scene 20412) must return to the virtual
        // transpoint at scene 1162 point 6 instead of the dungeon's default exit.
        if (scene != null && scene.getId() == 20412) {
            scene.setPrevScene(1162);
            scene.setPrevScenePoint(6);
        }
        if (!LeyLineChallengeCombat.exit(player)) {
            player.getServer().getDungeonSystem().exitDungeon(player);
        }
        player.sendPacket(new BasePacket(PacketOpcodes.PlayerQuitDungeonRsp));
    }
}
