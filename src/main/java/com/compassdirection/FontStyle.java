package com.compassdirection;

import java.awt.Font;
import java.awt.FontFormatException;
import java.io.IOException;
import java.io.InputStream;
import net.runelite.client.ui.FontManager;

/**
 * Fonts available for the letters. Only fonts that always exist are offered: Java's logical
 * fonts (present on every Java installation), the RuneScape fonts that ship with RuneLite, and
 * Quicksand, bundled with this plugin under the SIL Open Font License (see fonts/OFL.txt).
 */
public enum FontStyle
{
	SANS_SERIF("Sans Serif"),
	SERIF("Serif"),
	MONOSPACED("Monospaced"),
	ROUNDED("Rounded"),
	RUNESCAPE("RuneScape Regular"),
	RUNESCAPE_BOLD("RuneScape Bold"),
	PIXEL("Pixel");

	private final String displayName;

	FontStyle(String displayName)
	{
		this.displayName = displayName;
	}

	@Override
	public String toString()
	{
		return displayName;
	}

	/** Bold only applies to fonts that have a real bold face; the RuneScape fonts have a fixed weight. */
	boolean supportsBold()
	{
		return this == SANS_SERIF || this == SERIF || this == MONOSPACED || this == ROUNDED;
	}

	/** Pixel fonts are drawn without anti-aliasing and on whole pixels so they stay sharp. */
	boolean isPixelFont()
	{
		return this == PIXEL;
	}

	Font create(int size, boolean bold)
	{
		int style = bold && supportsBold() ? Font.BOLD : Font.PLAIN;
		switch (this)
		{
			case SERIF:
				return new Font(Font.SERIF, style, size);
			case MONOSPACED:
				return new Font(Font.MONOSPACED, style, size);
			case ROUNDED:
			{
				Font rounded = bold ? Quicksand.BOLD : Quicksand.REGULAR;
				return rounded != null ? rounded.deriveFont((float) size) : new Font(Font.SANS_SERIF, style, size);
			}
			case RUNESCAPE:
				return derive(FontManager.getRunescapeFont(), size);
			case RUNESCAPE_BOLD:
				return derive(FontManager.getRunescapeBoldFont(), size);
			case PIXEL:
				return derive(FontManager.getRunescapeSmallFont(), size);
			case SANS_SERIF:
			default:
				return new Font(Font.SANS_SERIF, style, size);
		}
	}

	/** The bundled Quicksand faces, read from the plugin jar once, the first time Rounded is chosen. */
	static final class Quicksand
	{
		static final Font REGULAR = load("Quicksand-Regular.ttf");
		static final Font BOLD = load("Quicksand-Bold.ttf");

		private Quicksand()
		{
		}

		/** @return the font, or null if it cannot be read (Rounded then falls back to Sans Serif) */
		static Font load(String file)
		{
			try (InputStream in = FontStyle.class.getResourceAsStream("fonts/" + file))
			{
				return in == null ? null : Font.createFont(Font.TRUETYPE_FONT, in);
			}
			catch (IOException | FontFormatException e)
			{
				return null;
			}
		}
	}

	/** Falls back to Sans Serif if a RuneLite font is unavailable. */
	static Font derive(Font base, int size)
	{
		return base != null ? base.deriveFont((float) size) : new Font(Font.SANS_SERIF, Font.BOLD, size);
	}
}
