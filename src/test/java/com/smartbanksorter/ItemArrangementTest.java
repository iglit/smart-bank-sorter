package com.smartbanksorter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import org.junit.Test;

public class ItemArrangementTest
{
	private static List<Integer> sorted(ItemArrangement a, String category, Integer... ids)
	{
		List<Integer> list = new ArrayList<>(Arrays.asList(ids));
		list.sort(a.<Integer>comparator(category, id -> id, Comparator.naturalOrder()));
		return list;
	}

	@Test
	public void droppingAnItemOnAnotherTakesItsPlace()
	{
		ItemArrangement a = ItemArrangement.parse("");
		// Forward: 1 onto 3 goes where 3 was, 3 shifts back.
		a.move("Crafting", Arrays.asList(1, 2, 3, 4), 1, 3);
		assertEquals("Crafting: 2, 3, 1, 4", a.text());
		// Backward: 4 onto 2 goes where 2 was.
		a.move("Crafting", Arrays.asList(2, 3, 1, 4), 4, 2);
		assertEquals("Crafting: 4, 2, 3, 1", a.text());
	}

	@Test
	public void unarrangedItemsFollowInTheUsualOrder()
	{
		ItemArrangement a = ItemArrangement.parse("Crafting: 30, 10");
		assertEquals(Arrays.asList(30, 10, 5, 20), sorted(a, "Crafting", 20, 10, 5, 30));
		// Other categories keep the usual order.
		assertEquals(Arrays.asList(5, 10, 20, 30), sorted(a, "Mining", 20, 10, 5, 30));
	}

	@Test
	public void itemsShownButNotYetArrangedKeepTheirPlace()
	{
		ItemArrangement a = ItemArrangement.parse("Crafting: 30, 10");
		// A new deposit, 5, shows after the arranged items; dragging 20 keeps 5 ahead of it.
		a.move("Crafting", Arrays.asList(30, 10, 5, 20, 40), 40, 10);
		assertEquals("Crafting: 30, 40, 10, 5, 20", a.text());
	}

	@Test
	public void itemsOutOfViewKeepTheirPlace()
	{
		// Only some of the category shows, in a search or a tab: the others stay where they were.
		ItemArrangement a = ItemArrangement.parse("Crafting: 1, 2, 3, 4, 5");
		a.move("Crafting", Arrays.asList(2, 5), 5, 2);
		assertEquals("Crafting: 1, 5, 2, 3, 4", a.text());
	}

	@Test
	public void resetRenameAndText()
	{
		ItemArrangement a = ItemArrangement.parse("Crafting: 1, 2\nbad line\nMining: x, 7\n");
		assertEquals("Crafting: 1, 2\nMining: 7", a.text());
		a.rename("Crafting", "Gems");
		assertTrue(a.has("Gems"));
		assertFalse(a.has("Crafting"));
		a.reset("Gems");
		assertEquals("Mining: 7", a.text());
		// Dropping an item on itself changes nothing.
		a.move("Mining", Arrays.asList(7, 8), 8, 8);
		assertEquals("Mining: 7", a.text());
	}
}
