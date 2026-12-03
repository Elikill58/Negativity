package com.elikill58.negativity.universal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class VersionTest {

	@Test
	public void testGetName() {
		assertEquals("1.8.8", Version.V1_8.getName());
		assertEquals("1.20", Version.V1_20.getName());
		assertEquals("1.21", Version.V1_21.getName());
		assertEquals("lower", Version.LOWER.getName());
		assertEquals("higher", Version.HIGHER.getName());
	}

	@Test
	public void testGetPower() {
		assertEquals(8.0, Version.V1_8.getPower());
		assertEquals(20.0, Version.V1_20.getPower());
		assertEquals(0.0, Version.LOWER.getPower());
		assertEquals(42.0, Version.HIGHER.getPower());
	}

	@Test
	public void testProtocolNumbers() {
		assertEquals(47, Version.V1_8.getLastProtocolNumber());
		assertEquals(6, Version.V1_8.getFirstProtocolNumber());
		assertEquals(767, Version.V1_21.getFirstProtocolNumber());
	}

	@Test
	public void testIsNewerThan() {
		assertTrue(Version.V1_20.isNewerThan(Version.V1_19));
		assertTrue(Version.V1_21.isNewerThan(Version.V1_8));
		assertFalse(Version.V1_8.isNewerThan(Version.V1_20));
		assertFalse(Version.V1_20.isNewerThan(Version.V1_20));
		assertTrue(Version.HIGHER.isNewerThan(Version.LOWER));
	}

	@Test
	public void testIsNewerOrEquals() {
		assertTrue(Version.V1_20.isNewerOrEquals(Version.V1_20));
		assertTrue(Version.V1_20.isNewerOrEquals(Version.V1_19));
		assertFalse(Version.V1_8.isNewerOrEquals(Version.V1_20));
	}

	@Test
	public void testHasProtocolNumber() {
		assertTrue(Version.V1_8.hasProtocolNumber(47));
		assertTrue(Version.V1_8.hasProtocolNumber(6));
		assertTrue(Version.V1_8.hasProtocolNumber(20));
		assertFalse(Version.V1_8.hasProtocolNumber(48));
		assertFalse(Version.V1_8.hasProtocolNumber(5));
	}

	@Test
	public void testGetVersionByName() {
		assertEquals(Version.V1_8, Version.getVersionByName("1.8.8"));
		assertEquals(Version.V1_20, Version.getVersionByName("1.20"));
		assertEquals(Version.V1_21, Version.getVersionByName("1.21"));
	}

	@Test
	public void testGetVersionByNameFallbackHigher() {
		assertEquals(Version.HIGHER, Version.getVersionByName("99.99.99"));
	}

	@Test
	public void testGetVersionByProtocolID() {
		assertEquals(Version.V1_8, Version.getVersionByProtocolID(47));
		assertEquals(Version.V1_9, Version.getVersionByProtocolID(48));
		assertEquals(Version.V1_21, Version.getVersionByProtocolID(767));
	}

	@Test
	public void testVersion26() {
		// protocol numbers come from the version.json of the official server jars
		assertEquals(Version.V1_21_11, Version.getVersionByProtocolID(774));
		assertEquals(Version.V26_1, Version.getVersionByProtocolID(775));
		assertEquals(Version.V26_2, Version.getVersionByProtocolID(776));
		assertEquals(Version.V26_3, Version.getVersionByProtocolID(777));
		assertEquals(Version.HIGHER, Version.getVersionByProtocolID(778));

		assertEquals(Version.V26_1, Version.getVersionByName("26.1"));
		assertEquals(Version.V26_1, Version.getVersionByName("26.1.2"));
		assertEquals(Version.V26_2, Version.getVersionByName("26.2"));
		assertEquals(Version.V26_3, Version.getVersionByName("26.3"));
		assertEquals(Version.V26_1, Version.getVersionByName("v26_1"));
		assertEquals(Version.V1_21_11, Version.getVersionByName("1.21.11"));

		// year versions are newer than all 1.x, and older than the unknown newer one
		assertTrue(Version.V26_1.isNewerThan(Version.V1_21_11));
		assertTrue(Version.V26_2.isNewerThan(Version.V26_1));
		assertTrue(Version.V26_3.isNewerThan(Version.V26_2));
		assertTrue(Version.HIGHER.isNewerThan(Version.V26_3));
		assertTrue(Version.V26_1.isNewerOrEquals(Version.V1_8));
	}

	@Test
	public void testGetVersionByProtocolIDBounds() {
		assertEquals(Version.LOWER, Version.getVersionByProtocolID(0));
		assertEquals(Version.LOWER, Version.getVersionByProtocolID(5));
		assertEquals(Version.HIGHER, Version.getVersionByProtocolID(9999));
	}
}
