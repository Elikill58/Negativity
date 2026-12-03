package com.elikill58.negativity.api.packets.nms.versions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.elikill58.negativity.api.packets.PacketDirection;
import com.elikill58.negativity.api.packets.PacketType;
import com.elikill58.negativity.api.packets.PacketType.Client;
import com.elikill58.negativity.api.packets.PacketType.Server;
import com.elikill58.negativity.api.packets.nms.NamedVersion;
import com.elikill58.negativity.api.packets.packet.NPacket;
import com.elikill58.negativity.api.packets.packet.playin.NPacketPlayInUseEntity;
import com.elikill58.negativity.api.packets.packet.playin.NPacketPlayInUseEntity.EnumEntityUseAction;

/**
 * IDs below come from the packets registration order of the official server jars.
 */
public class Version26Test {

	private static final PacketDirection IN = PacketDirection.CLIENT_TO_SERVER, OUT = PacketDirection.SERVER_TO_CLIENT;

	private static int count(NamedVersion version, PacketDirection dir) {
		PacketType unset = dir.getUnset();
		int id = 0;
		while (version.getPacketType(dir, id) != unset)
			id++;
		// IDs are continuous: nothing must be registered after the first hole
		for (int i = id; i < id + 300; i++)
			assertEquals(unset, version.getPacketType(dir, i), "Hole in packets of " + version.getName() + " before ID " + i);
		return id;
	}

	private static Set<PacketType> types(NamedVersion version, PacketDirection dir) {
		Set<PacketType> types = new HashSet<>();
		for (int id = count(version, dir) - 1; id >= 0; id--)
			assertTrue(types.add(version.getPacketType(dir, id)), version.getPacketType(dir, id) + " is registered twice in " + version.getName() + " (" + dir + ")");
		return types;
	}

	@Test
	public void testPacketAmount() {
		assertEquals(69, count(new Version26_1(), IN));
		assertEquals(141, count(new Version26_1(), OUT));
		assertEquals(69, count(new Version26_2(), IN));
		assertEquals(141, count(new Version26_2(), OUT));
		assertEquals(69, count(new Version26_3(), IN));
		assertEquals(144, count(new Version26_3(), OUT));
	}

	@Test
	public void testClientPacketIds() {
		for (NamedVersion v : new NamedVersion[] { new Version26_1(), new Version26_2(), new Version26_3() }) {
			assertEquals(Client.TELEPORT_ACCEPT, v.getPacketType(IN, 0), v.getName());
			assertEquals(Client.ATTACK, v.getPacketType(IN, 1), v.getName());
			assertEquals(Client.USE_ENTITY, v.getPacketType(IN, 26), v.getName());
			assertEquals(Client.KEEP_ALIVE, v.getPacketType(IN, 28), v.getName());
			assertEquals(Client.POSITION, v.getPacketType(IN, 30), v.getName());
			assertEquals(Client.GROUND, v.getPacketType(IN, 33), v.getName());
			assertEquals(Client.BLOCK_DIG, v.getPacketType(IN, 41), v.getName());
			assertEquals(Client.USE_ITEM, v.getPacketType(IN, 66), v.getName());
			assertEquals(Client.BLOCK_PLACE, v.getPacketType(IN, 67), v.getName());
			assertEquals(Client.CUSTOM_CLICK_ACTION, v.getPacketType(IN, 68), v.getName());
		}
		assertEquals(Client.SPECTATE_ENTITY, new Version26_1().getPacketType(IN, 62));
		assertEquals(Client.SPECTATOR_ACTION, new Version26_2().getPacketType(IN, 62));
		assertEquals(Client.ARM_ANIMATION, new Version26_1().getPacketType(IN, 63));
		assertEquals(Client.ARM_ANIMATION, new Version26_2().getPacketType(IN, 63));
		// 26.3 replaced the swing by the punch, registered after the pong
		assertEquals(Client.PONG, new Version26_3().getPacketType(IN, 45));
		assertEquals(Client.ARM_ANIMATION, new Version26_3().getPacketType(IN, 46));
		assertEquals(Client.SPECTATOR_ACTION, new Version26_3().getPacketType(IN, 63));
		assertEquals(Client.TELEPORT_TO_ENTITY, new Version26_3().getPacketType(IN, 64));
	}

	@Test
	public void testServerPacketIds() {
		for (NamedVersion v : new NamedVersion[] { new Version26_1(), new Version26_2() }) {
			assertEquals(Server.BUNDLE, v.getPacketType(OUT, 0), v.getName());
			assertEquals(Server.EXPLOSION, v.getPacketType(OUT, 36), v.getName());
			assertEquals(Server.GAME_RULE_VALUES, v.getPacketType(OUT, 39), v.getName());
			assertEquals(Server.KEEP_ALIVE, v.getPacketType(OUT, 44), v.getName());
			assertEquals(Server.LOW_DISK_SPACE_WARNING, v.getPacketType(OUT, 50), v.getName());
			assertEquals(Server.REL_ENTITY_MOVE, v.getPacketType(OUT, 53), v.getName());
			assertEquals(Server.PING, v.getPacketType(OUT, 61), v.getName());
			assertEquals(Server.POSITION, v.getPacketType(OUT, 72), v.getName());
			assertEquals(Server.ENTITY_VELOCITY, v.getPacketType(OUT, 101), v.getName());
			assertEquals(Server.ENTITY_TELEPORT, v.getPacketType(OUT, 125), v.getName());
			assertEquals(Server.DIALOG_SHOW, v.getPacketType(OUT, 140), v.getName());
		}
		NamedVersion v = new Version26_3();
		assertEquals(Server.EXPLOSION, v.getPacketType(OUT, 36));
		assertEquals(Server.ADD_TRANSIENT_BLOCK, v.getPacketType(OUT, 37));
		assertEquals(Server.KEEP_ALIVE, v.getPacketType(OUT, 45));
		assertEquals(Server.REL_ENTITY_MOVE, v.getPacketType(OUT, 54));
		assertEquals(Server.PING, v.getPacketType(OUT, 62));
		assertEquals(Server.POSITION, v.getPacketType(OUT, 73));
		assertEquals(Server.POST_EFFECTS, v.getPacketType(OUT, 83));
		assertEquals(Server.ENTITY_VELOCITY, v.getPacketType(OUT, 103));
		assertEquals(Server.SWING_ANIMATION, v.getPacketType(OUT, 123));
		assertEquals(Server.ENTITY_TELEPORT, v.getPacketType(OUT, 128));
		assertEquals(Server.DIALOG_SHOW, v.getPacketType(OUT, 143));
	}

	/**
	 * 26.1 only added packets to 1.21.11: a packet missing here would be a hole in the copied order
	 */
	@Test
	public void testNoPacketLostSince1_21_11() {
		NamedVersion old = new Version1_21_11(), v = new Version26_1();
		Set<PacketType> in = types(v, IN), out = types(v, OUT);
		assertTrue(in.containsAll(types(old, IN)));
		assertTrue(out.containsAll(types(old, OUT)));
		in.removeAll(types(old, IN));
		out.removeAll(types(old, OUT));
		assertEquals(new HashSet<PacketType>(java.util.Arrays.asList(Client.ATTACK, Client.SET_GAME_RULE, Client.SPECTATE_ENTITY)), in);
		assertEquals(new HashSet<PacketType>(java.util.Arrays.asList(Server.GAME_RULE_VALUES, Server.LOW_DISK_SPACE_WARNING)), out);
	}

	@Test
	public void testAttackIsDecodedAsUseEntity() {
		for (NamedVersion v : new NamedVersion[] { new Version26_1(), new Version26_2(), new Version26_3() }) {
			NPacket attack = v.getPacket(IN, 1);
			assertEquals(Client.USE_ENTITY, attack.getPacketType(), v.getName());
			assertEquals(EnumEntityUseAction.ATTACK, assertInstanceOf(NPacketPlayInUseEntity.class, attack).action, v.getName());

			NPacket interact = v.getPacket(IN, 26);
			assertEquals(Client.USE_ENTITY, interact.getPacketType(), v.getName());
			assertFalse(assertInstanceOf(NPacketPlayInUseEntity.class, interact).action == EnumEntityUseAction.ATTACK, v.getName());
		}
	}
}
