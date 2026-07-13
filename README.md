# Claude Code: Rate Limited

Fabric-мод для Minecraft Java 1.21.1.

## Сборка

```powershell
$env:JAVA_HOME='C:\Program Files\Java\latest\jdk-21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat build
```

Готовый jar после сборки:

```text
build/libs/claude-code-rate-limited-1.0.0.jar
```

## Что есть

- Зачарование `Claude Code` на 3 уровня.
- Поддержка мечей, топоров, кирок, лопат, мотыг и всей брони.
- Персональные токены в item data component:
  - I: 60
  - II (Pro): 150
  - III (Max): 350
- Удары тратят 1 токен, критические удары тратят 2 токена.
- Броня тратит 1/2/5 токенов за слабый/средний/взрывной урон.
- Пока токены активны, предмет получает скрытый `Unbreakable` component.
- При истощении токенов предмет становится `Rate Limited`, игрок получает Weakness, Darkness, сообщение `RATE LIMIT EXCEEDED` и теряет до 4 HP без смерти.
- При `Rate Limited` предмет блокирует атаки, использование, стрельбу, блок щитом и эффективное ломание блоков.
- Предмет снова активируется только после восстановления минимум 10% лимита.
- Восстановление сохраняется в item data component:
  - I: 60 токенов за 20 минут
  - II (Pro): 150 токенов за 15 минут
  - III (Max): 350 токенов за 10 минут
  - после достижения 0 восстановление ждёт 30 секунд
- Claude Code больше не добавляется в enchanting table/non-treasure pool; книги добавляются через выбранные loot tables.
- Claude Code III нельзя создать объединением двух Claude Code II книг на наковальне.
- Команды:
  - `/claude_refill`
  - `/claude_refill all`
- Английская и русская локализация.
- Totem of Undying заменён на Claude Code-текстуру из assets.
