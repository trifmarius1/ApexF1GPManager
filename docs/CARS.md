# Constructor cars

Original cars for Apex Grand Prix Manager 2026. The shape is a modern 2026 open-wheel car. The paint is each constructor's own colours. No official team photographs, logos, or sponsor marks.

## Shape

Taken from the published 2026 technical regulations (FIA Section C, issue 13, 31 July 2025, and the later issue notes):

- Wheelbase at most 3.4 m. This model uses 3.30 m.
- Overall width about 1.9 m. Front track is wider than the rear track.
- Front wing about 1.6 m wide, three elements, with endplates.
- Rear wing narrower, about 1.0 m, and taller.
- 18-inch wheels. The rear tyre is wider than the front.
- Active aero is the game's X-mode and Z-mode. The model shows the wing elements in the corner (Z) shape.

## Colour

- Body uses the constructor's primary colour.
- Nose and wings use the secondary colour.
- Endplates and the halo use the accent.
- Sidewalls follow the compound:
  - Hard C1 light silver, med-hard C2 grey, medium C3 white, med-soft C4 amber, soft C5 red-orange, softest C6 red.
  - Intermediate green. Wet blue.

## Where it shows

Each constructor has four pictures of the same car: front, side, rear, and overhead.

- Factory → Cars. Drag left and right to move between the front, the side, the other side, and the rear. Drag up to the overhead picture, then drag sideways to spin that view through a full circle.
- The white sidewall rings take the compound colour: medium white, softest red, intermediate green, wet blue.
- The track map uses the overhead picture and turns it with the racing line.

## Check

`OpenWheelCarTest` paints every constructor, checks every compound stays closer to its own colour than to any other, and checks the nose swaps sides from 0° to 180° with tyres still visible at every 45° from both a low camera and a top camera. A contact sheet is written to `core/build/reports/constructor-cars.png`.
