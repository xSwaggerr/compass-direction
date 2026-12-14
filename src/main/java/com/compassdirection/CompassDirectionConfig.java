package com.compassdirection;

import java.awt.Color;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup(CompassDirectionConfig.GROUP)
public interface CompassDirectionConfig extends Config
{
	String GROUP = "compassdirection";

	@ConfigSection(
		name = "Direction Colors",
		description = "Color of each cardinal direction",
		position = 0
	)
	String COLORS = "colors";

	@ConfigSection(
		name = "Appearance",
		description = "Font and outline of the letters",
		position = 1
	)
	String APPEARANCE = "appearance";

	@ConfigSection(
		name = "Positioning",
		description = "Where the letters sit around the compass",
		position = 2
	)
	String POSITIONING = "positioning";

	@ConfigItem(keyName = "northColor", name = "North Color (N)", description = "Color of the N", position = 0, section = COLORS)
	default Color northColor()
	{
		return Color.WHITE;
	}

	@ConfigItem(keyName = "eastColor", name = "East Color (E)", description = "Color of the E", position = 1, section = COLORS)
	default Color eastColor()
	{
		return Color.WHITE;
	}

	@ConfigItem(keyName = "southColor", name = "South Color (S)", description = "Color of the S", position = 2, section = COLORS)
	default Color southColor()
	{
		return Color.WHITE;
	}

	@ConfigItem(keyName = "westColor", name = "West Color (W)", description = "Color of the W", position = 3, section = COLORS)
	default Color westColor()
	{
		return Color.WHITE;
	}

	@ConfigItem(
		keyName = "showCustomNorth",
		name = "Show Custom North (N)",
		description = "Display a customizable North indicator over the compass's original N indicator.",
		position = 0,
		section = APPEARANCE
	)
	default boolean showCustomNorth()
	{
		return true;
	}

	@ConfigItem(
		keyName = "fontStyle",
		name = "Font Style",
		description = "Font used for the letters. Rounded is the bundled Quicksand font. Pixel is drawn sharp, without smoothing.",
		position = 1,
		section = APPEARANCE
	)
	default FontStyle fontStyle()
	{
		return FontStyle.SANS_SERIF;
	}

	@Range(min = 8, max = 50)
	@Units(Units.PIXELS)
	@ConfigItem(
		keyName = "fontSize",
		name = "Font Size",
		description = "Size of the letters. Larger values may make the letters overlap the needle, each other or nearby interface.",
		position = 2,
		section = APPEARANCE
	)
	default int fontSize()
	{
		return 11;
	}

	@ConfigItem(
		keyName = "boldText",
		name = "Bold Text",
		description = "Use bold letters. Applies to Sans Serif, Serif, Monospaced and Rounded; the RuneScape and Pixel fonts have a fixed weight.",
		position = 3,
		section = APPEARANCE
	)
	default boolean boldText()
	{
		return true;
	}

	@ConfigItem(keyName = "textOutline", name = "Text Outline", description = "Draw an outline around each letter", position = 4, section = APPEARANCE)
	default boolean textOutline()
	{
		return true;
	}

	@Range(min = 1, max = 3)
	@Units(Units.PIXELS)
	@ConfigItem(keyName = "outlineThickness", name = "Outline Thickness", description = "Width of the outline around each letter", position = 5, section = APPEARANCE)
	default int outlineThickness()
	{
		return 1;
	}

	@ConfigItem(keyName = "outlineColor", name = "Outline Color", description = "Color of the letter outline", position = 6, section = APPEARANCE)
	default Color outlineColor()
	{
		return Color.BLACK;
	}

	@Range(min = 40, max = 100)
	@Units(Units.PERCENT)
	@ConfigItem(
		keyName = "letterDistance",
		name = "Letter Distance",
		description = "Distance of the letters from the compass center, as a percentage of the compass radius. Higher moves them toward the edge.",
		position = 0,
		section = POSITIONING
	)
	default int letterDistance()
	{
		return 72;
	}

	@Range(min = -10, max = 10)
	@Units(Units.PIXELS)
	@ConfigItem(
		keyName = "horizontalOffset",
		name = "Horizontal Offset",
		description = "Moves all letters sideways. Negative moves left, positive moves right.",
		position = 1,
		section = POSITIONING
	)
	default int horizontalOffset()
	{
		return 0;
	}

	@Range(min = -10, max = 10)
	@Units(Units.PIXELS)
	@ConfigItem(
		keyName = "verticalOffset",
		name = "Vertical Offset",
		description = "Moves all letters up or down. Negative moves up, positive moves down.",
		position = 2,
		section = POSITIONING
	)
	default int verticalOffset()
	{
		return 0;
	}
}
