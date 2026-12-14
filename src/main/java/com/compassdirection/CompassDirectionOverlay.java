package com.compassdirection;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.geom.Rectangle2D;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

class CompassDirectionOverlay extends Overlay
{
	// Content type of the widget the game draws the rotating compass in.
	static final int COMPASS_CONTENT_TYPE = 1339;

	// Per layout: the widget the compass is drawn in, and its click area as a fallback.
	// Fixed, Resizable Classic, Resizable Modern, and the newer OSM layout.
	static final int[] DRAW_WIDGETS = {
		InterfaceID.Toplevel.MAPCONTAINER_GRAPHIC3,
		InterfaceID.ToplevelOsrsStretch.MAP_MINIMAP_GRAPHIC6,
		InterfaceID.ToplevelPreEoc.MAP_MINIMAP_GRAPHIC6,
		InterfaceID.ToplevelOsm.MAP_MINIMAP_GRAPHIC1,
	};
	static final int[] CLICK_WIDGETS = {
		InterfaceID.Toplevel.COMPASSCLICK,
		InterfaceID.ToplevelOsrsStretch.COMPASSCLICK,
		InterfaceID.ToplevelPreEoc.COMPASSCLICK,
		InterfaceID.ToplevelOsm.COMPASSCLICK,
	};

	private static final String[] LETTERS = {"N", "E", "S", "W"};

	private final Client client;
	private final CompassDirectionConfig config;
	private final CompassController controller;

	// Settings are copied here on change so drawing never reads the config manager.
	private final Color[] colors = new Color[4];
	private volatile Font font;
	private boolean pixelFont;
	private volatile boolean customNorth;
	private Color outlineColor;
	// {x offsets, y offsets}, swapped as one reference so drawing never sees a half-updated pair.
	private volatile int[][] outline = {new int[0], new int[0]};
	private int distance;
	private int offsetX;
	private int offsetY;
	// Offsets that put the centre of each letter's visible shape on its point.
	private final float[] glyphX = new float[4];
	private final float[] glyphY = new float[4];

	// Compass centre and size found by the last findCompass() call.
	private double centreX;
	private double centreY;
	private int compassWidth;
	private int compassHeight;

	@Inject
	CompassDirectionOverlay(Client client, CompassDirectionConfig config, CompassController controller)
	{
		this.client = client;
		this.config = config;
		this.controller = controller;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
	}

	void updateConfig()
	{
		colors[0] = config.northColor();
		colors[1] = config.eastColor();
		colors[2] = config.southColor();
		colors[3] = config.westColor();

		FontStyle style = config.fontStyle() == null ? FontStyle.SANS_SERIF : config.fontStyle();
		Font newFont = style.create(config.fontSize(), config.boldText());
		boolean pixel = style.isPixelFont();
		FontRenderContext frc = new FontRenderContext(null, !pixel, !pixel);
		for (int i = 0; i < 4; i++)
		{
			Rectangle2D b = newFont.createGlyphVector(frc, LETTERS[i]).getVisualBounds();
			glyphX[i] = (float) -b.getCenterX();
			glyphY[i] = (float) -b.getCenterY();
		}

		int thickness = config.textOutline() ? config.outlineThickness() : 0;
		outline = outlineOffsets(thickness);
		outlineColor = config.outlineColor();
		distance = config.letterDistance();
		offsetX = config.horizontalOffset();
		offsetY = config.verticalOffset();
		pixelFont = pixel;
		customNorth = config.showCustomNorth();
		font = newFont;
	}

	/** Every offset within a rounded square of the given thickness, so the outline has no gaps. */
	static int[][] outlineOffsets(int thickness)
	{
		int count = 0;
		int[] xs = new int[(2 * thickness + 1) * (2 * thickness + 1)];
		int[] ys = new int[xs.length];
		for (int dy = -thickness; dy <= thickness; dy++)
		{
			for (int dx = -thickness; dx <= thickness; dx++)
			{
				if ((dx != 0 || dy != 0) && dx * dx + dy * dy <= thickness * thickness + thickness)
				{
					xs[count] = dx;
					ys[count] = dy;
					count++;
				}
			}
		}
		return new int[][]{java.util.Arrays.copyOf(xs, count), java.util.Arrays.copyOf(ys, count)};
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		CompassMode mode = controller.getMode();
		if (mode == CompassMode.LETTERS_BY_OTHER || font == null || !findCompass())
		{
			return null;
		}

		g.setFont(font);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
			pixelFont ? RenderingHints.VALUE_TEXT_ANTIALIAS_OFF : RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,
			pixelFont ? RenderingHints.VALUE_FRACTIONALMETRICS_OFF : RenderingHints.VALUE_FRACTIONALMETRICS_ON);

		int[] outlineX = outline[0];
		int[] outlineY = outline[1];
		double radius = CompassGeometry.radius(compassWidth, compassHeight, distance);
		double yaw = Directions.yawRadians(client.getCameraYaw());

		for (int i = 0; i < 4; i++)
		{
			if (!mode.draws(i, customNorth))
			{
				continue;
			}
			double angle = Directions.screenAngle(i, yaw);
			float x = (float) CompassGeometry.letterX(centreX, radius, angle, offsetX) + glyphX[i];
			float y = (float) CompassGeometry.letterY(centreY, radius, angle, offsetY) + glyphY[i];
			if (pixelFont)
			{
				x = Math.round(x);
				y = Math.round(y);
			}

			g.setColor(outlineColor);
			for (int o = 0; o < outlineX.length; o++)
			{
				g.drawString(LETTERS[i], x + outlineX[o], y + outlineY[o]);
			}
			g.setColor(colors[i]);
			g.drawString(LETTERS[i], x, y);
		}
		return null;
	}

	/** Finds the visible compass and stores its centre and size. */
	private boolean findCompass()
	{
		for (int i = 0; i < DRAW_WIDGETS.length; i++)
		{
			Widget draw = client.getWidget(DRAW_WIDGETS[i]);
			if (draw != null && !draw.isHidden() && draw.getContentType() == COMPASS_CONTENT_TYPE)
			{
				Rectangle b = draw.getBounds();
				centreX = CompassGeometry.needleCentreX(b.x, b.width);
				centreY = CompassGeometry.needleCentreY(b.y, b.height);
				compassWidth = b.width;
				compassHeight = b.height;
				return true;
			}

			// Fallback if a game update renumbers the drawing widget: the click area is close to it.
			Widget click = client.getWidget(CLICK_WIDGETS[i]);
			if (click != null && !click.isHidden())
			{
				Rectangle b = click.getBounds();
				centreX = b.getCenterX();
				centreY = b.getCenterY();
				compassWidth = b.width;
				compassHeight = b.height;
				return true;
			}
		}
		return false;
	}
}
