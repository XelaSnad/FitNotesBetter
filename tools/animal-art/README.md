# Animal art

The 100 animals and their habitats are drawn here as SVG paths in Python and exported to Android vector drawables.

- Each animal is a function in a 240 x 240 box with its feet at y = 220. The lists `A` and `B1` to `B5` give its name and habitat.
- `habitats.py` holds the backdrops (360 x 260).
- `python3 export.py` rewrites `res/drawable/animal_*.xml`, `res/drawable/habitat_*.xml` and `AnimalArt.kt`. Do not edit those by hand.
