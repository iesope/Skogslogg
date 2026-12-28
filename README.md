<p align="center">
  <img src="docs/logo.png" alt="Skogslogg: your field dex of the Norwegian outdoors" width="360">
</p>

<p align="center"><b>500 Norwegian animals, plants and fungi to find, one walk at a time.</b><br>In English and Norwegian. Works offline on Android and iPhone.</p>

<p align="center">
  <a href="https://iesope.github.io/Skogslogg/"><img src="docs/btn-demo.png" alt="TRY DEMO" width="166"></a>
</p>

<p align="center">
  <a href="https://github.com/iesope/Skogslogg/raw/main/Skogslogg.apk"><img src="docs/btn-android.png" alt="Download for Android" width="229"></a>&nbsp;
  <a href="#install-on-iphone-or-ipad"><img src="docs/btn-iphone.png" alt="Add to iPhone" width="165"></a>
</p>

<p align="center"><sub>The demo runs in your browser. Anything you mark there stays in that browser.</sub></p>

---

## Screenshots

Shown in dark mode, which follows your phone's setting. The finds shown are examples.

| Your progress | Browse and tick off | See statistics about a species |
|:---:|:---:|:---:|
| <img src="docs/home-dark.jpg" width="250" alt="Home screen with rank, points and badges"> | <img src="docs/cards-dark.jpg" width="250" alt="Cards with filters"> | <img src="docs/detail-dark.jpg" width="250" alt="Moose entry with photo and stats"> |
| **How to spot it** | **Earn badges as you progress** | **Norsk** |
| <img src="docs/spot-dark.jpg" width="250" alt="Tracks, droppings and signs"> | <img src="docs/badges-dark.jpg" width="250" alt="Badge collection"> | <img src="docs/norsk-dark.jpg" width="250" alt="Red fox entry in Norwegian"> |

## What you can do

### 📖 Explore 500 species
Every entry has a number, a photo, its Norwegian and English names, a description and its scientific classification.

| Group | Entries | Group | Entries |
|---|---:|---|---:|
| Mammals | 51 | Molluscs | 6 |
| Birds | 163 | Crawlers | 8 |
| Fish | 38 | Trees | 19 |
| Reptiles | 5 | Shrubs | 24 |
| Amphibians | 5 | Flowers | 61 |
| Insects | 65 | Greenery | 11 |
| Arachnids | 8 | Fungi | 36 |

### 🔍 Find the one in front of you
Search by name, number or family. Filter by group, type, rarity, time of year, or whether you have found it.

### 🐾 Know what to look for
Entries have notes on where to look and what clues to notice, many with their own drawing.

<table>
<tr>
<td align="center"><img src="docs/icon-t1.png" width="90" alt=""><br>Moose</td>
<td align="center"><img src="docs/icon-t2.png" width="90" alt=""><br>Red fox</td>
<td align="center"><img src="docs/icon-t3.png" width="90" alt=""><br>Golden eagle</td>
<td align="center"><img src="docs/icon-t4.png" width="90" alt=""><br>Pine marten</td>
<td align="center"><img src="docs/icon-t5.png" width="90" alt=""><br>Chanterelle</td>
<td align="center"><img src="docs/icon-t6.png" width="90" alt=""><br>Rowan</td>
</tr>
</table>

### ✓ Log your sightings
Tap **Mark found** when you see something. Add your own photo to remember the moment. Spotted something that isn't listed? Use **Add something that's missing**.

### ⭐ Collect points by rarity

| ● Common | ◆ Uncommon | ★ Rare | ✦ Epic | ♛ Legendary |
|:---:|:---:|:---:|:---:|:---:|
| 10 | 20 | 40 | 80 | 150 |

Points and rarity are a rough guide for the game.

### 🥾 Rise through the ranks
Sprout → Path finder → Tracker → Forest scout → Ranger → Trail master → Naturalist → Mountain guide → Forest sage → Forest guardian → Elder of the woods → Legend of the woods

### 🏅 Earn 65 badges
There are milestones such as *First find*, *Forest mix* and *Four seasons*, plus badges for groups and rarities.

### 🇬🇧 🇳🇴 Switch language
Change between English and Norsk at any time. Cards show both names, and rarity names stay in English.

## Install on Android
1. Download [Skogslogg.apk](https://github.com/iesope/Skogslogg/raw/main/Skogslogg.apk) on your phone.
2. Open it, and allow installing from this source when Android asks.
3. Needs Android 10 or later. No internet, GPS or account needed.

Your sightings stay on your phone. Use **Back up** and **Restore** at the bottom of the app to keep a copy or move to a new phone.

## Install on iPhone or iPad
1. Open **https://iesope.github.io/Skogslogg/** in Safari.
2. Tap **Share**, then **Add to Home Screen**.
3. Open Skogslogg from your home screen **while online**, and keep it open until the bottom of the page says **Ready to use without internet**.

Do your logging in the home screen app: it keeps its own sightings, separate from Safari. Use **Back up** now and then. Deleting the app from the home screen deletes its sightings.

## Please note
- **Never use this app to decide whether a mushroom, berry or plant is safe to eat.**
- Look, don't touch. Keep your distance from animals and nests, and leave rare plants where they grow.

## Credits
Photos are by many authors under their own licences. See [CREDITS.md](CREDITS.md).

## Licence
The code and text are licensed under the [GNU GPL 3.0](LICENSE). Photos keep their own licences, listed in [CREDITS.md](CREDITS.md). The fonts use the SIL Open Font License, in `fonts/`.

## For developers
After changing `index.html`, photos, fonts or the `web-*.js` files, run `python3 pwa.py` to rebuild the home screen version.

`bash android/build.sh` builds an unsigned app; set `KEYSTORE` and `KEYPASS` to sign it. Needs Python 3, a JDK and the Android SDK tools packaged by Debian. The version is set in `android/AndroidManifest.xml`.
