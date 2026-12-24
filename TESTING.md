# In-game test checklist

Use a test world with cheats. None of these has been run yet.
Read progress from the tooltip, or check NBT with
`/testfor @p {SelectedItem:{tag:{AE_LEVEL:1}}}`.

Fill XP quickly (replaces the chest piece):

    /replaceitem entity @p slot.armor.chest minecraft:diamond_chestplate 1 0 {AE_XP:512,AE_LEVEL:0,ench:[{id:0,lvl:4}],display:{Name:"Test"},Custom:1}

For tier 5 testing use `{AE_XP:8192,AE_LEVEL:4}`.

## Launch
- [ ] Client starts, mod is listed, log has no missing model, texture or registry errors
- [ ] A dedicated server starts (`gradlew runServer`)
- [ ] Works without Scaling Health; works with it installed

## XP
- [ ] Zombie hits raise XP on every worn piece
- [ ] XP gained equals 4 x durability lost (use F3+H to see durability)
- [ ] A stronger hit gives proportionally more
- [ ] Removing one piece: it gains nothing while the others do
- [ ] Fall, drown, void, cactus and lava give nothing
- [ ] A shield block gives nothing
- [ ] XP stops exactly at the threshold
- [ ] XP survives death with keepInventory, drop and pickup, chest, relog, restart

## Attributes
- [ ] Full sets at tiers 1 to 5 show 24/10, 28/12, 32/14, 36/16, 40/18
      (use an attribute or HUD viewer mod)
- [ ] Equip and unequip 20 times, relog: values do not grow
- [ ] Unequipping removes the bonus

## Armory
- [ ] Recipe crafts, block places, GUI opens, no text overlaps at your GUI scales
- [ ] No recipe below full XP; button disabled
- [ ] Recipe unchanged after reinsert, relog, restart, breaking the Armory
- [ ] 3 diamonds, or one material short: button disabled, nothing consumed
- [ ] Success uses exactly 4 diamonds plus the listed amounts; extras stay
- [ ] Output is fully repaired and keeps enchantment, name and Custom tag
- [ ] Tier 5 piece cannot be upgraded
- [ ] Shift-click, double-click, number keys, drag and Q cannot duplicate items
- [ ] Breaking the Armory drops everything once
- [ ] Two players on one Armory: one upgrade, one payment
- [ ] Two players on two Armories work independently
