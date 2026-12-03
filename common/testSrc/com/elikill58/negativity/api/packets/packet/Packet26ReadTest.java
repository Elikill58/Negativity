package com.elikill58.negativity.api.packets.packet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.elikill58.negativity.api.inventory.Hand;
import com.elikill58.negativity.api.packets.nms.PacketSerializer;
import com.elikill58.negativity.api.packets.packet.playin.NPacketPlayInAttack;
import com.elikill58.negativity.api.packets.packet.playin.NPacketPlayInBlockDig;
import com.elikill58.negativity.api.packets.packet.playin.NPacketPlayInBlockDig.DigAction;
import com.elikill58.negativity.api.packets.packet.playin.NPacketPlayInUseEntity;
import com.elikill58.negativity.api.packets.packet.playin.NPacketPlayInUseEntity.EnumEntityUseAction;
import com.elikill58.negativity.api.packets.packet.playout.NPacketPlayOutRelEntityLook;
import com.elikill58.negativity.api.packets.packet.playout.NPacketPlayOutRelEntityMove;
import com.elikill58.negativity.api.packets.packet.playout.NPacketPlayOutRelEntityMoveLook;
import com.elikill58.negativity.universal.Version;

/**
 * Packets whose content changed in MC 26.x, with the content written as the vanilla codecs do.
 */
public class Packet26ReadTest {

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

	private static NPacketPlayInBlockDig dig(Version version, int action) {
		NPacketPlayInBlockDig packet = new NPacketPlayInBlockDig();
		packet.read(of(out -> {
			out.writeVarInt(action);
			out.writeLong(((long) 5 & 0x3FFFFFF) << 38 | ((long) 7 & 0x3FFFFFF) << 12 | ((long) 64 & 0xFFF)); // x=5, z=7, y=64
			out.writeByte(1);
			out.writeVarInt(12); // sequence
		}), version);
		assertEquals(5, packet.pos.getX());
		assertEquals(64, packet.pos.getY());
		assertEquals(7, packet.pos.getZ());
		return packet;
	}

	@Test
	public void testAttack() {
		NPacketPlayInAttack packet = new NPacketPlayInAttack();
		PacketSerializer in = of(out -> out.writeVarInt(300));
		packet.read(in, Version.V26_1);
		assertEquals(300, packet.entityId);
		assertEquals(EnumEntityUseAction.ATTACK, packet.action);
		assertEquals(0, in.readableBytes());
	}

	@Test
	public void testInteract26() {
		for (Version version : new Version[] { Version.V26_1, Version.V26_2, Version.V26_3 }) {
			NPacketPlayInUseEntity packet = new NPacketPlayInUseEntity();
			PacketSerializer in = of(out -> {
				out.writeVarInt(300); // entity
				out.writeVarInt(1); // off hand
				out.writeByte(0); // low precision vector: only one byte when it's zero
				out.writeBoolean(true); // secondary action
			});
			packet.read(in, version);
			assertEquals(300, packet.entityId, version.getName());
			assertEquals(EnumEntityUseAction.INTERACT, packet.action, version.getName());
			assertEquals(Hand.OFF, packet.hand, version.getName());
			assertEquals(0, packet.vector.getX(), version.getName());
			assertEquals(1, in.readableBytes(), version.getName()); // only the secondary action is left
		}
	}

	@Test
	public void testInteractBefore26KeepsAction() {
		NPacketPlayInUseEntity packet = new NPacketPlayInUseEntity();
		packet.read(of(out -> {
			out.writeVarInt(300);
			out.writeVarInt(1); // attack
			out.writeBoolean(false);
		}), Version.V1_21_11);
		assertEquals(300, packet.entityId);
		assertEquals(EnumEntityUseAction.ATTACK, packet.action);
		assertNull(packet.hand);
	}

	@Test
	public void testDigActionBefore26_3() {
		for (Version version : new Version[] { Version.V1_21_11, Version.V26_1, Version.V26_2 }) {
			assertEquals(DigAction.START_DIGGING, dig(version, 0).action, version.getName());
			assertEquals(DigAction.CANCEL_DIGGING, dig(version, 1).action, version.getName());
			assertEquals(DigAction.FINISHED_DIGGING, dig(version, 2).action, version.getName());
			assertEquals(DigAction.SWAP_ITEM, dig(version, 6).action, version.getName());
			assertEquals(DigAction.STAB, dig(version, 7).action, version.getName());
		}
	}

	@Test
	public void testDigAction26_3() {
		assertEquals(DigAction.START_DIGGING, dig(Version.V26_3, 0).action);
		assertEquals(DigAction.CHANGE_DIRECTION, dig(Version.V26_3, 1).action);
		assertEquals(DigAction.CANCEL_DIGGING, dig(Version.V26_3, 2).action);
		assertEquals(DigAction.FINISHED_DIGGING, dig(Version.V26_3, 3).action);
		assertEquals(DigAction.DROP_ITEM_STACK, dig(Version.V26_3, 4).action);
		assertEquals(DigAction.DROP_ITEM, dig(Version.V26_3, 5).action);
		assertEquals(DigAction.FINISH_ACTION, dig(Version.V26_3, 6).action);
		assertEquals(DigAction.SWAP_ITEM, dig(Version.V26_3, 7).action);
		assertEquals(DigAction.STAB, dig(Version.V26_3, 8).action);
		assertNull(DigAction.getById26_3(9));
		assertNull(DigAction.getById26_3(-1));
	}

	@Test
	public void testRelMoveBefore26_3() {
		NPacketPlayOutRelEntityMove packet = new NPacketPlayOutRelEntityMove();
		packet.read(of(out -> {
			out.writeVarInt(42);
			out.writeShort(4096);
			out.writeShort(-2048);
			out.writeShort(0);
			out.writeBoolean(true);
		}), Version.V26_2);
		assertEquals(42, packet.entityId);
		assertEquals(1.0, packet.deltaX);
		assertEquals(-0.5, packet.deltaY);
		assertEquals(0.0, packet.deltaZ);
		assertTrue(packet.isGround);
	}

	@Test
	public void testRelMove26_3WithoutStep() {
		NPacketPlayOutRelEntityMove packet = new NPacketPlayOutRelEntityMove();
		PacketSerializer in = of(out -> {
			out.writeVarInt(42);
			out.writeVarInt(1); // ground, no step
			out.writeShort(4096);
			out.writeShort(-2048);
			out.writeShort(0);
		});
		packet.read(in, Version.V26_3);
		assertEquals(42, packet.entityId);
		assertEquals(1.0, packet.deltaX);
		assertEquals(-0.5, packet.deltaY);
		assertEquals(0.0, packet.deltaZ);
		assertTrue(packet.isGround);
		assertEquals(0, in.readableBytes());
	}

	@Test
	public void testRelMove26_3WithSteps() {
		NPacketPlayOutRelEntityMove packet = new NPacketPlayOutRelEntityMove();
		PacketSerializer in = of(out -> {
			out.writeVarInt(42);
			out.writeVarInt(2 << 1); // 2 steps, not on ground
			out.writeVarInt(1); // ticks
			out.writeShort(4096);
			out.writeShort(0);
			out.writeShort(-4096);
			out.writeVarInt(3); // ticks
			out.writeShort(4096);
			out.writeShort(2048);
			out.writeShort(0);
		});
		packet.read(in, Version.V26_3);
		assertEquals(2.0, packet.deltaX);
		assertEquals(0.5, packet.deltaY);
		assertEquals(-1.0, packet.deltaZ);
		assertFalse(packet.isGround);
		assertEquals(0, in.readableBytes());
	}

	@Test
	public void testRelMove26_3WithTooManySteps() {
		// the reading must stop at the end of the buffer whatever the announced amount is
		assertThrows(IndexOutOfBoundsException.class, () -> new NPacketPlayOutRelEntityMove().read(of(out -> {
			out.writeVarInt(42);
			out.writeVarInt(Integer.MAX_VALUE); // ground + more than 1 billion steps
			out.writeVarInt(1);
			out.writeShort(1);
			out.writeShort(1);
			out.writeShort(1);
		}), Version.V26_3));
	}

	@Test
	public void testRelMoveLook26_3() {
		NPacketPlayOutRelEntityMoveLook packet = new NPacketPlayOutRelEntityMoveLook();
		PacketSerializer in = of(out -> {
			out.writeVarInt(42);
			out.writeVarInt(1 << 1 | 1); // 1 step, on ground
			out.writeVarInt(1); // ticks
			out.writeShort(-4096);
			out.writeShort(0);
			out.writeShort(8192);
			out.writeByte(64);
			out.writeByte(-32);
		});
		packet.read(in, Version.V26_3);
		assertEquals(-1.0, packet.deltaX);
		assertEquals(0.0, packet.deltaY);
		assertEquals(2.0, packet.deltaZ);
		assertEquals(64, packet.yaw);
		assertEquals(-32, packet.pitch);
		assertTrue(packet.isGround);
		assertEquals(0, in.readableBytes());
	}

	@Test
	public void testRelLook() {
		NPacketPlayOutRelEntityLook old = new NPacketPlayOutRelEntityLook();
		old.read(of(out -> {
			out.writeVarInt(42);
			out.writeByte(64);
			out.writeByte(0); // a pitch that would be read as "not on ground" by the 26.3 format
			out.writeBoolean(true);
		}), Version.V26_2);
		assertEquals(64, old.yaw);
		assertEquals(0, old.pitch);
		assertTrue(old.isGround);

		NPacketPlayOutRelEntityLook packet = new NPacketPlayOutRelEntityLook();
		PacketSerializer in = of(out -> {
			out.writeVarInt(42);
			out.writeBoolean(true);
			out.writeByte(64);
			out.writeByte(-32);
		});
		packet.read(in, Version.V26_3);
		assertEquals(42, packet.entityId);
		assertEquals(64, packet.yaw);
		assertEquals(-32, packet.pitch);
		assertTrue(packet.isGround);
		assertEquals(0, in.readableBytes());
	}
}
