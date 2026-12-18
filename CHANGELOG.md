# Changelog

Составлен по истории `git log`, разбивка по версиям взята из `gradle.properties`. / Compiled from the `git log` history; version boundaries come from `gradle.properties`.

## Русский

### 1.0.2

- Графитовая оболочка окна колонии: длинные подписи вкладок располагаются в несколько рядов, активная вкладка отмечена отдельной линией. Название поселения не накладывается на репутацию.
- Иконка с двумя крышами и желтым входом. В README добавлены иллюстрации основания и общего склада.
- Имя игрового JAR теперь включает версию Minecraft и Fabric. Механики и данные мира не менялись.

### 1.0.1 (2026-10-24)

- Жители отстраивают дома деревни после пожаров.
- Проект отмечен как эксперимент по изучению того, как ИИ работает в Minecraft.
- Руководства на русском и английском; убраны сгенерированные схемы и внутренние отчёты.

### 1.0.0 (2026-10-04 — 2026-10-21)

Версия 1.0.0 собиралась с 4 по 21 октября; ниже основные изменения этого периода.

**Основа (2026-10-04)**

- Ядро колонии, системы, работы жителей, отладочный MCP-мост.
- Окно колонии вместо ответов в чат, голограмма места склада, выравнивание площадки.
- Карьеры, деревенская стена, тревога с колоколом, ремонт, навыки, праздники, шесть новых зданий.
- Необязательный локальный ИИ-советник (Ollama или OpenAI-совместимый API) для ролей, стройки, крафта и спасения жителей.

**Работы и здания (2026-10-07 — 2026-10-08)**

- Ремесленники: оружейник, кузнец и повар работают за станками.
- Детский сад, питомник деревьев, съёмка местности, сеть дорог с фонарями, гостиница в пять этапов.
- Железный век, торговец колонии, таверна и трактирщик, школа, казармы, кладбище, лазарет и медики.
- Выносные склады и носильщики, пирсы и дома на воде.
- Набеги, тушение пожаров, мелкие дела, распорядок дня, указы, разведчики, караваны, новые мастерские.
- Жители обходят огонь и лаву, укрываются от дождя и грозы.
- Переработаны чертежи домов, производственных и общественных зданий.

**Безопасность и соседи (2026-10-11 — 2026-10-19)**

- Безопаснее террасы и шахты: предел срезки столбца, вода в туннелях закладывается.
- Жители укрываются в закрытых комнатах при тревоге, хранитель дверей закрывает двери.
- Соседние колонии: мнения, послы с дарами и договорами, караваны с носильщиками, гости на праздниках, помощь союзникам, войны с налётами на склады.
- Дороги между колониями с придорожными лагерями и указателями, семь новых зданий, деревни больше.
- Стены следуют за ростом деревни и действительно строятся; дороги начинаются на ровном месте и перекладываются при препятствии.

**Убежища и исправления (2026-10-21)**

- Двухэтажный бункер: жители укрываются в нём от набегов, осад и бурь.
- Колонии обслуживают ближние батареи мода Air Defense, если он установлен; тревога только на летающих врагов, опасных для жителей.
- Строители больше не встают из-за нехватки материалов, шахтёры оставляют себе кирку, дома без шерсти сдаются.

## English

### 1.0.2

- Graphite colony screen, adaptive tab rows, and a distinct active marker. Colony name and reputation no longer overlap.
- Two-house icon and original illustrations of founding and shared stock. The game JAR now identifies its Minecraft version and loader. World data and game mechanics are unchanged.

### 1.0.1 (2026-10-24)

- Colonists rebuild village houses after fires.
- The project is marked as an experiment studying how AI works in Minecraft.
- User guides in Russian and English; generated diagrams and internal reports removed.

### 1.0.0 (2026-10-04 to 2026-10-21)

Version 1.0.0 was built up from 4 to 21 October; below are the main changes of that period.

**Foundation (2026-10-04)**

- Colony core, systems, villager jobs, debug MCP bridge.
- A colony window instead of chat replies, a placement hologram for the storage, levelled storage sites.
- Quarries, the village wall, the alarm bell, repairs, skills, festivals, six new buildings.
- An optional local AI advisor (Ollama or an OpenAI-compatible API) for roles, building, crafting and rescues.

**Jobs and buildings (2026-10-07 to 2026-10-08)**

- Crafters: fletcher, smith and cook work at workstations.
- Kindergarten, tree nursery, terrain survey, a path network with lamp posts, a five-stage town hall.
- Iron age, colony trader, tavern and innkeeper, school, barracks, graveyard, infirmary and medics.
- Outposts and porters, piers and houses on water.
- Raids, firefighting, chores, daily routine, decrees, scouts, caravans, new workshops.
- Villagers avoid fire and lava and shelter from rain and thunder.
- House, production and civic blueprints redesigned.

**Safety and neighbours (2026-10-11 to 2026-10-19)**

- Safer terraces and mines: a cap on column cuts, tunnel water plugged.
- Villagers shelter in closed rooms during alarms, a door keeper shuts colony doors.
- Neighbouring colonies: opinions, envoys with gifts and treaties, walking caravans, festival visits, help for allies, wars with storehouse raids.
- Roads between colonies with roadside camps and signposts, seven new buildings, bigger villages.
- Walls follow the village as it grows and actually get built; roads start on level ground and retry when blocked.

**Shelters and fixes (2026-10-21)**

- A two-floor bunker where colonists shelter from raids, sieges and storms.
- Colonies run nearby Air Defense batteries when that mod is installed; the air raid alarm only fires for flying hostiles that endanger colonists.
- Builders stop stalling on missing materials, miners keep a pickaxe, houses without wool are handed over.
