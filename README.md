# Wasted Bank Space

![image](https://img.shields.io/endpoint?url=https://api.runelite.net/pluginhub/shields/rank/plugin/wasted-bank-space)
![image](https://img.shields.io/endpoint?url=https://api.runelite.net/pluginhub/shields/installs/plugin/wasted-bank-space)

Shows which items in your bank can be stored somewhere else in Gielinor, so you can free up bank space.

# How it works

Open your bank with the plugin on, and every item that could be stored elsewhere gets a yellow caution sign (or
another marker of your choice). The plugin reads your bank each time you open it.

- **Hover box:** hover a marked item to see every place it can go, and where it's already stored in your house or a
  STASH unit.
- **Show only the wasted items:** click the button in the bank, right of the settings button, or the "Show Wasted
  Items in Bank" button in the side panel. Click the bank button again to go back to your whole bank. You can also
  search the bank for `tag:wasted`, or make a tag tab named `wasted` with the Bank Tags plugin's **+** button to keep
  it in the tag tab bar. These need RuneLite's Bank Tags plugin turned on.
- **Side panel:** select the caution sign in RuneLite's sidebar for a list of your wasted items, how many there are,
  and tips for saving bank space. The Discord and GitHub buttons beside its title lead to help and the code.
- **Items you want to keep in the bank:** shift-click an item in the bank and choose "Unflag Item", or add it to the
  Filters list in the side panel. "Flag Item" puts it back.
- **Already in your house:** open each storage in your POH costume room once, and the hover box says "Already stored
  @" for items you already have there, so you know the copy in your bank is a spare.
- **STASH units** (off by default): marks the items your built STASH units take. Open the STASH chart in your POH,
  or Watson's noticeboard, once so the plugin knows which units are already filled.
- **Inventory and worn items** (off by default): the same markers outside the bank.
- After an update, one line in chat says what's new.

# Where items can go

On by default:

- POH costume room: Treasure Chest (clue rewards), Fancy Dress Box, Magic Wardrobe, Toy Box and Cape Rack
- POH Bookcase
- Seed Box and Seed Vault
- Tackle Box
- Huntsman's Kit
- Forestry Kit
- Steel Key Ring
- Tool Leprechaun
- Master Scroll Book
- Fossil Storage
- Puro Puro (Elnock Inquisitor)
- Flamtaer Bag
- Nightmare Zone potion storage
- Spice Rack
- Mysterious Stranger (Hallowed Sepulchre)

Off by default, because most players keep these in the bank on purpose:

- POH Armour Case
- Pet House (skilling and boss pets)
- Graceful in the Magic Wardrobe
- STASH units

Each one has its own setting under General Config, or STASH Units.

# Settings

Most features have a setting to turn them off. The Discord and GitHub buttons in the side panel are always there.

| Section | Setting | Default |
|---|---|---|
| General Config | One setting per storage location (above) | See above |
| Non Flagged Items | Enable Filtering: use your Filters list | On |
| Non Flagged Items | Never Filter BIS: never flag best-in-slot items, such as skill and max capes | On |
| Bank Interface Config | Overlay Image: the marker on wasted items | Default (caution sign) |
| Bank Interface Config | Wasted Bank Tag: the `wasted` tag behind the buttons and `tag:wasted` | On |
| Bank Interface Config | Mark Placeholders: also mark bank placeholders | On |
| Bank Interface Config | Show Placeholders in Wasted Tag | On |
| Bank Interface Config | Show Wasted Items Button: the button in the side panel | On |
| Bank Interface Config | Icons in Hover Box: off gives a plain text tooltip | On |
| Bank Interface Config | Wasted Items Button in Bank | On |
| Inventory & Equipment | Mark Inventory Items, Mark Equipped Items | Off |
| Already In House | House Icon in Bank, House Icon in Inventory: a house icon on items already stored | Off |
| Already In House | House Icon: which icon | Teleport to House |
| Already In House | Replace Marker With House Icon | Off |
| STASH Units | Mark STASH Unit Items | Off |
| STASH Units | STASH Units: only built units, or all of them | Only built units |
| STASH Units | STASH Icon in Bank, STASH Icon in Inventory, STASH Icon, Show STASH Icon When | Off, Clue scroll, In at least one unit |
| Chat Messages | Say when updated | On |

# Bugs and ideas

Open an issue under the Issues tab, or ask in the [Discord](https://discord.gg/c85DK83jWx).

# Developers

Contributions are welcome, as long as they're about finding wasted bank space. Build and run the tests with
`./gradlew build` (Java 11 or newer), and start a development client by running `WastedBankSpacePluginTest`.

# Credits

Created by Evilrail ([mcgeer](https://github.com/mcgeer)) and maintained by BrettG
([Brettgod1355](https://github.com/Brettgod1355)).

Thanks to the earlier authors:

- **swirle13:** a faster plugin, the wasted items count in the side panel, and many missing items
- **JonStudders:** the Forestry Kit, the pet house, and several outfits
- **Bebop79:** the Toy Box

And to everyone else whose work is in the plugin: A-Bomb, async1312, BramManuel, CodeMastr3, coolnormal23, coopermor,
DapperMickie, euclio, Hyftar, JaredEzz, Jen-Cooper, jmattdavenport, JoeyKanaly, Matthematicals, ndragon798, rmobis,
WouterStulp and Xylot.
