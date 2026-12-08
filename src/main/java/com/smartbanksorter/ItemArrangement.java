package com.smartbanksorter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;

/**
 * The order the user dragged items into, per category: "Category: id, id, id" lines. Items a category's order doesn't
 * list go after the ones it does, in the usual order.
 */
final class ItemArrangement
{
	private final Map<String, List<Integer>> orders = new LinkedHashMap<>();

	static ItemArrangement parse(String text)
	{
		ItemArrangement arrangement = new ItemArrangement();
		for (String line : text.split("\\R"))
		{
			// Item IDs have no colon, so the last one ends the category name.
			int colon = line.lastIndexOf(':');
			if (colon <= 0)
			{
				continue;
			}
			List<Integer> ids = new ArrayList<>();
			for (String id : line.substring(colon + 1).split(","))
			{
				try
				{
					ids.add(Integer.parseInt(id.trim()));
				}
				catch (NumberFormatException e)
				{
					// Not an item ID: skipped.
				}
			}
			if (!ids.isEmpty())
			{
				arrangement.orders.put(line.substring(0, colon).trim(), ids);
			}
		}
		return arrangement;
	}

	String text()
	{
		List<String> lines = new ArrayList<>();
		orders.forEach((category, ids) ->
		{
			List<String> parts = new ArrayList<>();
			ids.forEach(id -> parts.add(String.valueOf(id)));
			lines.add(category + ": " + String.join(", ", parts));
		});
		return String.join("\n", lines);
	}

	boolean has(String category)
	{
		return orders.containsKey(category);
	}

	/**
	 * The category's arranged items first, in the order the user put them, then the rest in {@code fallback} order.
	 */
	<T> Comparator<T> comparator(String category, ToIntFunction<T> itemId, Comparator<T> fallback)
	{
		List<Integer> order = orders.get(category);
		if (order == null)
		{
			return fallback;
		}
		Map<Integer, Integer> positions = new LinkedHashMap<>();
		for (int i = 0; i < order.size(); i++)
		{
			positions.putIfAbsent(order.get(i), i);
		}
		return Comparator.<T>comparingInt(t -> positions.getOrDefault(itemId.applyAsInt(t), Integer.MAX_VALUE))
			.thenComparing(fallback);
	}

	/**
	 * Moves {@code dragged} to where {@code target} is, shifting the items between along by one, as the bank's insert
	 * mode does.
	 *
	 * @param shown the category's items as they're shown now, top to bottom: an item the order doesn't list yet is
	 *              added where it shows, so dragging one item doesn't send the others to the end
	 */
	void move(String category, Collection<Integer> shown, int dragged, int target)
	{
		if (dragged == target)
		{
			return;
		}
		List<Integer> order = new ArrayList<>(orders.getOrDefault(category, Collections.emptyList()));
		for (int id : shown)
		{
			if (!order.contains(id))
			{
				order.add(id);
			}
		}
		if (!order.contains(dragged) || !order.contains(target))
		{
			return;
		}
		int to = order.indexOf(target);
		order.remove(Integer.valueOf(dragged));
		order.add(to, dragged);
		orders.put(category, order);
	}

	void reset(String category)
	{
		orders.remove(category);
	}

	void rename(String from, String to)
	{
		List<Integer> order = orders.remove(from);
		if (order != null)
		{
			orders.put(to, order);
		}
	}
}
