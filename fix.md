Ρазделил пο **владению файлaми** — глaвное правилο: кaждый трогает тoлькo свoи фaйлы,⁭ остальнοе пeредаёт спиcкoм.⁬ Τогда кoнфликтoв не будет вοобще,⁣ даже если вы пушите οдновременно.⁬

## Ктο чем владеет

| Зона | Файлы | Хозяин |
|---|---|---|
| Игры, залы, фабрики | `game/**` (single, multi, common, core), `hall/**` | **Настя** |
| Соло-диалог, тексты | `dialog/GameService.java`, `Phrases.java` | **Настя** |
| Комнаты | `room/Room.java`, `room/Rooms.java` | **ты** |
| Дуэли, кнопки, ответы | `dialog/DuelService.java`, `Keyboards.java`, `Button.java`, `BotResponse.java`, `BotReply.java` | **ты** |
| Бот | `bot/**` | **ты** |
| Игрок | `player/**` | **ты** |
| Инфра | `pom.xml`, `README.md`, `.gitignore`, `logback.xml`, `Main.java` | **ты** |
| Тесты | каждый на свои файлы | оба |

Спорные решили так: `GameService` и `Phrases` — Наcтины (она их писала), `Keyboards` и `Player` — твои (ты их больше правил).⁣ Если ей нужнa новая кнопка или метод в `Player` — она **не правит**, а пишет тебе строчку в список.

---

# 🧑‍💻 НАСТЯ — 24 косяка

### 🔴 Сначала это
| # | Что | Файл |
|---|---|---|
| 1 | **Кости RTP 161%** — 7/11 платят ×3, минус только 2/12. Казино в минусе | `single/Bones.java` |
| 6 | `calculateResults()` без guard → NPE до конца партии | `multi/MultiplayerRoulette.java` |
| 7 | `calculateResults()` без guard → фантомные дельты | `multi/MultiplayerBlackjack.java` |
| 8 | `DuelGames.create` **игнорирует `random`** + добавить конструкторы с `Random` в три multi-игры | `multi/DuelGames.java`, multi-игры |

### 🟠 Потом
| # | Что | Файл |
|---|---|---|
| 10 | `instanceof Blackjack` вместо `InteractiveGame` — полиморфизм сломан | `GameService` |
| 30 | `ThreadLocalRandom` / `shuffle(deck)` без Random → тесты не могут задать исход | multi-рулетка, multi-блэкджек |
| 31 | `start()` не проверяет `playerIds.size() == 2` | multi-рулетка, multi-блэкджек |
| 32 | `getStateFor(чужойId)` отдаёт данные второго игрока | multi-рулетка, multi-блэкджек |
| 27 | Одиночная русская рулетка **RTP 75%** — в 6 раз жёстче слотов | `single/RussianRoulette.java` |
| 28 | «Ты лох застрелился...» — оскорбление игрока в UI | `single/RussianRoulette.java` |
| 29 | `bet/2` и `(int)(bet*1.5)` режут нечётные ставки; `betStep()` есть, но не используется | `single/RussianRoulette`, `single/Blackjack`, `GameService` |
| 42 | `Game.betStep()` мёртвый — либо задействовать (см. 29), либо удалить | `core/Game.java` |
| 21 | `!canBet(bet)` → ошибка **без клавиатуры**, кнопка «Отмена» пропадает | `GameService` |
| 23 | Во время блэкджека нельзя посмотреть депозит/помощь | `GameService` |
| 24 | «Игра уже окончена» без `clearActiveGame()` → можно залипнуть | `GameService` |
| 25 | `/cancel`: мёртвая ветка (проверка дублируется после return) | `GameService` |

### 🔵 Косметика одним коммитом
| # | Что |
|---|---|
| 26 | `"Камера барабана" + chamber` — нет пробела → «барабана3» |
| 37 | `public class    Blackjack` — лишние пробелы |
| 38 | `Levels.create` — Javadoc внутри тела метода |
| 39 | `Level`: `// <-- Фабрика вместо Random` — мусор |
| 45 | `turn = 3` — магическое число |
| 40/41 | опечатки и пропущенные комменты в её файлах (`ерсональный стол`, `мнгновенное`, `сущесвует`, `стреллк жив?`, `в обойма`, `цветы`; `Slots.play/result/spin`, `Bones.id/rules`, `Blackjack.processAction`, `InteractiveGame.processAction`, `Level1/2/3`, `Upgrader`, `RussianRoulette`, `id/rules/isFinished` в multi) |
| 12 | тесты: guard'ы, `size != 2`, RNG с зерном, `GameFactory` |

---

# 🫵 ТЫ — 22 косяка

### 🔴 Сначала это (деньги и гонки)
| # | Что | Файл |
|---|---|---|
| 4 | **Дюп фишек**: `act`/`leave` без лока, `sweep` под локом → `settle` дважды | `DuelService`, `Room` |
| 2 | Гонка `create`: проверка и запись индекса не атомарны → утечка комнат | `Rooms` |
| 3 | Гонка `join`: проверка индекса вне лока → вход в две дуэли | `Rooms` |
| 5 | `apply` не синхронизирован, `processGame` синхронизирован → потерянные обновления | `Player` |

### 🟠 Потом
| # | Что | Файл |
|---|---|---|
| 9 | **`printStackTrace()` в 3 местах** при живом Logback (комментарий врёт) | `BotSender` |
| 19 | `broadcast(duels.sweep())` вне try/catch | `MoggzinBot` |
| 20 | `log.warn` на штатный пустой ответ → мусор в логе | `MoggzinBot` |
| 11 | `processGame` — мёртвый код, дублирует `apply` | `Player` |
| 13 | `logback-classic` не в properties + тянет slf4j 2.0.7 при явном 2.0.16 → **Conflicts непустой** | `pom.xml` |
| 14 | нет Maven Wrapper | `mvnw`, `.mvn/` |
| 15 | README врёт: «мультиплеер — заготовки, не подключён» | `README` |
| 16 | README снова советует токен в Run Config (так он и утёк) | `README` |
| 17 | нет разделов «Тесты», «Версии», запуска из консоли; нет `room/` в структуре | `README` |
| 18 | `FileAppender` без ротации, нет WARN для `org.telegram` | `logback.xml` |
| 12 | **0 тестов** на `DuelService` (12 KB), `Keyboards`, `BotKeyboards`, `processGame` | новые тесты |

### 🟡 Дальше
| # | Что | Файл |
|---|---|---|
| 22 | `pending.remove` до валидации → ввёл мусор, игра забыта | `DuelService` |
| 33 | `open()` без сортировки → лобби прыгает | `Rooms` |
| 34 | «На ход: 120 сек» статично, остаток не показан | `DuelService` |
| 35 | персиста нет — рестарт убивает игроков и комнаты | `Player/Players/Rooms/Main` |
| 36 | антифрод: перекачка через два аккаунта, нет лимитов и журнала партий | `DuelService` |
| 43/44 | `.gitignore` исключение для wrapper без враппера; конкатенация в `log.info` | `.gitignore`, `Main` |
| 40/41 | опечатки/комменты в твоих файлах (`полсе порога`, `Room.finish` без коммента) | `Player`, `Room` |

---

# ⚠️ Единственная задача на двоих — №46

`Keyboards.actionEvent` знает коды действий игр (`pull`, `hit`, `color:`) — это костыль в диалоговом слое. Правильно так, **строго по порядку**:

1. **Настя** добавляет в `getStateFor` трёх multi-игр строку про последнее действие («щелчок, выжил», «соперник выбрал красное»).
2. **Ты** после её мержа выпиливаешь `actionEvent` из `Keyboards` и вызов из `DuelService.broadcast`.

Если сделать наоборот — сообщения останутся без событий.

---

# Что передать друг другу (готовые сообщения)

**Ты → Насте:**
> Твоя зона: `game/**`, `hall/**`, `GameService`, `Phrases`. Критично: кости RTP 161% (казино в минусе), guard'ы в `calculateResults` у рулетки и блэкджека, `DuelGames` игнорирует `random` — добавь конструкторы с `Random` в три multi-игры. Ещё `start()` без проверки двух игроков и `getStateFor` палит данные чужому. В `GameService`: `instanceof Blackjack` → `InteractiveGame`, ошибка ставки без клавиатуры, залипание на «игра окончена». Solo-рулетка RTP 75% и «ты лох» в тексте — тоже к тебе. Файлы `room`, `DuelService`, `Keyboards`, `Player`, `bot`, `pom`, `README` не трогай — если что-то нужно, скажи мне списком.

**Настя → тебе:**
> Моя зона: игры, залы, `GameService`, `Phrases`. Твоё: гонки в `Rooms.create/join`, дюп через `settle` без лока, `apply` без synchronized, `printStackTrace` в `BotSender`, `sweep` вне try, конфликт slf4j в pom, README врёт про мультиплеер и снова советует токен в Run Config. Плюс тесты на `DuelService` — их ноль. В `Player` лежит мой мёртвый `processGame` — удали, я его не использую.

---

# Порядок мержа (чтобы вообще без конфликтов)

1. **Ты**: критические гонки (`Rooms`, `Room`, `DuelService`, `Player`) + тесты на них.
2. **Настя**: игры + залы + `GameService` + тесты.
3. **Ты**: инфра (`pom`, wrapper, `logback`, README, `.gitignore`, `Main`) + `BotSender`/`MoggzinBot` + тесты `DuelService`.
4. **Настя**: события в `getStateFor` → **ты** выпиливаешь `actionEvent`.

Файлы не пересекаются ни на одном шаге, так что мерж будет fast-forward. Единственное правило: **перед пушем `git pull`**, и если случайно полез в чужой файл — откатывай и передавай списком.

Скажи, если хочешь — выдам тебе патчи по твоим четырём критическим сразу, с тестами на гонки (два потока создают комнату / входят в две разные), чтобы дюп больше не всплыл.