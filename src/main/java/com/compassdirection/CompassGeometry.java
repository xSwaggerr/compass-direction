package com.compassdirection;

/**
 * Where the letters go. The game draws the compass sprite rotated around its needle centre
 * (sprite pixel 25,25) and puts that pixel at widget x + width/2, y + height/2 (whole pixels)
 * of the compass drawing widget. That point, not the centre of the larger click area, is the
 * visual centre of the compass.
 */
final class CompassGeometry
{
	private CompassGeometry()
	{
	}

	/** Centre of the needle's centre pixel, in screen coordinates. */
	static double needleCentreX(int x, int width)
	{
		return x + width / 2 + 0.5;
	}

	static double needleCentreY(int y, int height)
	{
		return y + height / 2 + 0.5;
	}

	/** Letter distance from the centre; {@code distancePercent} is a share of the compass radius. */
	static double radius(int width, int height, int distancePercent)
	{
		return Math.min(width, height) / 2.0 * distancePercent / 100.0;
	}

	static double letterX(double centreX, double radius, double angle, int offsetX)
	{
		return centreX + radius * Math.sin(angle) + offsetX;
	}

	static double letterY(double centreY, double radius, double angle, int offsetY)
	{
		return centreY - radius * Math.cos(angle) + offsetY;
	}
}
