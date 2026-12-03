package com.elikill58.negativity.api.packets.packet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.Test;

import com.elikill58.negativity.api.packets.PacketType.Client;
import com.elikill58.negativity.api.packets.PacketType.Server;
import com.elikill58.negativity.api.packets.nms.PacketSerializer;
import com.elikill58.negativity.api.packets.nms.versions.Version1_21_11;
import com.elikill58.negativity.api.packets.nms.versions.Version26_1;
import com.elikill58.negativity.api.packets.packet.playin.NPacketPlayInKeepAlive;
import com.elikill58.negativity.api.packets.packet.playin.NPacketPlayInPong;
import com.elikill58.negativity.api.packets.packet.playout.NPacketPlayOutEntityTeleport;
import com.elikill58.negativity.api.packets.packet.playout.NPacketPlayOutExplosion;
import com.elikill58.negativity.api.packets.packet.playout.NPacketPlayOutKeepAlive;
import com.elikill58.negativity.api.packets.packet.playout.NPacketPlayOutPing;
import com.elikill58.negativity.api.packets.packet.playout.NPacketPlayOutPosition;
import com.elikill58.negativity.api.packets.packet.playout.NPacketPlayOutPosition.EnumPlayerTeleportFlags;
import com.elikill58.negativity.universal.Version;

/**
 * Content of packets written as the vanilla codecs of each version do (checked on the official server jars).
 */
public class PacketFormatReadTest {

	private static final Version[] SINCE_1_21_10 = { Version.V1_21_10, Version.V1_21_11, Version.V26_1, Version.V26_2, Version.V26_3 };
	private static final Version[] SINCE_1_21_3 = { Version.V1_21_3, Version.V1_21_4, Version.V1_21_5, Version.V1_21_6, Version.V1_21_8, Version.V1_21_10, Version.V1_21_11,
			Version.V26_1, Version.V26_2, Version.V26_3 };

	private interface Content {
		void write(PacketSerializer out);
	}

	private static PacketSerializer of(Content content) {
		PacketSerializer out = new PacketSerializer(null, new byte[0]);
		content.write(out);
		byte[] bytes = new byte[out.readableBytes()];
		out.readBytes(bytes);
		return new PacketSerializer(null, bytes);
	}

	private static void vec(PacketSerializer out, double x, double y, double z) {
		out.writeDouble(x);
		out.writeDouble(y);
		out.writeDouble(z);
	}

	@Test
	public void testExplosionUntil1_21_1() {
		NPacketPlayOutExplosion packet = new NPacketPlayOutExplosion();
		packet.read(of(out -> {
			vec(out, 10.5, 64, -3.25);
			out.writeFloat(4); // power
			out.writeVarInt(1); // one destroyed block
			out.writeByte(1);
			out.writeByte(0);
			out.writeByte(-1);
			out.writeFloat(0.5f);
			out.writeFloat(1.5f);
			out.writeFloat(-2f);
		}), Version.V1_21);
		assertEquals(10.5, packet.x);
		assertEquals(64, packet.y);
		assertEquals(-3.25, packet.z);
		assertEquals(4, packet.strength);
		assertEquals(0.5, packet.vec.getX());
		assertEquals(1.5, packet.vec.getY());
		assertEquals(-2, packet.vec.getZ());
	}

	@Test
	public void testExplosionFrom1_21_2To1_21_8() {
		for (Version version : new Version[] { Version.V1_21_3, Version.V1_21_4, Version.V1_21_5, Version.V1_21_6, Version.V1_21_8 }) {
			NPacketPlayOutExplosion packet = new NPacketPlayOutExplosion();
			packet.read(of(out -> {
				vec(out, 10.5, 64, -3.25);
				out.writeBoolean(true);
				vec(out, 0.5, 1.5, -2);
				out.writeVarInt(22); // particle, the sound follows
			}), version);
			assertEquals(-3.25, packet.z, version.getName());
			assertEquals(0.5, packet.vec.getX(), version.getName());
			assertEquals(1.5, packet.vec.getY(), version.getName());
			assertEquals(-2, packet.vec.getZ(), version.getName());

			NPacketPlayOutExplosion without = new NPacketPlayOutExplosion();
			PacketSerializer in = of(out -> {
				vec(out, 10.5, 64, -3.25);
				out.writeBoolean(false);
				out.writeVarInt(22);
			});
			without.read(in, version);
			assertEquals(0, without.vec.getX(), version.getName());
			assertEquals(0, without.vec.getY(), version.getName());
			assertEquals(0, without.vec.getZ(), version.getName());
			assertEquals(1, in.readableBytes(), version.getName()); // only the particle is left
		}
	}

	@Test
	public void testExplosionSince1_21_9() {
		for (Version version : SINCE_1_21_10) {
			NPacketPlayOutExplosion packet = new NPacketPlayOutExplosion();
			packet.read(of(out -> {
				vec(out, 10.5, 64, -3.25);
				out.writeFloat(4); // radius
				out.writeInt(27); // destroyed blocks
				out.writeBoolean(true);
				vec(out, 0.5, 1.5, -2);
				out.writeVarInt(22);
			}), version);
			assertEquals(10.5, packet.x, version.getName());
			assertEquals(4, packet.strength, version.getName());
			assertEquals(0.5, packet.vec.getX(), version.getName());
			assertEquals(1.5, packet.vec.getY(), version.getName());
			assertEquals(-2, packet.vec.getZ(), version.getName());

			NPacketPlayOutExplosion without = new NPacketPlayOutExplosion();
			PacketSerializer in = of(out -> {
				vec(out, 10.5, 64, -3.25);
				out.writeFloat(4);
				out.writeInt(27);
				out.writeBoolean(false);
				out.writeVarInt(22);
			});
			without.read(in, version);
			assertEquals(0, without.vec.getY(), version.getName());
			assertEquals(1, in.readableBytes(), version.getName());
		}
	}

	@Test
	public void testPositionUntil1_21_1() {
		NPacketPlayOutPosition packet = new NPacketPlayOutPosition();
		PacketSerializer in = of(out -> {
			vec(out, 1.5, 70, -8);
			out.writeFloat(90);
			out.writeFloat(-45);
			out.writeByte(0b00011); // x and y are relative
			out.writeVarInt(7);
		});
		packet.read(in, Version.V1_21);
		assertEquals(7, packet.teleportId);
		assertEquals(1.5, packet.x);
		assertEquals(70, packet.y);
		assertEquals(-8, packet.z);
		assertEquals(90, packet.yaw);
		assertEquals(-45, packet.pitch);
		assertEquals(Arrays.asList(EnumPlayerTeleportFlags.X, EnumPlayerTeleportFlags.Y), packet.flags);
		assertEquals(0, in.readableBytes());
	}

	@Test
	public void testPositionSince1_21_2() {
		for (Version version : SINCE_1_21_3) {
			NPacketPlayOutPosition packet = new NPacketPlayOutPosition();
			PacketSerializer in = of(out -> {
				out.writeVarInt(7);
				vec(out, 1.5, 70, -8);
				vec(out, 0.25, -0.5, 0); // velocity
				out.writeFloat(90);
				out.writeFloat(-45);
				out.writeInt(1 << 1 | 1 << 6 | 1 << 8); // y, delta y and rotate delta are relative
			});
			packet.read(in, version);
			assertEquals(7, packet.teleportId, version.getName());
			assertEquals(1.5, packet.x, version.getName());
			assertEquals(70, packet.y, version.getName());
			assertEquals(-8, packet.z, version.getName());
			assertEquals(0.25, packet.velocity.getX(), version.getName());
			assertEquals(-0.5, packet.velocity.getY(), version.getName());
			assertEquals(90, packet.yaw, version.getName());
			assertEquals(-45, packet.pitch, version.getName());
			assertEquals(Arrays.asList(EnumPlayerTeleportFlags.Y, EnumPlayerTeleportFlags.DELTA_Y, EnumPlayerTeleportFlags.ROTATE_DELTA), packet.flags, version.getName());
			assertEquals(0, in.readableBytes(), version.getName());
		}
	}

	@Test
	public void testEntityTeleportUntil1_21_1() {
		NPacketPlayOutEntityTeleport packet = new NPacketPlayOutEntityTeleport();
		PacketSerializer in = of(out -> {
			out.writeVarInt(300);
			vec(out, 1.5, 70, -8);
			out.writeByte(64);
			out.writeByte(-32);
			out.writeBoolean(true);
		});
		packet.read(in, Version.V1_21);
		assertEquals(300, packet.entityId);
		assertEquals(1.5, packet.x);
		assertEquals(70, packet.y);
		assertEquals(-8, packet.z);
		assertTrue(packet.onGround);
		assertEquals(Collections.emptyList(), packet.flags);
		assertEquals(0, in.readableBytes());
	}

	@Test
	public void testEntityTeleportSince1_21_2() {
		for (Version version : SINCE_1_21_3) {
			NPacketPlayOutEntityTeleport packet = new NPacketPlayOutEntityTeleport();
			PacketSerializer in = of(out -> {
				out.writeVarInt(300);
				vec(out, 1.5, 70, -8);
				vec(out, 0.25, -0.5, 0); // velocity
				out.writeFloat(90);
				out.writeFloat(-45);
				out.writeInt(1 << 2); // z is relative
				out.writeBoolean(true);
			});
			packet.read(in, version);
			assertEquals(300, packet.entityId, version.getName());
			assertEquals(1.5, packet.x, version.getName());
			assertEquals(70, packet.y, version.getName());
			assertEquals(-8, packet.z, version.getName());
			assertEquals(90, packet.yaw, version.getName());
			assertEquals(-45, packet.pitch, version.getName());
			assertEquals(Arrays.asList(EnumPlayerTeleportFlags.Z), packet.flags, version.getName());
			assertTrue(packet.onGround, version.getName());
			assertEquals(0, in.readableBytes(), version.getName());
		}
	}

	@Test
	public void testKeepAlive() {
		long id = 1234567890123L; // doesn't fit in an int, as IDs sent by vanilla servers (a time in milliseconds)
		for (Version version : new Version[] { Version.V1_12_2, Version.V1_13, Version.V1_16, Version.V1_17, Version.V1_21, Version.V1_21_11, Version.V26_1, Version.V26_3 }) {
			NPacketPlayInKeepAlive in = new NPacketPlayInKeepAlive();
			PacketSerializer inContent = of(out -> out.writeLong(id));
			in.read(inContent, version);
			assertEquals(id, in.time, version.getName());
			assertEquals(0, inContent.readableBytes(), version.getName());

			NPacketPlayOutKeepAlive sent = new NPacketPlayOutKeepAlive();
			PacketSerializer outContent = of(out -> out.writeLong(id));
			sent.read(outContent, version);
			assertEquals(id, sent.time, version.getName());
			assertEquals(0, outContent.readableBytes(), version.getName());
		}
		// a var int until 1.12.1, which uses the same packet IDs than 1.12.2
		for (Version version : new Version[] { Version.V1_8, Version.V1_9, Version.V1_12, Version.V1_12_2 }) {
			NPacketPlayInKeepAlive in = new NPacketPlayInKeepAlive();
			PacketSerializer inContent = of(out -> out.writeVarInt(Integer.MAX_VALUE)); // longest var int: 5 bytes
			in.read(inContent, version);
			assertEquals(Integer.MAX_VALUE, in.time, version.getName());
			assertEquals(0, inContent.readableBytes(), version.getName());

			NPacketPlayOutKeepAlive sent = new NPacketPlayOutKeepAlive();
			sent.read(of(out -> out.writeVarInt(300)), version);
			assertEquals(300, sent.time, version.getName());
		}
	}

	@Test
	public void testPong() {
		for (Version version : new Version[] { Version.V1_17, Version.V1_18, Version.V1_21_11, Version.V26_1, Version.V26_3 }) {
			for (int id : new int[] { 49999, -26, Integer.MIN_VALUE }) {
				NPacketPlayInPong packet = new NPacketPlayInPong();
				PacketSerializer in = of(out -> out.writeInt(id));
				packet.read(in, version);
				assertEquals(id, packet.id, version.getName());
				assertEquals(0, in.readableBytes(), version.getName());
			}
		}
		// transaction until 1.16.5: the ID is the one of the window
		NPacketPlayInPong packet = new NPacketPlayInPong();
		packet.read(of(out -> {
			out.writeByte(200);
			out.writeShort(1);
			out.writeByte(1);
		}), Version.V1_16);
		assertEquals(200, packet.id);
	}

	@Test
	public void testPingWrittenAsRead() {
		for (Version version : new Version[] { Version.V1_8, Version.V1_15, Version.V1_16, Version.V1_17, Version.V26_3 }) {
			boolean transaction = !version.isNewerOrEquals(Version.V1_17);
			PacketSerializer in = of(out -> new NPacketPlayOutPing(transaction ? 120 : 49999).write(out, version));
			// transaction: window ID (byte), action number (short) and accepted (boolean). Ping: an int.
			assertEquals(4, in.readableBytes(), version.getName());
			NPacketPlayOutPing packet = new NPacketPlayOutPing();
			packet.read(in, version);
			assertEquals(transaction ? 120 : 49999, packet.id, version.getName());
			if (transaction) {
				assertEquals(1, in.readShort(), version.getName());
				assertFalse(in.readBoolean(), version.getName());
			}
			assertEquals(0, in.readableBytes(), version.getName());
		}
	}

	@Test
	public void testPacketId() {
		Version26_1 v = new Version26_1();
		assertEquals(0, v.getPacketId(Client.TELEPORT_ACCEPT));
		assertEquals(28, v.getPacketId(Client.KEEP_ALIVE));
		assertEquals(41, v.getPacketId(Client.BLOCK_DIG));
		assertEquals(0, v.getPacketId(Server.BUNDLE));
		assertEquals(44, v.getPacketId(Server.KEEP_ALIVE));
		assertEquals(61, v.getPacketId(Server.PING));
		assertEquals(-1, v.getPacketId(Client.SPECTATOR_ACTION)); // only since 26.2
		assertEquals(-1, v.getPacketId(Server.SWING_ANIMATION)); // only since 26.3
		// each ID gives a type which gives this ID back
		Version1_21_11 old = new Version1_21_11();
		for (int id = 0; id < 60; id++) {
			assertEquals(id, old.getPacketId(old.getPacketType(com.elikill58.negativity.api.packets.PacketDirection.CLIENT_TO_SERVER, id)));
			assertEquals(id, old.getPacketId(old.getPacketType(com.elikill58.negativity.api.packets.PacketDirection.SERVER_TO_CLIENT, id)));
		}
	}
}
