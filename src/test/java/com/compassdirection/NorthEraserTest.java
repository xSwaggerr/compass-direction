package com.compassdirection;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import org.junit.Test;

/**
 * Uses a synthetic compass shaped like the game's: radial gradient, red ticks on all sides except
 * north, a dark N above the needle, and a red/blue needle in the middle.
 */
public class NorthEraserTest
{
	static final int SIZE = 51;
	private static final int C = 25;
	private static final int TICK = 0xFFA00000;
	private static final int LETTER = 0xFF302820;

	static int gradient(int x, int y)
	{
		int v = (int) Math.max(40, 220 - Math.hypot(x - C, y - C) * 7);
		return 0xFF000000 | v << 16 | v << 8 | (v - 20);
	}

	private static boolean needle(int x, int y)
	{
		return Math.abs(x - C) <= 3 && Math.abs(y - C) <= 7;
	}

	private static boolean letterN(int x, int y)
	{
		return y >= 10 && y <= 16 && (x == 23 || x == 27 || (x - 23 == y - 10 && x <= 27));
	}

	static int[] compass()
	{
		int[] px = new int[SIZE * SIZE];
		for (int y = 0; y < SIZE; y++)
		{
			for (int x = 0; x < SIZE; x++)
			{
				int p = gradient(x, y);
				if (needle(x, y))
				{
					p = y < C ? 0xFFC00000 : 0xFF0000C0;
				}
				else if (letterN(x, y))
				{
					p = LETTER;
				}
				px[y * SIZE + x] = p;
			}
		}
		// Ticks at east, south and west; the N takes the north tick's place.
		px[C * SIZE + 38] = TICK;
		px[38 * SIZE + C] = TICK;
		px[C * SIZE + 12] = TICK;
		return px;
	}

	@Test
	public void removesLetterAndRebuildsDial()
	{
		int[] out = NorthEraser.erase(compass(), SIZE, SIZE);
		for (int y = 0; y < SIZE; y++)
		{
			for (int x = 0; x < SIZE; x++)
			{
				if (letterN(x, y) && !(x == C && y == 12))
				{
					assertEquals("letter pixel " + x + "," + y, gradient(x, y), out[y * SIZE + x]);
				}
			}
		}
		// The missing north tick appears, mirrored from the other three.
		assertEquals(TICK, out[12 * SIZE + C]);
	}

	@Test
	public void leavesNeedleAndRestOfDialUntouched()
	{
		int[] in = compass();
		int[] out = NorthEraser.erase(in, SIZE, SIZE);
		for (int y = 0; y < SIZE; y++)
		{
			for (int x = 0; x < SIZE; x++)
			{
				boolean nearLetter = y >= 9 && y <= 17 && x >= 21 && x <= 29;
				if (!nearLetter)
				{
					assertEquals("pixel " + x + "," + y, in[y * SIZE + x], out[y * SIZE + x]);
				}
			}
		}
	}

	@Test
	public void cleanCompassIsUnchanged()
	{
		int[] in = compass();
		for (int y = 9; y <= 17; y++)
		{
			for (int x = 21; x <= 29; x++)
			{
				in[y * SIZE + x] = gradient(x, y);
			}
		}
		in[12 * SIZE + C] = TICK;
		assertArrayEquals(in, NorthEraser.erase(in, SIZE, SIZE));
	}

	@Test
	public void nonSquareSpriteIsNotEdited()
	{
		int[] in = new int[10 * 12];
		in[5] = LETTER;
		assertNull(NorthEraser.erase(in, 10, 12));
	}

	@Test
	public void unfamiliarArtworkIsNotEdited()
	{
		// A custom compass with a large painted area in the north: too unlike the standard N to erase safely.
		int[] in = compass();
		for (int y = 6; y <= 18; y++)
		{
			for (int x = 14; x <= 36; x++)
			{
				in[y * SIZE + x] = 0xFF00FF00;
			}
		}
		assertNull(NorthEraser.erase(in, SIZE, SIZE));
	}

	@Test
	public void inputIsNeverModified()
	{
		int[] in = compass();
		int[] copy = in.clone();
		NorthEraser.erase(in, SIZE, SIZE);
		assertArrayEquals(copy, in);
	}
}
