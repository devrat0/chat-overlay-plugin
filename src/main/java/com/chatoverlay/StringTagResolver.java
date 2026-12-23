package com.chatoverlay;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Expands message-local values such as quest names, XP, coin amounts and pronouns before stripping markup.
 * Tags are resolved left to right because a message may redefine a name, e.g. {@code <int_0=18>...<int_0=183744>}.
 */
public final class StringTagResolver
{
	/** Matches {@code <name>}, {@code <name=value>}, {@code <name:format>} and {@code <switch,name,options>}. */
	private static final Pattern VALUE_TAG = Pattern.compile(
		"<(?:switch,)?((?:str|int|long)_[a-z0-9_]+)(?:([=:,])([^<>]*))?>", Pattern.CASE_INSENSITIVE);

	private StringTagResolver() {}

	public static String resolve(String text)
	{
		if (text == null || text.isEmpty())
		{
			return text;
		}

		Matcher matcher = VALUE_TAG.matcher(text);
		if (!matcher.find())
		{
			return text;
		}

		Map<String, String> values = new HashMap<>();
		StringBuffer resolved = new StringBuffer(text.length());
		do
		{
			String key = matcher.group(1).toLowerCase(Locale.ROOT);
			String operator = matcher.group(2);
			String argument = matcher.group(3);
			String replacement = "";
			if ("=".equals(operator))
			{
				values.put(key, argument);
			}
			else if (",".equals(operator))
			{
				replacement = selectOption(values.get(key), argument.split(",", -1));
			}
			else
			{
				replacement = values.getOrDefault(key, "");
				if ("spacer".equals(argument))
				{
					replacement = addThousandsSeparators(replacement);
				}
			}
			matcher.appendReplacement(resolved, Matcher.quoteReplacement(replacement));
		}
		while (matcher.find());
		matcher.appendTail(resolved);
		return resolved.toString();
	}

	/** Returns the option at the given index, or the last option if the index is missing or out of range. */
	private static String selectOption(String index, String[] options)
	{
		try
		{
			int i = Integer.parseInt(index);
			if (i >= 0 && i < options.length)
			{
				return options[i];
			}
		}
		catch (NumberFormatException ignored) {}
		return options[options.length - 1];
	}

	private static String addThousandsSeparators(String value)
	{
		try
		{
			return String.format(Locale.US, "%,d", Long.parseLong(value));
		}
		catch (NumberFormatException e)
		{
			return value;
		}
	}
}
