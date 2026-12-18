# Space Closes Bank

A RuneLite plugin for Old School RuneScape that lets one key (Space by default)
close the bank **and** keep working as Space everywhere else, including
confirming the make-all menu.

Built for fast skilling loops such as fletching magic longbows (u):

1. Deposit bows, withdraw logs.
2. Press and hold Space. The bank closes.
3. Click the knife, click a log. Space is still held, so the make-all menu is
   confirmed straight away.

## What it does

Every time you physically press the trigger key, the plugin asks two questions:

| A closeable interface is open? | You are typing? | The game receives |
|---|---|---|
| yes | no | **Esc** |
| yes | yes | the trigger key (Space) |
| no | either | the trigger key (Space) |

"Typing" means any of these:

- a chat message is in progress (the chat input has text in it)
- any chatbox prompt is open: bank search, "Enter amount", "Enter name" and so on
- a focused input field

Each press is decided on its own, including the repeat presses Windows sends
while a key is held down. So holding Space with the bank open sends Esc, and
the repeats after the bank has closed go through as plain Space.

The key typed event (the space character) is dropped whenever the press was sent
as Esc, so no stray space ends up in your chat box. Key releases match whatever
the most recent press of that key was sent as.

### What it does not do

- It never creates input. One physical key event in, one key event out.
- No timers, delays, queued actions, menu entry changes or mouse handling.
- It reads only "which interface is open" and "is a text input in use".
  Nothing about your inventory, skills or progress.
- Physical Esc is never touched.

## Required in-game setting

The game only closes interfaces on Esc if **"Esc closes the current interface"**
is turned on in the game's keybinding settings. The plugin checks this once after
each login (varbit 4681, `keybinding_esc_to_close` in the game's own scripts) and
prints a chat message if it is off.

## Config

| Option | Default | Meaning |
|---|---|---|
| Trigger key | Space | The key that becomes Esc while one of the interfaces below is open |
| Bank | on | Bank window |
| Deposit box | on | Bank deposit box |
| Grand Exchange | off | Grand Exchange offers window |
| Shops | off | Shop windows |

## Using it with Key Remapping

Do **not** use Key Remapping's "ESC" remap (under F-key remapping) set to Space.
That sends Space as Esc everywhere, which closes the make-all menu instead of
confirming it. That is the problem this plugin exists to fix. Turn off Key
Remapping's F-key remapping, or at least clear its ESC key.

If you run Key Remapping's "Press Enter to Chat" at the same time:

- Both plugins listen to the same key events, and RuneLite runs listeners in the
  order the plugins were started, so which one sees the key first can vary.
- When you have pressed Enter to start chatting but haven't typed anything yet,
  this plugin can't see Key Remapping's private "typing" flag, so with the bank
  open the first Space can become Esc and end Key Remapping's typing mode. Type
  any other character first, or close the bank before chatting.

## Running it locally

### What you need

- A JDK, version 11 or newer, to run Gradle. The plugin compiles to Java 11
  (`options.release = 11`) whichever JDK runs the build. Check with
  `java -version`. JDK 21 is known to work. If you have none, install Eclipse
  Temurin 11 or 21 from https://adoptium.net/temurin/releases/.
- IntelliJ is optional. The Gradle wrapper in this folder is enough.

### Build and test

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
.\gradlew.bat build
```

This compiles the plugin and runs the unit tests in `src/test`.

### Launch a development client with the plugin loaded

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
.\gradlew.bat run
```

This starts RuneLite in developer mode with Space Closes Bank already loaded.
Turn it on in the plugin list (wrench icon) if it isn't on.

### Logging in with a Jagex account

From the RuneLite wiki page "Using Jagex Accounts"
(https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts):

First time:

1. Launch the development client (`.\gradlew.bat run`).
2. Click the Jagex account button on the RuneLite sidebar.
3. Click **Add Jagex Account**.
4. Log in to your Jagex account in the window that pops up. Your account and its
   characters then show in the sidebar panel.
5. Select the character you want.
6. Click **Play Now** on the login screen.

After that: launch, select the character, click **Play Now**.

If you have an old `.runelite\credentials.properties` file from the previous
`--insecure-write-credentials` method, the wiki recommends deleting it, because
anyone holding that file can log in as you.

## In-game test checklist

- Bank open, press Space: the bank closes.
- Bank open, typing in bank search or an "Enter amount" prompt: Space types a
  space (or is ignored) and the bank stays open.
- Hold Space with the bank open, then use the knife on logs: the bank closes and
  the make-all menu is confirmed without letting go of Space.
- Make-all menu open with no bank: Space confirms, and the menu never closes.
- Typing a chat message: spaces work normally.
- Physical Esc behaves exactly as before.
- Plugin off: everything behaves like stock RuneLite.

## Licence

BSD 2-Clause, see `LICENSE`.
