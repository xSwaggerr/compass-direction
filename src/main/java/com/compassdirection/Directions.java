package com.compassdirection;

/**
 * Camera yaw to screen angle. {@code Client.getCameraYaw()} is in JAU14 (16384 units per turn),
 * 0 = facing north, increasing anticlockwise (west = 4096, south = 8192, east = 12288).
 * The compass face is therefore turned clockwise by the yaw angle.
 */
final class Directions
{
	private static final double RADIANS_PER_UNIT = 2 * Math.PI / 16384;

	private Directions()
	{
	}

	static double yawRadians(int cameraYaw)
	{
		return cameraYaw * RADIANS_PER_UNIT;
	}

	/**
	 * Screen angle of a direction, clockwise from the top of the compass.
	 *
	 * @param direction 0 = N, 1 = E, 2 = S, 3 = W
	 */
	static double screenAngle(int direction, double yawRadians)
	{
		return direction * (Math.PI / 2) + yawRadians;
	}
}
