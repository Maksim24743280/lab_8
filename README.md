# Лабораторная работа № 9. Многопоточность в Java

**Автор:** Луцкий Максим  
**Группа:** КБ-251  
**Стек:** Java 25 LTS, Maven

## Описание заданий

1. **Задание № 1 (`ru.kemsu.lab9.task1.Task1Main`)** — создание и асинхронный запуск через `start()` двух потоков: наследника `java.lang.Thread` (выводит 5 чётных чисел) и реализации `java.lang.Runnable` (выводит 5 нечётных чисел).
2. **Задание № 2 (`ru.kemsu.lab9.task2.Task2Main`)** — реализация паттерна Producer-Consumer для склада обуви `ShoeWarehouse` с ограниченной FIFO-очередью и ручной синхронизацией через `wait()` и `notifyAll()`.
3. **Задание № 3 (`ru.kemsu.lab9.task3.Task3Main`)** — модификация склада обуви `ShoeWarehouseExecutor` с использованием двух пулов потоков `ExecutorService` (для генерации заказов в `main` и для их обработки внутри склада).

## Сборка проекта

```bash
mvn clean compile
```
## Запуск заданий

```bash
Запуск задания № 1:
mvn exec:java "-Dexec.mainClass=ru.kemsu.lab9.task1.Task1Main"

Запуск задания № 2:
mvn exec:java "-Dexec.mainClass=ru.kemsu.lab9.task2.Task2Main"

Запуск задания № 3:
mvn exec:java "-Dexec.mainClass=ru.kemsu.lab9.task3.Task3Main"
```
