package com.compassdirection;

import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.SpritePixels;
import net.runelite.api.gameval.SpriteID;

/**
 * Owns Compass Direction's changes to the compass image. The image is only replaced while no
 * other plugin customizes the compass, and is only put back if this plugin replaced it.
 * All methods except {@link #start()}, {@link #stop()} and {@link #getMode()} run on the client thread.
 */
@Singleton
class CompassController
{
	private final Client client;
	private final CompassCompatibility compatibility;
	private final CompassDirectionConfig config;

	// Standard compass from the game cache and the same image without its N, built once.
	private SpritePixels standardCompass;
	private SpritePixels compassWithoutN;
	// The standard compass could not be edited safely (unexpected artwork); keep its N.
	private boolean cannotEdit;
	// Whether the compass currently shown is ours, so restoring never overwrites another plugin's.
	private boolean applied;

	// Work queued on the client thread can still run after stop(); it must then do nothing.
	private volatile boolean active;
	private volatile CompassMode mode = CompassMode.LETTERS_BY_OTHER;

	@Inject
	CompassController(Client client, CompassCompatibility compatibility, CompassDirectionConfig config)
	{
		this.client = client;
		this.compatibility = compatibility;
		this.config = config;
	}

	void start()
	{
		active = true;
	}

	void stop()
	{
		active = false;
		mode = CompassMode.LETTERS_BY_OTHER;
	}

	CompassMode getMode()
	{
		return mode;
	}

	/**
	 * Works out which plugins own the compass and updates the compass image to match.
	 *
	 * @return false while the sprite cache is not loaded yet, so the client thread retries
	 */
	boolean refresh()
	{
		if (!active)
		{
			return true;
		}

		CompassMode wanted = compatibility.detect();
		if (wanted == CompassMode.REPLACE_N && !config.showCustomNorth())
		{
			// Custom N turned off: show the game's own N again.
			restore();
			wanted = CompassMode.KEEP_TEXTURE;
		}
		else if (wanted == CompassMode.REPLACE_N)
		{
			if (!load())
			{
				return false;
			}
			if (cannotEdit)
			{
				// Keep the game's N rather than risk damaging the compass.
				wanted = CompassMode.KEEP_TEXTURE;
			}
			else
			{
				client.setCompass(compassWithoutN);
				applied = true;
			}
		}
		else
		{
			// Hand the compass back before the other plugin applies its own.
			restore();
		}
		mode = wanted;
		return true;
	}

	/** Puts the standard compass back, but only if the compass shown is the one this plugin set. */
	void restore()
	{
		if (applied)
		{
			client.setCompass(standardCompass);
			applied = false;
		}
	}

	private boolean load()
	{
		if (standardCompass != null)
		{
			return true;
		}
		SpritePixels[] sprites = client.getIndexSprites() == null ? null
			: client.getSprites(client.getIndexSprites(), SpriteID.COMPASS, 0);
		if (sprites == null || sprites.length == 0 || sprites[0] == null)
		{
			return false;
		}

		SpritePixels original = sprites[0];
		int[] pixels = NorthEraser.erase(original.getPixels(), original.getWidth(), original.getHeight());
		if (pixels == null)
		{
			cannotEdit = true;
		}
		else
		{
			SpritePixels erased = client.createSpritePixels(pixels, original.getWidth(), original.getHeight());
			erased.setMaxWidth(original.getMaxWidth());
			erased.setMaxHeight(original.getMaxHeight());
			erased.setOffsetX(original.getOffsetX());
			erased.setOffsetY(original.getOffsetY());
			compassWithoutN = erased;
		}
		standardCompass = original;
		return true;
	}
}
