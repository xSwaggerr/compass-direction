<h1 align="center">
  <img src="images/banner.png" alt="Compass Direction" width="500">
</h1>

Enhances the default Old School RuneScape compass with customizable cardinal direction indicators.

The game's compass only shows an **N**. This plugin replaces it with all four directions, **N**, **E**, **S** and **W**, placed around the compass. The letters turn smoothly with the camera and always stay upright. The compass background, rim and red/blue needle are unchanged, and the red end of the needle still points north.

## Features

- All four cardinal directions around the existing compass
- Letters centered on the compass needle in every layout, 90° apart and always upright
- Smooth rotation that follows the camera exactly
- The game's own N is removed from the standard compass, so the plugin's N replaces it instead of appearing next to it
- A separate color for each direction
- Choice of font, size, bold text, and an outline with adjustable thickness and color
- Adjustable letter distance and position
- Respects texture packs and interface styles (see [Texture packs](#texture-packs-and-other-compass-plugins))
- Settings apply immediately
- Clicking, right-click options (Look North/East/South/West) and tooltips work as before; the plugin never handles mouse input
- Turning the plugin off puts back the compass it replaced

## Settings

### Direction Colors

| Setting | Default |
| --- | --- |
| North Color (N) | White |
| East Color (E) | White |
| South Color (S) | White |
| West Color (W) | White |

### Appearance

| Setting | Default | Notes |
| --- | --- | --- |
| Show Custom North (N) | On | Draws the plugin's own N. When off, the compass's original N is shown and E, S and W are still drawn |
| Font Style | Sans Serif | Sans Serif, Serif, Monospaced, Rounded, RuneScape Regular, RuneScape Bold, Pixel |
| Font Size | 11 px | 8–50 px. Larger sizes are allowed on purpose and may overlap the needle, each other or nearby interface; nothing is shrunk to fit |
| Bold Text | On | Applies to Sans Serif, Serif, Monospaced and Rounded; the RuneScape and Pixel fonts have a fixed weight |
| Text Outline | On | |
| Outline Thickness | 1 px | 1–3 px |
| Outline Color | Black | |

Rounded uses the Quicksand font, which is bundled with the plugin (Regular and Bold). Pixel uses the small RuneScape font and is drawn sharp, without smoothing; the other fonts are smoothed.

### Positioning

| Setting | Default | Notes |
| --- | --- | --- |
| Letter Distance | 72 % | Distance from the compass center as a share of the compass radius, so it scales with every layout |
| Horizontal Offset | 0 px | −10 to +10; negative moves all letters left |
| Vertical Offset | 0 px | −10 to +10; negative moves all letters up |

The offsets are for personal taste; the letters are centered correctly without them.

## Texture packs and other compass plugins

RuneLite has no way for a plugin to read the compass image that is currently shown. Compass Direction therefore checks which compass plugins are enabled and leaves a customized compass alone:

| Situation | What Compass Direction does |
| --- | --- |
| Standard compass | Removes the game's N and draws N, E, S and W |
| **Resource Packs** enabled | Leaves the pack's compass untouched and draws N, E, S and W; the custom N is drawn over the pack's own N |
| **Interface Styles** with the 2005 style | Same as above (only the 2005 style changes the compass) |
| Another plugin puts a compass image in RuneLite's sprite overrides | Same as above |
| Show Custom North (N) turned off | The compass's original N is shown (on the standard compass the game's N is put back) and E, S and W are drawn |
| **Compass Quadrants** with "Draw compass letters" on | Draws nothing, since that plugin already draws all four letters |

Turning these plugins or settings on and off while the game is running is handled. The compass image is only replaced while no other plugin customizes it, and on shutdown it is only put back if Compass Direction was the one that replaced it.

Known limitations:

- Only the plugins listed above are recognized. A different plugin that changes the compass with `setCompass` cannot be detected. Compass Direction could then replace that compass with the standard one, or draw a second N next to it.
- With a texture pack, the custom N is drawn on top of the pack's own N, which is never erased. Parts of the original N can show around the custom letter, depending on the pack, font, size and position settings. No background or mask is drawn behind the letter. If you prefer the pack's N, turn off Show Custom North (N).
- The custom N sits where the standard N is. A pack that draws its N somewhere else will show both.
- **Compass Letters** (Plugin Hub) draws E, S and W itself. Using it together with Compass Direction doubles those letters.
- If the standard compass artwork ever changes so much that the N cannot be removed safely, Compass Direction keeps the game's N and draws only E, S and W.

## Installation

Once published, install **Compass Direction** from the Plugin Hub in RuneLite: open the Plugin Hub from the configuration panel's plug icon, search for "Compass Direction", and click Install.

## Manual testing

1. Log in on the standard compass. The game's N is gone and four letters sit evenly around the needle. N and S are on one vertical line, and E and W are on one horizontal line through the needle.
2. Use Look North, East, South and West from the compass's right-click menu. The top letter is N, E, S and W respectively, and the red end of the needle always points at N.
3. Rotate the camera slowly and quickly. The letters follow the needle smoothly and stay upright.
4. Switch between Fixed, Resizable Classic and Resizable Modern, resize the window, and try Stretched Mode, GPU and 117 HD. The letters stay centered.
5. Change every setting. Each change shows immediately.
6. Enable Resource Packs, or Interface Styles with the 2005 style. The custom compass stays untouched, and the custom N is drawn over its N together with E, S and W. Disable it again: the game's N is removed and four letters are drawn.
7. Turn Show Custom North (N) off and on, both with and without a texture pack. When off, the compass's original N shows and E, S and W remain. When on, the custom N returns. There are never two plugin Ns.
8. Try font sizes up to 50 with each font style. The letters stay centered on their points and are not shrunk.
9. Turn Compass Direction off and on, and log out and back in.

## Development

Requires Java 11 or newer.

```
gradlew build   # compile and run the unit tests
gradlew run     # start a RuneLite development client with the plugin loaded
```

## License

BSD 2-Clause. See [LICENSE](LICENSE).

### Font attribution

The Rounded font style uses **Quicksand** (Regular and Bold), Copyright 2011 The Quicksand Project Authors (https://github.com/andrew-paglinawan/QuicksandFamily), with Reserved Font Name "Quicksand". The unmodified font files are bundled under the SIL Open Font License, Version 1.1. The full license is included at [src/main/resources/com/compassdirection/fonts/OFL.txt](src/main/resources/com/compassdirection/fonts/OFL.txt) and inside the plugin jar.
