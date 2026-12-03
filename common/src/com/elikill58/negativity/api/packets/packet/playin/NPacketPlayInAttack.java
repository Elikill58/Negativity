package com.elikill58.negativity.api.packets.packet.playin;

import com.elikill58.negativity.api.packets.nms.PacketSerializer;
import com.elikill58.negativity.universal.Version;

/**
 * Attack packet of MC 26.1+.<br>
 * Before, the attack was an action of the interact packet: it stays a {@link NPacketPlayInUseEntity}
 * with the {@link EnumEntityUseAction#ATTACK} action, so checks get the same packet for all versions.
 */
public class NPacketPlayInAttack extends NPacketPlayInUseEntity {

	public NPacketPlayInAttack() {
		this.action = EnumEntityUseAction.ATTACK;
	}

	@Override
	public void read(PacketSerializer serializer, Version version) {
		this.entityId = serializer.readVarInt();
	}
}
