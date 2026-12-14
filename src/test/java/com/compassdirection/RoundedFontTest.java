package com.compassdirection;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import java.awt.Font;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.Test;

/** The bundled Quicksand font behind the Rounded style. */
public class RoundedFontTest
{
	@Test
	public void bundledFacesLoad()
	{
		assertNotNull("Quicksand Regular bundled", FontStyle.Quicksand.REGULAR);
		assertNotNull("Quicksand Bold bundled", FontStyle.Quicksand.BOLD);
		assertEquals("Quicksand", FontStyle.Quicksand.REGULAR.getFamily(java.util.Locale.ROOT));
		assertEquals("Quicksand", FontStyle.Quicksand.BOLD.getFamily(java.util.Locale.ROOT));
	}

	@Test
	public void roundedUsesRealRegularAndBoldFaces()
	{
		Font regular = FontStyle.ROUNDED.create(11, false);
		Font bold = FontStyle.ROUNDED.create(11, true);
		assertEquals("Quicksand", regular.getFamily(java.util.Locale.ROOT));
		assertEquals("Quicksand", bold.getFamily(java.util.Locale.ROOT));
		assertNotEquals("bold toggle picks the bold face", regular.getFontName(java.util.Locale.ROOT), bold.getFontName(java.util.Locale.ROOT));
		assertEquals(11f, regular.getSize2D(), 0.01f);
		assertEquals(16f, FontStyle.ROUNDED.create(16, true).getSize2D(), 0.01f);
		assertTrue(FontStyle.ROUNDED.supportsBold());
		assertFalse(FontStyle.ROUNDED.isPixelFont());
	}

	@Test
	public void boldFaceIsHeavier()
	{
		java.awt.font.FontRenderContext frc = new java.awt.font.FontRenderContext(null, true, true);
		double regular = FontStyle.ROUNDED.create(40, false).createGlyphVector(frc, "W").getVisualBounds().getWidth();
		double bold = FontStyle.ROUNDED.create(40, true).createGlyphVector(frc, "W").getVisualBounds().getWidth();
		assertTrue(bold > regular);
	}

	@Test
	public void missingFileGivesNullSoRoundedFallsBack()
	{
		assertNull(FontStyle.Quicksand.load("does-not-exist.ttf"));
	}

	@Test
	public void licenceShipsWithTheFonts() throws Exception
	{
		try (InputStream in = FontStyle.class.getResourceAsStream("fonts/OFL.txt"))
		{
			assertNotNull(in);
			String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
			assertTrue(text.contains("SIL Open Font License, Version 1.1"));
			assertTrue(text.contains("Quicksand Project Authors"));
		}
	}

	@Test
	public void existingStylesAreUnchanged()
	{
		assertEquals(FontStyle.SANS_SERIF, new CompassDirectionConfig()
		{
		}.fontStyle());
		for (String name : new String[]{"SANS_SERIF", "SERIF", "MONOSPACED", "RUNESCAPE", "RUNESCAPE_BOLD", "PIXEL"})
		{
			assertNotNull(FontStyle.valueOf(name));
		}
	}
}
