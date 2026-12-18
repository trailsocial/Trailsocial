# TrailSocial

A RuneLite plugin for the most optimal gaming gamers

## What it has

- Bankstanding XP - a joke skill for idling near a bank. Every xp drop you get in a non-combat skill costs you
  Bankstanding XP (fighting is free, and so is anything you do in the Grand Exchange), so skilling holds you back. Wearing the full TrailSocial outfit gives you
  5x the Bankstanding XP: Top hat & monocle, Trailblazer cane, Briefcase, Twisted coat (t1), Twisted
  trousers (t1), Clue hunter cloak and Cat training medal (any other slot can hold anything)
- Clan Hall stats - balloons burst, gilded chains picked up, wealth looted, time spent sitting
- Cane XP bonus - the longer you hold the Trailblazer cane, the more Bankstanding XP you earn: up to +4x extra
  (5x in total) after 1000 hours of holding it, rising steadily from nothing. It adds to the full-outfit 5x, so the
  top rate is 9x. The sidebar shows your bonus (switch it off under **Interface**)
- Death counter (every death, wherever it happens)
- Distance walked - counts every tile you walk or run (not teleports) and shows it as miles or kilometres, taking a
  tile as one metre; switch it on or off and pick the unit under **Interface** in the settings (it can also show in
  the Bankstanding box). It also goes to the leaderboard, and `!walked` shows it in chat
- Levels above heads - everyone else who is on the leaderboard (so uses this plugin) gets their Bankstanding level drawn above their character.
  It shows at banks and the Grand Exchange by default; switch it off, or show it everywhere, under **Interface**
- Leaderboard box - an optional on-screen top list from the leaderboard for a category you pick (XP, time, wealth, snowballs and so on),
  with your own place added underneath. Off by default; switch it on under **Interface** (no link code needed)
- Snowball counter - every snowball you take from a Snow pile is counted and is worth 1 Bankstanding XP (bank
  withdrawals, trades and picking dropped ones back up do not count)
- Gnome kill counter, Trailblazer cane held-time tracker
- Time spent inside vs. outside the Grand Exchange
- Optional leaderboard sync - rank your Bankstanding XP and stats against the clan on trailsocial.net
- Live trailsocial.net event notifications - sidebar badge, in-game popup, login splash
- Much More, and More To Come


## Leaderboard sync (optional, off by default)

The plugin can send your Bankstanding XP and stats to the leaderboard at
[trailsocial.net/leaderboard](https://trailsocial.net/leaderboard). Nothing is sent until you opt in:

1. Log in at trailsocial.net, open your profile, and find **Leaderboard Sync**.
2. Add your RuneScape account (clan members only, listed by their Wise Old Man name) and generate a link code.
3. Paste the code into the plugin settings under **Leaderboard > Leaderboard link code**.

While a code is set, the plugin sends this to `https://trailsocial.net/.netlify/functions/bankstanding` about every
5 minutes and when you log out: the link code, your in-game name, your Bankstanding XP, and the stats shown in the
plugin's sidebar (bankstanding time, Clan Hall wealth/balloons/chains/sitting time, deaths, gnomes killed,
cane held time, time in and out of the Grand Exchange, distance walked, snowballs gathered). It sends no account hash, no other game data, and no
inventory, bank or chat contents. Clear the code to stop; you can also revoke it from your profile.

Moving to a new computer or reinstalling RuneLite? Paste the same link code there. The site recognises that the
new install is behind your saved row, keeps the saved row safe instead of overwriting it, and the plugin
restores your XP and stats from it (it keeps the larger of each value, so nothing local is lost). To
deliberately start over, remove the RuneScape account from your profile and add it again.

## Chat commands

Type any of these in public, friends or clan chat (or a private message):

- `!lvl bankstanding` - your Bankstanding level, XP and leaderboard rank
- `!hours` - hours spent bankstanding
- `!gnomes` - gnomes killed
- `!deaths` - times you have died
- `!wealth` - Clan Hall wealth picked up
- `!balloons` - Clan Hall balloons burst
- `!chains` - gilded chains picked up
- `!chair` - hours spent sitting
- `!cane` - hours the Trailblazer cane has been held
- `!ge` - hours in the Grand Exchange
- `!geout` - hours outside the Grand Exchange
- `!walked` - distance walked, in miles and kilometres
- `!events` - the next few TrailSocial events and their dates (the same events the sidebar shows)

Anyone running the plugin who sees the command has it replaced, on their own screen, with the sender's stats (just
like RuneLite's built-in `!lvl attack`), so people without the plugin see the plain text. Your own message uses your
live numbers; for other players the plugin reads the public leaderboard, which it downloads at most once a minute
and searches by name locally, so no player names are sent anywhere. Players who haven't synced show up as not on
the leaderboard. Turn this off with the **Chat commands** setting.

## Choosing what the in-game boxes show

Everything that shows on screen is under **Interface** in the plugin settings. Every line of the three in-game boxes
has its own switch: the Bankstanding box (level, next level, total XP, status, progress bar, plus optional time spent
and time in/outside the Grand Exchange), the Clan Hall box (balloons, gilded chains, time sitting, plus optional
wealth) and the deaths box. Each box normally only appears in its own situation (Bankstanding near a bank, the Clan
Hall box inside the Clan Hall, deaths while bossing); the **always show** switch under a stat keeps that stat on
screen everywhere. A box with every line switched off is not drawn.

## Clan level-up messages

While you are in the TrailSocial clan chat, the plugin shows a clan message in your own chat when another clan member
reaches a new Bankstanding level, for example "Noble Mobile has reached Bankstanding level 30." It works from the same
public leaderboard download as the chat commands (about once a minute, nothing sent), only about players on the
leaderboard, and only for people who are in the TrailSocial clan chat. Nothing is sent into the game's clan chat: each
player's plugin shows the message locally. Turn it off with the **Clan level-up messages** setting.

## Project layout

Standard RuneLite plugin template
[example-plugin](https://github.com/runelite/example-plugin)):

```
src/main/java/com/bankstandingxp/
  BankstandingXPPlugin.java   - core logic (detection, xp/level tracking, persistence)
  BankstandingXPConfig.java   - config options (radius, idle time, xp rate, etc.)
  BankstandingXPOverlay.java  - in-game overlay box
  BankstandingXPPanel.java    - side-toolbar panel UI
  BankstandingXP.java         - xp <-> level table (99 levels, capped at 200,000 xp)
  BankstandingStatus.java     - status enum used by both panel and overlay
  LeaderboardSync.java        - opt-in leaderboard reporting (payload, HTTP, status messages)
src/test/java/com/bankstandingxp/
  BankstandingXPPluginTest.java - dev entry point to sideload + launch the client
```

## Building / running locally

1. Open this folder in IntelliJ IDEA (File > Open, point at this directory).
   Let Gradle import the project (it pulls `net.runelite:client` from RuneLite's
   own Maven repo, declared in `build.gradle`).
2. Create a Run/Debug configuration:
   - Type: Application
   - Main class: `com.bankstandingxp.BankstandingXPPluginTest`
   - Use classpath of module: `bankstanding-xp.test`
3. Run it. This launches a full RuneLite client in developer mode with the
   Bankstanding XP plugin already sideloaded and enabled - log in and stand
   next to a bank for 30+ seconds to test.

Alternatively from the command line:

```bash
gradlew.bat build
```

(You'll need a Gradle wrapper - run `gradle wrapper` once if `gradlew.bat`
isn't present, or just open the project in IntelliJ which bundles Gradle.)
