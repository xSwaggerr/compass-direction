package com.compassdirection;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import net.runelite.api.Client;
import net.runelite.api.widgets.Widget;
import org.junit.Before;
import org.junit.Test;

/**
 * Draws the overlay into an image around a fake compass and measures where each letter's pixels land.
 */
public class CompassDirectionOverlayTest
{
	// Resizable-style compass drawing widget at x 100, y 50, 35x35: needle centre (117.5, 67.5).
	private static final Rectangle DRAW = new Rectangle(100, 50, 35, 35);
	private static final double CX = 117.5;
	private static final double CY = 67.5;
	private static final Color[] COLORS = {new Color(255, 0, 0), new Color(0, 255, 0), new Color(0, 0, 255), new Color(255, 0, 255)};

	private Client client;
	private CompassDirectionConfig config;
	private CompassController controller;
	private Widget drawWidget;
	private CompassDirectionOverlay overlay;

	@Before
	public void setUp()
	{
		client = mock(Client.class);
		drawWidget = mock(Widget.class);
		when(drawWidget.getBounds()).thenReturn(DRAW);
		when(drawWidget.getContentType()).thenReturn(CompassDirectionOverlay.COMPASS_CONTENT_TYPE);
		when(client.getWidget(CompassDirectionOverlay.DRAW_WIDGETS[1])).thenReturn(drawWidget);

		config = spy(new CompassDirectionConfig()
		{
		});
		doReturn(COLORS[0]).when(config).northColor();
		doReturn(COLORS[1]).when(config).eastColor();
		doReturn(COLORS[2]).when(config).southColor();
		doReturn(COLORS[3]).when(config).westColor();
		doReturn(false).when(config).textOutline();

		controller = mock(CompassController.class);
		when(controller.getMode()).thenReturn(CompassMode.REPLACE_N);
		overlay = new CompassDirectionOverlay(client, config, controller);
		overlay.updateConfig();
	}

	private BufferedImage draw()
	{
		return draw(240, 140);
	}

	private BufferedImage draw(int width, int height)
	{
		BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		overlay.render(g);
		g.dispose();
		return image;
	}

	/** Centre of the bounding box of the pixels drawn in a colour, or null if there are none. */
	private static double[] centre(BufferedImage image, Color color)
	{
		int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = -1, maxY = -1;
		for (int y = 0; y < image.getHeight(); y++)
		{
			for (int x = 0; x < image.getWidth(); x++)
			{
				int p = image.getRGB(x, y);
				if ((p >>> 24) > 0 && (p & 0xFFFFFF) == (color.getRGB() & 0xFFFFFF))
				{
					minX = Math.min(minX, x);
					maxX = Math.max(maxX, x);
					minY = Math.min(minY, y);
					maxY = Math.max(maxY, y);
				}
			}
		}
		return maxX < 0 ? null : new double[]{(minX + maxX + 1) / 2.0, (minY + maxY + 1) / 2.0};
	}

	private void assertLettersCentred(BufferedImage image, double radius, double dx, double dy, double tolerance)
	{
		assertLettersCentred(image, CX, CY, radius, dx, dy, tolerance);
	}

	private void assertLettersCentred(BufferedImage image, double cx, double cy, double radius, double dx, double dy, double tolerance)
	{
		double[][] expected = {{cx, cy - radius}, {cx + radius, cy}, {cx, cy + radius}, {cx - radius, cy}};
		for (int d = 0; d < 4; d++)
		{
			double[] c = centre(image, COLORS[d]);
			assertNotNull("letter " + d + " drawn", c);
			assertEquals("letter " + d + " x", expected[d][0] + dx, c[0], tolerance);
			assertEquals("letter " + d + " y", expected[d][1] + dy, c[1], tolerance);
		}
	}

	@Test
	public void defaultLettersAreCentredOnNeedle()
	{
		BufferedImage image = draw();
		assertLettersCentred(image, 17.5 * 0.72, 0, 0, 0.75);

		double[] n = centre(image, COLORS[0]);
		double[] e = centre(image, COLORS[1]);
		double[] s = centre(image, COLORS[2]);
		double[] w = centre(image, COLORS[3]);
		assertEquals("N and S on one vertical line", n[0], s[0], 1.0);
		assertEquals("E and W on one horizontal line", e[1], w[1], 1.0);
		assertEquals("needle centre between N and S", CY, (n[1] + s[1]) / 2, 0.75);
		assertEquals("needle centre between E and W", CX, (e[0] + w[0]) / 2, 0.75);
	}

	@Test
	public void everyFontStyleIsCentred()
	{
		for (FontStyle style : FontStyle.values())
		{
			doReturn(style).when(config).fontStyle();
			overlay.updateConfig();
			// Pixel fonts snap to whole pixels, so allow one more pixel.
			assertLettersCentred(draw(), 17.5 * 0.72, 0, 0, style.isPixelFont() ? 1.25 : 0.75);
		}
	}

	@Test
	public void distanceAndOffsetsApplyToAllLetters()
	{
		doReturn(90).when(config).letterDistance();
		doReturn(-6).when(config).horizontalOffset();
		doReturn(4).when(config).verticalOffset();
		overlay.updateConfig();
		assertLettersCentred(draw(), 17.5 * 0.90, -6, 4, 0.75);
	}

	@Test
	public void cameraFacingEastPutsEastOnTop()
	{
		when(client.getCameraYaw()).thenReturn(12288);
		BufferedImage image = draw();
		double r = 17.5 * 0.72;
		double[] e = centre(image, COLORS[1]);
		double[] n = centre(image, COLORS[0]);
		assertEquals(CX, e[0], 0.75);
		assertEquals(CY - r, e[1], 0.75);
		assertEquals(CX - r, n[0], 0.75);
		assertEquals(CY, n[1], 0.75);
	}

	@Test
	public void colorChangesApplyAfterUpdate()
	{
		Color orange = new Color(255, 128, 0);
		doReturn(orange).when(config).northColor();
		overlay.updateConfig();
		BufferedImage image = draw();
		assertNotNull(centre(image, orange));
		assertNull(centre(image, COLORS[0]));
	}

	@Test
	public void outlineUsesItsColourAndThickness()
	{
		Color outline = new Color(10, 20, 30);
		doReturn(true).when(config).textOutline();
		doReturn(outline).when(config).outlineColor();
		overlay.updateConfig();
		assertNotNull(centre(draw(), outline));
		assertEquals(8, CompassDirectionOverlay.outlineOffsets(1)[0].length);
		assertEquals(20, CompassDirectionOverlay.outlineOffsets(2)[0].length);
		assertEquals(36, CompassDirectionOverlay.outlineOffsets(3)[0].length);
		assertEquals(0, CompassDirectionOverlay.outlineOffsets(0)[0].length);
	}

	@Test
	public void customTextureKeepsItsOwnNorthWhenCustomNorthOff()
	{
		doReturn(false).when(config).showCustomNorth();
		overlay.updateConfig();
		when(controller.getMode()).thenReturn(CompassMode.KEEP_TEXTURE);
		BufferedImage image = draw();
		assertNull(centre(image, COLORS[0]));
		assertNotNull(centre(image, COLORS[1]));
		assertNotNull(centre(image, COLORS[2]));
		assertNotNull(centre(image, COLORS[3]));
	}

	@Test
	public void customNorthDrawnOverTexturePackNorth()
	{
		// Same place and styling as on the standard compass: where the compass's own N sits.
		when(controller.getMode()).thenReturn(CompassMode.KEEP_TEXTURE);
		assertLettersCentred(draw(), 17.5 * 0.72, 0, 0, 0.75);
	}

	@Test
	public void customNorthUsesNorthColourAndOutline()
	{
		Color outline = new Color(10, 20, 30);
		Color north = new Color(255, 128, 0);
		doReturn(true).when(config).textOutline();
		doReturn(outline).when(config).outlineColor();
		doReturn(north).when(config).northColor();
		doReturn(FontStyle.ROUNDED).when(config).fontStyle();
		overlay.updateConfig();
		when(controller.getMode()).thenReturn(CompassMode.KEEP_TEXTURE);
		BufferedImage image = draw();
		double[] n = centre(image, north);
		assertNotNull(n);
		assertEquals(CX, n[0], 0.75);
		assertEquals(CY - 17.5 * 0.72, n[1], 0.75);
		assertNotNull(centre(image, outline));
	}

	@Test
	public void customNorthToggleAppliesImmediately()
	{
		doReturn(false).when(config).showCustomNorth();
		overlay.updateConfig();
		BufferedImage off = draw();
		assertNull(centre(off, COLORS[0]));
		assertNotNull(centre(off, COLORS[1]));
		assertNotNull(centre(off, COLORS[2]));
		assertNotNull(centre(off, COLORS[3]));

		doReturn(true).when(config).showCustomNorth();
		overlay.updateConfig();
		assertLettersCentred(draw(), 17.5 * 0.72, 0, 0, 0.75);
	}

	@Test
	public void largeFontSizesStayCentred()
	{
		// A big compass so even 50 px letters do not touch each other and can be measured apart.
		when(drawWidget.getBounds()).thenReturn(new Rectangle(200, 200, 400, 400));
		double radius = 200 * 0.72;
		for (int size : new int[]{8, 11, 16, 25, 50})
		{
			doReturn(size).when(config).fontSize();
			overlay.updateConfig();
			assertLettersCentred(draw(800, 800), 400.5, 400.5, radius, 0, 0, 0.75);
		}
		doReturn(50).when(config).fontSize();
		doReturn(true).when(config).textOutline();
		doReturn(3).when(config).outlineThickness();
		for (FontStyle style : FontStyle.values())
		{
			doReturn(style).when(config).fontStyle();
			overlay.updateConfig();
			assertLettersCentred(draw(800, 800), 400.5, 400.5, radius, 0, 0, style.isPixelFont() ? 1.25 : 0.75);
		}
	}

	@Test
	public void largeFontsMayExtendBeyondCompass()
	{
		doReturn(50).when(config).fontSize();
		doReturn(true).when(config).textOutline();
		doReturn(3).when(config).outlineThickness();
		for (FontStyle style : FontStyle.values())
		{
			doReturn(style).when(config).fontStyle();
			overlay.updateConfig();
			BufferedImage image = draw();
			for (int d = 0; d < 4; d++)
			{
				assertNotNull(style + " letter " + d, centre(image, COLORS[d]));
			}
			// Not shrunk to fit: the letters reach outside the 35 px compass.
			assertTrue(style + " extends beyond compass", spansOutside(image, DRAW));
		}
	}

	private static boolean spansOutside(BufferedImage image, Rectangle compass)
	{
		for (int y = 0; y < image.getHeight(); y++)
		{
			for (int x = 0; x < image.getWidth(); x++)
			{
				if ((image.getRGB(x, y) >>> 24) > 0 && !compass.contains(x, y))
				{
					return true;
				}
			}
		}
		return false;
	}

	@Test
	public void settingsRangesAndDefaults() throws Exception
	{
		net.runelite.client.config.Range range = CompassDirectionConfig.class.getMethod("fontSize").getAnnotation(net.runelite.client.config.Range.class);
		assertEquals(8, range.min());
		assertEquals(50, range.max());
		CompassDirectionConfig defaults = new CompassDirectionConfig()
		{
		};
		assertEquals(11, defaults.fontSize());
		assertTrue(defaults.showCustomNorth());
		assertEquals(FontStyle.SANS_SERIF, defaults.fontStyle());
	}

	@Test
	public void nothingDrawnWhenAnotherPluginDrawsLetters()
	{
		when(controller.getMode()).thenReturn(CompassMode.LETTERS_BY_OTHER);
		BufferedImage image = draw();
		for (Color c : COLORS)
		{
			assertNull(centre(image, c));
		}
	}

	@Test
	public void nothingDrawnWithoutVisibleCompass()
	{
		when(drawWidget.isHidden()).thenReturn(true);
		for (Color c : COLORS)
		{
			assertNull(centre(draw(), c));
		}
	}

	@Test
	public void fallsBackToClickAreaIfDrawingWidgetChanges()
	{
		when(drawWidget.getContentType()).thenReturn(0);
		Widget click = mock(Widget.class);
		when(click.getBounds()).thenReturn(new Rectangle(98, 48, 36, 36));
		when(client.getWidget(CompassDirectionOverlay.CLICK_WIDGETS[1])).thenReturn(click);
		double[] n = centre(draw(), COLORS[0]);
		assertNotNull(n);
		assertEquals(116, n[0], 0.75);
	}

	@Test
	public void fontStylesCreateExpectedFonts()
	{
		for (FontStyle style : FontStyle.values())
		{
			Font f = style.create(12, true);
			assertNotNull(style.toString(), f);
			assertEquals(style.toString(), 12f, f.getSize2D(), 0.01f);
		}
		assertTrue(FontStyle.SANS_SERIF.create(11, true).isBold());
		assertFalse(FontStyle.SANS_SERIF.create(11, false).isBold());
		assertEquals(Font.SERIF, FontStyle.SERIF.create(11, false).getName());
		assertEquals(Font.MONOSPACED, FontStyle.MONOSPACED.create(11, false).getName());
		assertFalse(FontStyle.RUNESCAPE.supportsBold());
		assertTrue(FontStyle.PIXEL.isPixelFont());
	}

	@Test
	public void missingRuneLiteFontFallsBackToSansSerif()
	{
		Font f = FontStyle.derive(null, 13);
		assertEquals(Font.SANS_SERIF, f.getName());
		assertEquals(13, f.getSize());
	}
}
