package com.chatoverlay;

import static org.junit.Assert.assertEquals;

import net.runelite.api.ChatMessageType;
import org.junit.Test;

public class StringTagResolverTest
{
	private static void assertResolves(String expected, String raw)
	{
		assertEquals(expected, StringTagResolver.resolve(raw));
	}

	@Test
	public void expandsXpMilestone()
	{
		assertResolves("Player has reached 17,000,000 XP in Sailing.",
			"<int_0=17000000>Player has reached <int_0:spacer> XP in Sailing.");
	}

	@Test
	public void expandsReusedNamesLeftToRight()
	{
		assertResolves("Player received a drop: 18 x Runite ore (183,744 coins).",
			"Player received a drop: <int_0=18><int_0:spacer> x Runite ore<int_0=183744> (<int_0:spacer> coins).");
	}

	@Test
	public void expandsLongBeyondIntRange()
	{
		assertResolves("Player has defeated Other and received (3,000,000,000 coins) worth of loot!",
			"<long_0=3000000000>Player has defeated Other and received (<long_0:spacer> coins) worth of loot!");
	}

	@Test
	public void selectsPronoun()
	{
		String message = ">Player feels something weird sneaking into <switch,int_p1,his,her,their> backpack";
		String expected = "Player feels something weird sneaking into %s backpack";
		assertResolves(String.format(expected, "his"), "<int_p1=0" + message);
		assertResolves(String.format(expected, "her"), "<int_p1=1" + message);
		assertResolves(String.format(expected, "their"), "<int_p1=2" + message);
	}

	@Test
	public void invalidSwitchValueUsesLastOption()
	{
		assertResolves("their", "<int_p1=7><switch,int_p1,his,her,their>");
		assertResolves("their", "<int_p1=-1><switch,int_p1,his,her,their>");
		assertResolves("their", "<switch,int_p1,his,her,their>");
	}

	@Test
	public void expandsStringsAndUnformattedValues()
	{
		assertResolves("Completed Dragon Slayer: 1500", "<str_0=Dragon Slayer><int_0=1500>Completed <str_0>: <int_0>");
	}

	@Test
	public void leavesOtherMarkupAndPlainTextAlone()
	{
		assertResolves("<col=ff0000>1,000</col> <img=2> a <lt>b<gt>",
			"<int_0=1000><col=ff0000><int_0:spacer></col> <img=2> a <lt>b<gt>");
		assertResolves("hello", "hello");
		assertResolves(null, null);
	}

	@Test
	public void chatLinePlainMessageContainsValues()
	{
		ChatLine line = new ChatLine(null, null, null,
			"<int_0=17000000>Player has reached <int_0:spacer> XP in Sailing.",
			ChatCategory.CLAN, ChatMessageType.CLAN_MESSAGE);
		assertEquals("Player has reached 17,000,000 XP in Sailing.", line.getPlainMessage());
	}
}
