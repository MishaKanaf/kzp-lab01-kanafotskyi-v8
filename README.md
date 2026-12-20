# KZP Lab 02 - Movie Catalog (Variant 8)

Кросплатформний консольний Java-застосунок для роботи з каталогом фільмів (Варіант 8), перебудований з лабораторної роботи №1 на об'єктну модель.

## Що змінилось у Lab 02 (версія 2.0.0)
- Додано незмінний клас-сутність Movie (title, director, year, minutes, rating) з перевіркою інваріантів у конструкторі та без відкритих setter-ів.
- Додано статичний фабричний метод Movie.fromCsv(String line) для розбору CSV-рядка (title;director;year;minutes;rating).
- Додано допоміжний незмінний record YearRating(int year, double rating) і метод Movie.toYearRating().
- Перевизначено toString() з форматуванням через Locale.ROOT.
- Збережено формат вхідного файлу data/input.csv (UTF-8, роздільник ;) та підсумкові показники Lab 01.

## Формат вхідних даних
title;director;year;minutes;rating

Приклад:
Тіні забутих предків;Сергій Параджанов;1965;97;8.2
Поводир;Олесь Санін;2014;122;7.8
Довбуш;Олесь Санін;2023;120;8.1

## Команди перевірки
- .\mvnw.cmd -B test
- .\mvnw.cmd -B clean verify
- java -jar target\lab01-2.0.0.jar --version