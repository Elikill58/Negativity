package com.elikill58.negativity.api.packets.packet.playout;

import com.elikill58.negativity.api.packets.PacketType;
import com.elikill58.negativity.api.packets.nms.PacketSerializer;
import com.elikill58.negativity.api.packets.packet.NPacketPlayOut;
import com.elikill58.negativity.universal.Version;

public class NPacketPlayOutKeepAlive implements NPacketPlayOut {

	public long time;
	
	public NPacketPlayOutKeepAlive() {
		
	}

	@Override
	public void read(PacketSerializer serializer, Version version) {
		// It's a long since 1.12.2. The 1.12.2 table is also the one of 1.12.1 which was still sending a var int:
		// a var int is 5 bytes at most, so the size is enough to know which one it is.
		if (version.isNewerThan(Version.V1_12_2) || (version == Version.V1_12_2 && serializer.readableBytes() >= Long.BYTES))
			this.time = serializer.readLong();
		else
			this.time = serializer.readVarInt();
	}
	
	@Override
	public PacketType getPacketType() {
		return PacketType.Server.KEEP_ALIVE;
	}
}
