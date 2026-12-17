package emu.grasscutter.server.packet.recv;

import emu.grasscutter.game.player.Player;
import emu.grasscutter.net.packet.*;
import emu.grasscutter.net.proto.GetOnlinePlayerInfoReqOuterClass.GetOnlinePlayerInfoReq;
import emu.grasscutter.net.proto.RetcodeOuterClass.Retcode;
import emu.grasscutter.server.game.GameSession;
import emu.grasscutter.server.packet.send.PacketGetOnlinePlayerInfoRsp;

@Opcodes(PacketOpcodes.GetOnlinePlayerInfoReq)
public class HandlerGetOnlinePlayerInfoReq extends PacketHandler {

    @Override
    public void handle(GameSession session, byte[] header, byte[] payload) throws Exception {
        GetOnlinePlayerInfoReq req = GetOnlinePlayerInfoReq.parseFrom(payload);
        int targetUid = 0;
        if (req.hasTargetUid()) {
            targetUid = req.getTargetUid();
        } else if (req.getIsOnlineId()) {
            try {
                targetUid = Integer.parseInt(req.getOnlineId());
            } catch (NumberFormatException ignored) {
            }
        }

        Player target = targetUid == 0 ? null : session.getServer().getPlayerByUid(targetUid);
        session.send(
                new PacketGetOnlinePlayerInfoRsp(
                        targetUid,
                        target,
                        target == null ? Retcode.RET_FAIL_VALUE : Retcode.RET_SUCC_VALUE));
    }
}
