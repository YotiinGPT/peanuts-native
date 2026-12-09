# BL2 GOTY Switch 1.0.2; verified against original NSO SHA256
# 5d8ea49daa2f7e07b6b55a64f00bf965cba0575a2984d4d438d7d23fe59d79a1.
# Original position-independent prologue instructions execute unchanged after the gate.
# This isolated research branch adds no CUTS and no physics modifications.
OBS = {
    'f7c233469f20ee3f2383f3cd5bcf775a': [
        (0x01658900, 37 | (0 << 8), 'd10143ff', 'Vault: AWillowPlayerPawn::TickSpecial, x0 pawn'),
        (0x016377c0, 37 | (1 << 8), 'a9bd5bf7', 'Vault: UWillowPlayerInput::InputKey, x0 input, w1 controller, x2 FName, w3 event'),
        (0x0163b2e0, 37 | (2 << 8), 'd10143ff', 'Vault: UWillowPlayerInput::FireInputActionBehaviors, x0 input, x1 array, w2/w3/w4 flags'),
    ]
}
