"""Генератор входных данных для РГР: журнал тренировок за июнь–декабрь 2026."""
import datetime as dt
import random

random.seed(18)
EXERCISES = {
    "Приседания": (60, 2.5, 4, 8),
    "Жим лёжа": (55, 2.5, 4, 8),
    "Становая тяга": (80, 2.5, 3, 5),
    "Жим стоя": (30, 1.25, 4, 8),
    "Тяга штанги в наклоне": (45, 2.5, 4, 10),
    "Подтягивания с весом": (5, 1.25, 4, 6),
    "Выпады с гантелями": (16, 1, 3, 12),
    "Жим ногами": (120, 5, 4, 12),
    "Сгибания на бицепс": (12, 1, 3, 12),
    "Разгибания на трицепс": (15, 1, 3, 12),
}
PLAN = {
    0: ["Приседания", "Жим лёжа", "Тяга штанги в наклоне", "Сгибания на бицепс", "Разгибания на трицепс"],
    1: ["Становая тяга", "Жим стоя", "Подтягивания с весом", "Выпады с гантелями", "Жим ногами"],
    3: ["Приседания", "Жим лёжа", "Подтягивания с весом", "Сгибания на бицепс", "Жим ногами"],
    4: ["Становая тяга", "Жим стоя", "Тяга штанги в наклоне", "Выпады с гантелями", "Разгибания на трицепс"],
}
BROKEN = [
    "2026-10-07;Жим лёжа;4;8",
    "2026-10-14;Приседания;четыре;8;80",
    "2026-13-02;Жим стоя;4;8;40",
    "2026-10-21;;4;8;60",
    "2026-10-28;Становая тяга;3;5;-100",
    "2026-11-04;Жим ногами;4;12;140;лишнее",
]

current = {name: params[0] for name, params in EXERCISES.items()}
rows = ["# date;exercise;sets;reps;weight"]
day = dt.date(2026, 6, 1)
while day <= dt.date(2026, 12, 12):
    if day.weekday() in PLAN and random.random() > 0.06:
        for name in PLAN[day.weekday()]:
            base, step, sets, reps = EXERCISES[name]
            if random.random() < 0.32:
                current[name] += step
            elif random.random() < 0.08:
                current[name] = max(base, current[name] - step)
            reps_done = reps + random.choice([-1, 0, 0, 0, 1])
            rows.append(f"{day.isoformat()};{name};{sets};{reps_done};{current[name]:g}")
    day += dt.timedelta(days=1)
for i, line in enumerate(BROKEN):
    rows.insert(150 + i * 60, line)
rows.insert(300, "")

with open("data/workouts.csv", "w", encoding="utf-8") as f:
    f.write("\n".join(rows) + "\n")
sample = rows[:1] + [r for r in rows[1:] if r.startswith("2026-10-0") and r not in BROKEN][:10] + [BROKEN[0]]
with open("data/sample.csv", "w", encoding="utf-8") as f:
    f.write("\n".join(sample) + "\n")
print(len(rows), "строк записано в data/workouts.csv")
