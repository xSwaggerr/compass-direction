package com.compassdirection;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class CompassGeometryTest
{
	private static final double EPS = 1e-9;

	@Test
	public void needleCentreMatchesHowTheGameDrawsTheCompass()
	{
		// Fixed mode: drawing widget x 29, y 0, 32x33 -> needle pixel (45, 16).
		assertEquals(45.5, CompassGeometry.needleCentreX(29, 32), EPS);
		assertEquals(16.5, CompassGeometry.needleCentreY(0, 33), EPS);
		// Resizable: x 34, y 5, 35x35 -> needle pixel (51, 22).
		assertEquals(51.5, CompassGeometry.needleCentreX(34, 35), EPS);
		assertEquals(22.5, CompassGeometry.needleCentreY(5, 35), EPS);
	}

	@Test
	public void clickAreaCentreIsOffsetFromNeedle()
	{
		// The 1.0.0 cause: the click area (resizable x 32, y 3, 36x36) is centred 1.5 px left and up.
		double clickX = 32 + 36 / 2.0;
		double clickY = 3 + 36 / 2.0;
		assertEquals(-1.5, clickX - CompassGeometry.needleCentreX(34, 35), EPS);
		assertEquals(-1.5, clickY - CompassGeometry.needleCentreY(5, 35), EPS);
	}

	@Test
	public void letterDistanceIsShareOfCompassRadius()
	{
		assertEquals(17.5 * 0.72, CompassGeometry.radius(35, 35, 72), EPS);
		assertEquals(16 * 0.72, CompassGeometry.radius(32, 33, 72), EPS);
		assertEquals(17.5, CompassGeometry.radius(35, 35, 100), EPS);
		assertEquals(7.0, CompassGeometry.radius(35, 35, 40), EPS);
	}

	@Test
	public void northFacingLayoutIsSymmetric()
	{
		double cx = 51.5;
		double cy = 22.5;
		double r = 12.6;
		double[] x = new double[4];
		double[] y = new double[4];
		for (int d = 0; d < 4; d++)
		{
			double a = Directions.screenAngle(d, 0);
			x[d] = CompassGeometry.letterX(cx, r, a, 0);
			y[d] = CompassGeometry.letterY(cy, r, a, 0);
			assertEquals("equal distance", r, Math.hypot(x[d] - cx, y[d] - cy), EPS);
		}
		assertEquals("N and S share a vertical line", x[0], x[2], EPS);
		assertEquals("E and W share a horizontal line", y[1], y[3], EPS);
		assertEquals(cy - r, y[0], EPS);
		assertEquals(cx + r, x[1], EPS);
		assertEquals(cy + r, y[2], EPS);
		assertEquals(cx - r, x[3], EPS);
	}

	@Test
	public void offsetsMoveAllLettersEqually()
	{
		for (int d = 0; d < 4; d++)
		{
			double a = Directions.screenAngle(d, Directions.yawRadians(3000));
			assertEquals(-4, CompassGeometry.letterX(50, 12, a, -4) - CompassGeometry.letterX(50, 12, a, 0), EPS);
			assertEquals(7, CompassGeometry.letterY(20, 12, a, 7) - CompassGeometry.letterY(20, 12, a, 0), EPS);
		}
	}

	@Test
	public void intermediateAngleKeepsRadius()
	{
		double a = Directions.screenAngle(1, Directions.yawRadians(1234));
		double x = CompassGeometry.letterX(10, 9, a, 0);
		double y = CompassGeometry.letterY(10, 9, a, 0);
		assertEquals(9, Math.hypot(x - 10, y - 10), EPS);
	}
}
