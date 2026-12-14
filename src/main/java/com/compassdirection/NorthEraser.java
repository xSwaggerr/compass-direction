package com.compassdirection;

/**
 * Removes the "N" from the compass sprite. The compass face is the same in all four quarters
 * apart from the N, so each pixel of the northern quarter is rebuilt as the average of the
 * matching pixels in the east, south and west quarters. Only pixels that clearly differ from
 * that rebuilt dial (the letter and its edge) are replaced; the needle near the centre is never
 * touched.
 */
final class NorthEraser
{
	// The N sits between these distances above the centre, as fractions of the sprite's half-size.
	// The needle tip ends just inside INNER.
	private static final double INNER = 0.30;
	private static final double OUTER = 0.78;
	// Half-width of the northern sector per unit of height (about 37 degrees either side).
	private static final double SECTOR = 0.75;
	// Channel difference above which a pixel counts as part of the letter rather than dithering.
	private static final int THRESHOLD = 28;
	// The standard N is about 30 such pixels. Far more means artwork this was not made for.
	static final int MAX_LETTER_PIXELS = 120;

	private NorthEraser()
	{
	}

	/**
	 * @return a new pixel array without the N, or null if the sprite does not look like the
	 * standard compass and should not be edited
	 */
	static int[] erase(int[] pixels, int width, int height)
	{
		if (width != height || width < 8 || pixels.length != width * height)
		{
			return null;
		}
		int[] out = pixels.clone();

		double c = (width - 1) / 2.0;
		double half = width / 2.0;
		int[] rebuilt = new int[pixels.length];
		boolean[] inSector = new boolean[pixels.length];
		boolean[] letter = new boolean[pixels.length];
		int letterPixels = 0;

		for (int y = 0; y < height; y++)
		{
			for (int x = 0; x < width; x++)
			{
				double dx = x - c;
				double up = c - y;
				if (up < INNER * half || up > OUTER * half || Math.abs(dx) > SECTOR * up)
				{
					continue;
				}

				int i = y * width + x;
				// The same spot turned 90, 180 and 270 degrees: east, south and west quarters.
				int e = pixels[index(c + up, c + dx, width)];
				int s = pixels[index(c - dx, c + up, width)];
				int w = pixels[index(c - up, c - dx, width)];
				int rgb = (avg(e, s, w, 16) << 16) | (avg(e, s, w, 8) << 8) | avg(e, s, w, 0);
				rebuilt[i] = (pixels[i] & 0xFF000000) | rgb;
				inSector[i] = true;
				letter[i] = difference(pixels[i], rgb) > THRESHOLD;
				if (letter[i])
				{
					letterPixels++;
				}
			}
		}
		if (letterPixels > MAX_LETTER_PIXELS)
		{
			return null;
		}

		// Also replace the ring of pixels around the letter, which holds its anti-aliased edge.
		for (int y = 0; y < height; y++)
		{
			for (int x = 0; x < width; x++)
			{
				int i = y * width + x;
				if (inSector[i] && nearLetter(letter, x, y, width, height))
				{
					out[i] = rebuilt[i];
				}
			}
		}
		return out;
	}

	private static boolean nearLetter(boolean[] letter, int x, int y, int width, int height)
	{
		for (int ny = Math.max(0, y - 1); ny <= Math.min(height - 1, y + 1); ny++)
		{
			for (int nx = Math.max(0, x - 1); nx <= Math.min(width - 1, x + 1); nx++)
			{
				if (letter[ny * width + nx])
				{
					return true;
				}
			}
		}
		return false;
	}

	private static int index(double x, double y, int width)
	{
		return (int) Math.round(y) * width + (int) Math.round(x);
	}

	private static int avg(int a, int b, int c, int shift)
	{
		return (((a >> shift) & 0xFF) + ((b >> shift) & 0xFF) + ((c >> shift) & 0xFF) + 1) / 3;
	}

	private static int difference(int a, int b)
	{
		int max = 0;
		for (int shift = 0; shift <= 16; shift += 8)
		{
			max = Math.max(max, Math.abs(((a >> shift) & 0xFF) - ((b >> shift) & 0xFF)));
		}
		return max;
	}
}
