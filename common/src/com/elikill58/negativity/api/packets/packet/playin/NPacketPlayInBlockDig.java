package com.elikill58.negativity.api.packets.packet.playin;

import com.elikill58.negativity.api.block.BlockFace;
import com.elikill58.negativity.api.block.BlockPosition;
import com.elikill58.negativity.api.packets.LocatedPacket;
import com.elikill58.negativity.api.packets.PacketType;
import com.elikill58.negativity.api.packets.nms.PacketSerializer;
import com.elikill58.negativity.api.packets.packet.NPacketPlayIn;
import com.elikill58.negativity.universal.Version;

public class NPacketPlayInBlockDig implements NPacketPlayIn, LocatedPacket {

	public DigAction action;
	public BlockPosition pos;
	public BlockFace face;
	
	public NPacketPlayInBlockDig() {
		
	}
	
	@Override
	public void read(PacketSerializer serializer, Version version) {
		this.action = version.isNewerOrEquals(Version.V26_3) ? DigAction.getById26_3(serializer.readVarInt()) : serializer.getEnum(DigAction.class);
		this.pos = serializer.readBlockPosition(version);
		this.face = BlockFace.getById(serializer.readUnsignedByte());
	}

	@Override
	public double getX() {
		return pos.getX();
	}

	@Override
	public double getY() {
		return pos.getY();
	}

	@Override
	public double getZ() {
		return pos.getZ();
	}

	@Override
	public PacketType getPacketType() {
		return PacketType.Client.BLOCK_DIG;
	}
	
	public static enum DigAction {

		START_DIGGING,
		CANCEL_DIGGING,
		FINISHED_DIGGING,
		
		/**
		 * Drop the entire of the item stack
		 */
		DROP_ITEM_STACK,
		
		/**
		 * Drop one item
		 */
		DROP_ITEM,
		
		/**
		 * The finished action can correspond to:<br>
		 * - Shoot arrow<br>
		 * - Finish eating<br>
		 * - Use bucket<br>
		 * - ...
		 */
		FINISH_ACTION,
		
		/**
		 * Action when item is swipped between two item
		 */
		SWAP_ITEM,

		/**
		 * Stab attack, with a spear for example
		 */
		STAB,

		/**
		 * Since MC 26.3 - The player keeps digging the same block, but from another face
		 */
		CHANGE_DIRECTION;

		/**
		 * Order of actions since MC 26.3: the direction change is sent just after the start.<br>
		 * Before, the ID of an action is its ordinal.
		 */
		private static final DigAction[] ORDER_26_3 = { START_DIGGING, CHANGE_DIRECTION, CANCEL_DIGGING, FINISHED_DIGGING, DROP_ITEM_STACK, DROP_ITEM, FINISH_ACTION, SWAP_ITEM, STAB };

		/**
		 * Get the action sent by MC 26.3 and more
		 * 
		 * @param id the ID of the action
		 * @return the action or null if the ID is unknown
		 */
		public static DigAction getById26_3(int id) {
			return id >= 0 && id < ORDER_26_3.length ? ORDER_26_3[id] : null;
		}
	}
}
