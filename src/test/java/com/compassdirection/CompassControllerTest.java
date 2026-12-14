package com.compassdirection;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import net.runelite.api.Client;
import net.runelite.api.IndexDataBase;
import net.runelite.api.SpritePixels;
import net.runelite.api.gameval.SpriteID;
import org.junit.Before;
import org.junit.Test;

/** Compass image handling, with a synthetic compass in place of the game's sprite. */
public class CompassControllerTest
{
	private Client client;
	private CompassCompatibility compatibility;
	private CompassDirectionConfig config;
	private SpritePixels standard;
	private SpritePixels withoutN;
	private CompassController controller;

	@Before
	public void setUp()
	{
		client = mock(Client.class);
		compatibility = mock(CompassCompatibility.class);
		when(compatibility.detect()).thenReturn(CompassMode.REPLACE_N);

		IndexDataBase index = mock(IndexDataBase.class);
		when(client.getIndexSprites()).thenReturn(index);
		standard = sprite(NorthEraserTest.compass());
		when(client.getSprites(index, SpriteID.COMPASS, 0)).thenReturn(new SpritePixels[]{standard});
		withoutN = mock(SpritePixels.class);
		when(client.createSpritePixels(any(int[].class), anyInt(), anyInt())).thenReturn(withoutN);

		config = spy(new CompassDirectionConfig()
		{
		});
		controller = new CompassController(client, compatibility, config);
	}

	private static SpritePixels sprite(int[] pixels)
	{
		SpritePixels s = mock(SpritePixels.class);
		when(s.getPixels()).thenReturn(pixels);
		when(s.getWidth()).thenReturn(NorthEraserTest.SIZE);
		when(s.getHeight()).thenReturn(NorthEraserTest.SIZE);
		when(s.getMaxWidth()).thenReturn(NorthEraserTest.SIZE);
		when(s.getMaxHeight()).thenReturn(NorthEraserTest.SIZE);
		return s;
	}

	@Test
	public void standardCompassGetsNRemoved()
	{
		controller.start();
		assertTrue(controller.refresh());
		verify(client).setCompass(withoutN);
		verify(withoutN).setMaxWidth(NorthEraserTest.SIZE);
		assertEquals(CompassMode.REPLACE_N, controller.getMode());
	}

	@Test
	public void compassIsProcessedOnlyOnce()
	{
		controller.start();
		controller.refresh();
		controller.refresh();
		controller.refresh();
		verify(client, times(1)).getSprites(any(), anyInt(), anyInt());
		verify(client, times(1)).createSpritePixels(any(int[].class), anyInt(), anyInt());
	}

	@Test
	public void waitsForSpriteCache()
	{
		when(client.getIndexSprites()).thenReturn(null);
		controller.start();
		assertFalse("retry until the cache is loaded", controller.refresh());
		verify(client, never()).setCompass(any());
	}

	@Test
	public void customTextureIsHandedBackAndNeverOverwritten()
	{
		controller.start();
		controller.refresh();

		// Another plugin takes over the compass: the standard image goes back before it applies its own...
		when(compatibility.detect()).thenReturn(CompassMode.KEEP_TEXTURE);
		controller.refresh();
		verify(client).setCompass(standard);
		assertEquals(CompassMode.KEEP_TEXTURE, controller.getMode());

		// ...and later checks or shutting down never touch the compass again.
		controller.refresh();
		controller.stop();
		controller.restore();
		verify(client, times(1)).setCompass(standard);
		verify(client, times(1)).setCompass(withoutN);
	}

	@Test
	public void customTextureFromTheStartIsNeverTouched()
	{
		when(compatibility.detect()).thenReturn(CompassMode.KEEP_TEXTURE);
		controller.start();
		controller.refresh();
		controller.stop();
		controller.restore();
		verify(client, never()).setCompass(any());
		verify(client, never()).getSprites(any(), anyInt(), anyInt());
	}

	@Test
	public void unfamiliarCompassArtIsLeftAlone()
	{
		int[] pixels = NorthEraserTest.compass();
		for (int y = 6; y <= 18; y++)
		{
			for (int x = 14; x <= 36; x++)
			{
				pixels[y * NorthEraserTest.SIZE + x] = 0xFF00FF00;
			}
		}
		when(standard.getPixels()).thenReturn(pixels);
		controller.start();
		controller.refresh();
		verify(client, never()).setCompass(any());
		assertEquals(CompassMode.KEEP_TEXTURE, controller.getMode());
	}

	@Test
	public void shutdownRestoresStandardCompass()
	{
		controller.start();
		controller.refresh();
		controller.stop();
		controller.restore();
		verify(client).setCompass(standard);
		assertEquals(CompassMode.LETTERS_BY_OTHER, controller.getMode());
	}

	@Test
	public void workQueuedBeforeShutdownDoesNothingAfterIt()
	{
		controller.start();
		controller.stop();
		assertTrue(controller.refresh());
		verify(client, never()).setCompass(any());
		verify(client, never()).getSprites(any(), anyInt(), anyInt());
	}

	@Test
	public void refreshBeforeStartDoesNothing()
	{
		controller.refresh();
		verify(compatibility, never()).detect();
		verify(client, never()).setCompass(any());
	}

	@Test
	public void customNorthOffRestoresStandardNorth()
	{
		controller.start();
		controller.refresh();
		verify(client).setCompass(withoutN);

		doReturn(false).when(config).showCustomNorth();
		controller.refresh();
		verify(client).setCompass(standard);
		assertEquals("game's N kept, E/S/W drawn", CompassMode.KEEP_TEXTURE, controller.getMode());

		doReturn(true).when(config).showCustomNorth();
		controller.refresh();
		verify(client, times(2)).setCompass(withoutN);
		assertEquals(CompassMode.REPLACE_N, controller.getMode());
	}

	@Test
	public void customNorthOffFromTheStartNeverEditsCompass()
	{
		doReturn(false).when(config).showCustomNorth();
		controller.start();
		controller.refresh();
		controller.refresh();
		verify(client, never()).setCompass(any());
		assertEquals(CompassMode.KEEP_TEXTURE, controller.getMode());
	}

	@Test
	public void repeatedTogglingAlternatesCleanly()
	{
		controller.start();
		for (int i = 0; i < 5; i++)
		{
			doReturn(true).when(config).showCustomNorth();
			controller.refresh();
			doReturn(false).when(config).showCustomNorth();
			controller.refresh();
			controller.refresh();
		}
		verify(client, times(5)).setCompass(withoutN);
		verify(client, times(5)).setCompass(standard);
		verify(client, times(1)).createSpritePixels(any(int[].class), anyInt(), anyInt());
	}

	@Test
	public void texturePackCompassUntouchedWhateverTheToggle()
	{
		when(compatibility.detect()).thenReturn(CompassMode.KEEP_TEXTURE);
		controller.start();
		for (boolean on : new boolean[]{true, false, true})
		{
			doReturn(on).when(config).showCustomNorth();
			controller.refresh();
			assertEquals(CompassMode.KEEP_TEXTURE, controller.getMode());
		}
		controller.stop();
		controller.restore();
		verify(client, never()).setCompass(any());
	}

	@Test
	public void reenablingAppliesAgain()
	{
		controller.start();
		controller.refresh();
		controller.stop();
		controller.restore();
		controller.start();
		controller.refresh();
		verify(client, times(2)).setCompass(eq(withoutN));
	}
}
