package emu.grasscutter.server.packet.recv;

import emu.grasscutter.net.packet.*;
import emu.grasscutter.net.proto.PlayerApplyEnterMpResultReqOuterClass.PlayerApplyEnterMpResultReq;
import emu.grasscutter.server.game.GameSession;

@Opcodes(PacketOpcodes.PlayerApplyEnterMpResultReq)
public class HandlerPlayerApplyEnterMpResultReq extends PacketHandler {
    @Override
    public void handle(GameSession session, byte[] header, byte[] payload) throws Exception {
        PlayerApplyEnterMpResultReq req = PlayerApplyEnterMpResultReq.parseFrom(payload);
        var host = session.getPlayer();
        if (host == null || req.getApplyUid() == 0) return;
        // The host is about to be moved into a new multiplayer scene below. Its own result
        // response must be sent before that scene transition, otherwise the client performs
        // the loading transition with the result request still pending and the accept UI can
        // remain stuck even though the requester was accepted.
        session.send(
                new emu.grasscutter.server.packet.send.PacketPlayerApplyEnterMpResultRsp(
                        req.getApplyUid(), req.getIsAgreed()));
        session.getServer()
                .getMultiplayerSystem()
                .applyEnterMpReply(host, req.getApplyUid(), req.getIsAgreed());
    }
}
