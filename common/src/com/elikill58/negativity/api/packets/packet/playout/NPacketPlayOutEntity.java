package com.elikill58.negativity.api.packets.packet.playout;

import com.elikill58.negativity.api.packets.PacketType;
import com.elikill58.negativity.api.packets.PacketType.Server;
import com.elikill58.negativity.api.packets.nms.PacketSerializer;
import com.elikill58.negativity.api.packets.packet.NPacketPlayOut;
import com.elikill58.negativity.universal.Version;

public class NPacketPlayOutEntity implements NPacketPlayOut {

	public int entityId;
	public double deltaX, deltaY, deltaZ;
	public float yaw, pitch;
	public boolean isGround;
	
	@Override
	public void read(PacketSerializer serializer, Version version) {
		this.entityId = serializer.readVarInt();
	}

	/**
	 * Read the ground and the position delta of MC 26.3+, which replace the 3 shorts and the final ground boolean.<br>
	 * A var int packs the ground (first bit) and the amount of steps (other bits). Without step, there are the 3 shorts
	 * as before. Else, each step is an amount of ticks then 3 shorts relative to the previous step: the delta of the
	 * packet is the sum of all steps.
	 *
	 * @param serializer the serializer, just after the entity ID
	 */
	protected void readSteppedDelta(PacketSerializer serializer) {
		int packed = serializer.readVarInt();
		this.isGround = (packed & 1) != 0;
		int steps = packed >>> 1;
		int x = 0, y = 0, z = 0;
		// no need to check the amount of steps: each one consume the buffer, so a wrong amount fail at the end of it
		int toRead = Math.max(steps, 1);
		for (int i = 0; i < toRead; i++) {
			if (steps > 0)
				serializer.readVarInt(); // ticks of this step
			x += serializer.readShort();
			y += serializer.readShort();
			z += serializer.readShort();
		}
		this.deltaX = x / 4096.0;
		this.deltaY = y / 4096.0;
		this.deltaZ = z / 4096.0;
	}

	@Override
	public PacketType getPacketType() {
		return Server.ENTITY;
	}
}
