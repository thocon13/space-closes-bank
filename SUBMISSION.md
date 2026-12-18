# Submitting to the RuneLite Plugin Hub

Source: https://github.com/runelite/plugin-hub (README, "Creating new plugins"
and "Submitting a plugin").

## Before you submit

- [ ] Every in-game acceptance test in `README.md` passes.
- [x] `runelite-plugin.properties`: author set to `Conaaa`.
- [x] `LICENSE`: copyright set to `Conaaa`.
- [ ] Optional: add an `icon.png` at the repository root, no larger than 48x72 px, and actually a PNG.
- [ ] `.\gradlew.bat build` passes.
- [ ] No build output committed (`build/`, `.gradle/`, `out/`, `.class` files). The template's `.gitignore` covers these.

## 1. Put the plugin in its own public GitHub repository

1. Create a new **public** repository on GitHub, for example `space-closes-bank`.
2. From this folder:

   ```powershell
   git init
   git add .
   git commit -m "Space Closes Bank"
   git branch -M master
   git remote add origin https://github.com/<you>/space-closes-bank.git
   git push -u origin master
   ```

3. On GitHub, open the commit you just pushed and copy its full 40-character hash.

## 2. Add the marker file to plugin-hub

1. Fork https://github.com/runelite/plugin-hub.
2. Create a new branch in your fork, for example `space-closes-bank`.
3. Add the file `plugins/space-closes-bank` containing:

   ```
   repository=https://github.com/<you>/space-closes-bank.git
   commit=<full 40-character commit hash>
   ```

4. Commit and push that branch to your fork.

## 3. Open the pull request

1. On https://github.com/runelite/plugin-hub click **New pull request**, then
   **compare across forks**, and choose your fork and branch.
2. Description, for example:

   > Space Closes Bank: while the bank (or deposit box, optionally GE/shops) is
   > open and the player is not typing, the configured key (Space by default) is
   > sent as Esc, one event for one event. Everywhere else it stays Space, so it
   > still confirms the make-all menu. It fixes Key Remapping's ESC remap closing
   > chatbox menus since the 31 Jan 2024 update. No synthetic input, timers, menu
   > changes or inventory checks.

3. Watch the PR checks. `build` needs a tick. If "RuneLite Plugin Hub Checks"
   says "Changes are needed", fix them, push a new commit to your plugin repo,
   and update `commit=` in the **same** PR. Don't open a new one.

## Review risk to know about

Reviewers check against Jagex's third-party client guidelines and RuneLite's
"Rejected or Rolled Back Features" list. Nothing on that list covers this plugin,
and it uses none of the forbidden classes (no `Robot`, `KeyboardFocusManager` or
reflection). It does change what a key does based on which interface is open, much
like core Key Remapping does with dialogs. Reviewers make the final call, and they
may ask for changes or turn it down.

## Updating later

Push the change to your plugin repository, then update `commit=` in
`plugins/space-closes-bank` in your plugin-hub fork and open a PR the same way.
