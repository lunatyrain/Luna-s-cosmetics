# Witch Hats (client-side, Fabric, Minecraft 26.2)

Hats: Midnight Hollow, Mosswood, Ravenwick, Vampire Luna, Nightcat.
Only you see them. Your helmet stays equipped; only its model is hidden.

## Build (GitHub Actions, nothing to install)
1. Create a new GitHub repository.
2. Upload the *contents* of this folder (including the hidden `.github` folder).
   If the web uploader skips `.github`, use Add file > Create new file, name it
   `.github/workflows/build.yml` and paste the file's contents.
3. Open the Actions tab, wait for the green tick, download `witchhats-jar`.
4. Put the jar (not the zip) in your `mods` folder with Fabric API for 26.2.

## In game
- `H` opens the wardrobe. Change it (and the unbound on/off key) at the bottom of the wardrobe
  or in Controls > Witch Hats. While rebinding: Esc cancels, Delete unbinds.
- Pick a hat, switch decorations on/off, drag sliders for size, up/down, left/right,
  back/front, tilt, side tilt and turn, and set felt and band
  colour, animation, glow and helmet hiding. Saved per hat in `config/witchhats.json`.
- The hat is visible in third person (F5) and the inventory.

## Editing the designs
`python3 tools/make_assets.py` regenerates `hats.json` and the texture atlas (needs Pillow).
