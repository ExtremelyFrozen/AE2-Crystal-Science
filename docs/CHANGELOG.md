* Added data-driven crystal growth recipes (`ae2cs:crystal_growth`) with optional intermediate stage items and an example recipe in `docs`.
* Added Crystal Growth Chamber compatibility for AE2 Growth Accelerators tiers and Growth Accelerator Tiers (Cranked/Boosted); directional accelerators are ignored, and conflicting or multiple boosted accelerators only count once.
* Added Jade suppression text for the Charged Resonating Generator when it is suppressed by another passive generator in the same network.
* Declared AE2WTLib as a required dependency to prevent startup crashes in modpacks without it.
* Improved ender channel allocation to use the adjacent controller's remaining channels on demand, fixed downstream channel counting, added link markers, and added compatibility for Gravity Tech quantum controllers and LoopTech shared controller channel pools.
* Restored the resonant template coding terminal color scheme and retained the `base.png` panel state.