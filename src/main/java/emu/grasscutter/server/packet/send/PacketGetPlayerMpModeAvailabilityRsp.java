package emu.grasscutter.server.packet.send;

import emu.grasscutter.game.player.Player;
import emu.grasscutter.net.packet.*;
import emu.grasscutter.net.proto.GetPlayerMpModeAvailabilityRspOuterClass.GetPlayerMpModeAvailabilityRsp;

public class PacketGetPlayerMpModeAvailabilityRsp extends BasePacket {

    public PacketGetPlayerMpModeAvailabilityRsp(Player player) {
        super(PacketOpcodes.GetPlayerMpModeAvailabilityRsp);

        var proto = GetPlayerMpModeAvailabilityRsp.newBuilder().setRetcode(0).setMpRet(0);
        this.setData(proto);
    }
}
