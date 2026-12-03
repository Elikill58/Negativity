package com.elikill58.negativity.api.packets.packet.playout;

import java.util.ArrayList;
import java.util.List;

import com.elikill58.negativity.api.block.BlockPosition;
import com.elikill58.negativity.api.location.Vector;
import com.elikill58.negativity.api.packets.LocatedPacket;
import com.elikill58.negativity.api.packets.PacketType;
import com.elikill58.negativity.api.packets.nms.PacketSerializer;
import com.elikill58.negativity.api.packets.packet.NPacketPlayOut;
import com.elikill58.negativity.universal.Version;

public class NPacketPlayOutExplosion implements NPacketPlayOut, LocatedPacket {

	/**
	 * Strength is the power of the explosion until 1.21.1, and its radius since 1.21.9.<br>
	 * It's not sent between 1.21.2 and 1.21.8.
	 */
	public double x, y, z, strength;
	/**
	 * Knockback applied to the player. It's a zero vector when the explosion doesn't move the player.
	 */
	public Vector vec;

	public NPacketPlayOutExplosion() {

	}

	@Override
	public void read(PacketSerializer serializer, Version version) {
		if (version.isNewerOrEquals(Version.V1_19_3)) {
			this.x = serializer.readDouble();
			this.y = serializer.readDouble();
			this.z = serializer.readDouble();
		} else {
			this.x = serializer.readFloat();
			this.y = serializer.readFloat();
			this.z = serializer.readFloat();
		}
		if (version.isNewerOrEquals(Version.V1_21_3)) {
			if (version.isNewerOrEquals(Version.V1_21_10)) {
				this.strength = serializer.readFloat(); // radius
				serializer.readInt(); // amount of destroyed blocks
			}
			// the knockback is optional since 1.21.2
			this.vec = serializer.readBoolean() ? serializer.readDoubleVector() : new Vector(0, 0, 0);
			// then particle, sound and (since 1.21.9) block particles
		} else {
			this.strength = serializer.readFloat();
			int i = serializer.readVarInt();
			List<BlockPosition> positions = new ArrayList<>(i); // positions of explosions
			for (int b = 0; b < i; b++) {
				int posX = (int) (serializer.readByte() + x);
				int posY = (int) (serializer.readByte() + y);
				int posZ = (int) (serializer.readByte() + z);
				positions.add(new BlockPosition(posX, posY, posZ));
			}
			this.vec = serializer.readVector();
		}
	}

	@Override
	public double getX() {
		return x;
	}

	@Override
	public double getY() {
		return y;
	}

	@Override
	public double getZ() {
		return z;
	}

	@Override
	public PacketType getPacketType() {
		return PacketType.Server.EXPLOSION;
	}
}
