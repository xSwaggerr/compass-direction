package com.compassdirection;

/** How Compass Direction shares the compass with the player's other plugins. */
enum CompassMode
{
	/** Standard compass: its N is removed and all four letters are drawn. */
	REPLACE_N,
	/**
	 * The compass keeps its own N: a texture from another plugin (never modified), or the standard
	 * compass while Show Custom North is off. E, S and W are drawn, and the custom N is drawn over
	 * the compass's N when Show Custom North is on.
	 */
	KEEP_TEXTURE,
	/** Another plugin already draws all four letters: nothing is drawn, to avoid doubles. */
	LETTERS_BY_OTHER;

	static CompassMode decide(boolean otherPluginDrawsLetters, boolean customTexture)
	{
		if (otherPluginDrawsLetters)
		{
			return LETTERS_BY_OTHER;
		}
		return customTexture ? KEEP_TEXTURE : REPLACE_N;
	}

	/**
	 * @param direction 0 = N, 1 = E, 2 = S, 3 = W
	 * @param customNorth the Show Custom North (N) setting
	 */
	boolean draws(int direction, boolean customNorth)
	{
		return this != LETTERS_BY_OTHER && (direction != 0 || customNorth);
	}
}
