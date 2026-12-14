package com.compassdirection;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class DirectionsTest
{
	private static final String LETTERS = "NESW";
	// Camera yaw in JAU14 when facing N, E, S, W (yaw grows anticlockwise from north).
	private static final int[] FACING_YAW = {0, 12288, 8192, 4096};

	/** Letters at top, right, bottom, left for a camera facing the given direction. */
	private static String layout(int yaw)
	{
		char[] slots = new char[4];
		for (int d = 0; d < 4; d++)
		{
			double angle = Directions.screenAngle(d, Directions.yawRadians(yaw));
			int slot = Math.floorMod((int) Math.round(angle / (Math.PI / 2)), 4);
			slots[slot] = LETTERS.charAt(d);
		}
		return new String(slots);
	}

	@Test
	public void cardinalCameraDirectionsMatchSpecTable()
	{
		assertEquals("NESW", layout(FACING_YAW[0]));
		assertEquals("ESWN", layout(FACING_YAW[1]));
		assertEquals("SWNE", layout(FACING_YAW[2]));
		assertEquals("WNES", layout(FACING_YAW[3]));
	}

	@Test
	public void intermediateAnglesRotateContinuouslyAndStay90DegreesApart()
	{
		for (int yaw = 0; yaw < 16384; yaw += 7)
		{
			double r = Directions.yawRadians(yaw);
			double next = Directions.yawRadians(yaw + 7);
			assertEquals(7 * 2 * Math.PI / 16384, Directions.screenAngle(0, next) - Directions.screenAngle(0, r), 1e-9);
			for (int d = 1; d < 4; d++)
			{
				assertEquals(Math.PI / 2, Directions.screenAngle(d, r) - Directions.screenAngle(d - 1, r), 1e-9);
			}
		}
	}

	@Test
	public void halfwayBetweenNorthAndWestPutsNorthTopRight()
	{
		// Facing north-west (yaw 2048): north is 45 degrees clockwise from the top.
		assertEquals(Math.PI / 4, Directions.screenAngle(0, Directions.yawRadians(2048)), 1e-9);
	}
}
