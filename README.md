# Claude Code: Rate Limited

A Fabric mod for Minecraft Java 1.21.1 that adds a token-based `Claude Code` enchantment, recovery mechanics, a custom Claude Terminal block, and a dedicated advancement tree.

## Requirements

- Minecraft Java 1.21.1
- Fabric Loader 0.16+
- Fabric API
- Java 21

## Build

On Windows, make sure Gradle uses Java 21:

```powershell
$env:JAVA_HOME='C:\Program Files\Java\latest\jdk-21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat build
```

The `JAVA_HOME` and `Path` lines are only needed when your system might use a different Java version by default. Minecraft 1.21.1 mods must be built and run with Java 21.

The built jar will be created at:

```text
build/libs/claude-code-rate-limited-1.0.0.jar
```

## Features

- Adds the `Claude Code` enchantment with 3 levels:
  - `Claude Code I`
  - `Claude Code II (Pro)`
  - `Claude Code III (Max)`
- Supports swords, axes, pickaxes, shovels, hoes, armor, bows, crossbows, and shields.
- Stores Claude tokens separately on each enchanted item.
- Token limits:
  - Level I: 60 tokens
  - Level II / Pro: 150 tokens
  - Level III / Max: 350 tokens
- Attacks consume tokens:
  - Normal hit: 1 token
  - Critical hit: 2 tokens
  - Misses: 0 tokens
- Armor consumes tokens from damage:
  - Weak damage: 1 token
  - Medium damage: 2 tokens
  - Explosion damage: 5 tokens
- While an item has active tokens, it is protected from durability loss.
- When tokens reach 0, the item becomes `Rate Limited`.
- Rate-limited items block attacks, tool usage, bows, crossbows, shields, and item use.
- Items become active again after recovering at least 10% of their maximum tokens.
- Low-token warning appears when the item reaches the 10% limit threshold.

## Recovery

Items recover gradually over time and store their recovery state on the item itself.

- Level I fully recovers in 20 minutes.
- Level II / Pro fully recovers in 15 minutes.
- Level III / Max fully recovers in 10 minutes.
- After reaching 0 tokens, recovery starts after a 30-second delay.
- Recovery works while the item is in a player inventory or container.

## Claude Terminal

The `Claude Terminal` is a custom block used to fully restore Claude Code tokens.

- Accepts only items enchanted with Claude Code.
- Uses XP levels to start recovery:
  - Level I: 3 XP levels
  - Level II / Pro: 7 XP levels
  - Level III / Max: 15 XP levels
- Plays recovery effects and completion feedback.
- Saves recovery progress across world reloads, server restarts, and chunk unloads.

## Commands

```text
/claude_refill
/claude_refill all
```

`/claude_refill` restores the item in your hand.

`/claude_refill all` restores every Claude Code item in your inventory.

## Loot And Enchanting

- Claude Code books are obtained from selected loot tables.
- Claude Code is blocked from normal enchanting table generation, librarian trades, and fishing.
- Claude Code books can be applied through an anvil.
- Claude Code III cannot be created by combining two Claude Code II books.

## Advancements

The mod includes a dedicated `Claude Code` advancement tree:

- Claude Code
- First Prompt
- Professional User
- Maximum Plan
- Rate Limited
- Recovery Complete
- Extended Thinking
- Token Economy
- Master of Claude

## Localization

Includes English and Russian translations.

## Notes

- The vanilla Totem of Undying texture is not overridden.
- The mod icon uses the Claude Code logo from the mod assets.
