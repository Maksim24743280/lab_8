package ru.kemsu.lab9.task2;

import java.util.ArrayList; //Импортируем ArrayList для хранения списка потоков-потребителей
import java.util.List; //Импортируем интерфейс List
import java.util.Random; //Импортируем Random для случайного выбора типа и количества обуви


public class Task2Main {

    public static void main(String[] args) {
        //Задаём максимальную вместимость склада (ограниченная очередь на 5 заказов)
        final int warehouseCapacity = 5;
        //Задаём количество заказов, обрабатываемых одним потоком Consumer (строго 5 по условию)
        final int ordersPerConsumer = 5;
        //Задаём количество потоков-потребителей
        final int consumerCount = 3;
        //Вычисляем общее число заказов n, кратное 5 (3 * 5 = 15 заказов)
        final int totalOrders = consumerCount * ordersPerConsumer;

        //Создаём экземпляр склада с заданной вместимостью
        ShoeWarehouse warehouse = new ShoeWarehouse(warehouseCapacity);
        //Создаём генератор случайных чисел для формирования параметров заказов
        Random random = new Random();

        //Создаём поток-производитель (Producer) с помощью лямбда-выражения Runnable
        Thread producerThread = new Thread(() -> {
            //Запускаем цикл генерации n заказов (от 1 до totalOrders)
            for (int i = 1; i <= totalOrders; i++) {
                //Выбираем случайный тип обуви из публичного статического списка склада
                String shoeType = ShoeWarehouse.SHOE_TYPES.get(random.nextInt(ShoeWarehouse.SHOE_TYPES.size()));
                //Генерируем случайное количество пар обуви в заказе (от 1 до 10)
                int quantity = random.nextInt(10) + 1;
                //Создаём новый объект заказа с текущим порядковым номером
                Order order = new Order(i, shoeType, quantity);
                //Передаём созданный заказ на склад
                warehouse.receiveOrder(order);
                //Открываем блок try для имитации небольшого интервала поступления заказов
                try {
                    //Приостанавливаем производителя на 40 мс
                    Thread.sleep(40);
                    //Перехватываем возможное прерывание сна
                } catch (InterruptedException e) {
                    //Восстанавливаем флаг прерывания потока
                    Thread.currentThread().interrupt();
                    //Прерываем цикл генерации заказов
                    break;
                }
            }
            //Выводим сообщение о том, что производитель отправил все заказы
            System.out.println("=== Producer завершил генерацию всех " + totalOrders + " заказов ===");
        }, "Producer-1"); //Задаём имя потоку производителя

        //Создаём список для хранения всех потоков-потребителей
        List<Thread> consumerThreads = new ArrayList<>();
        //Запускаем цикл создания consumerCount потоков-потребителей
        for (int c = 1; c <= consumerCount; c++) {
            //Создаём очередной поток-потребитель, который обработает ровно 5 заказов
            Thread consumerThread = new Thread(() -> {
                //Внутренний цикл на 5 итераций (по 5 заказов на каждый поток Consumer)
                for (int j = 0; j < ordersPerConsumer; j++) {
                    //Запрашиваем и обрабатываем один заказ со склада
                    warehouse.fulfillOrder();
                    //Открываем блок try для имитации времени сборки/упаковки заказа
                    try {
                        //Приостанавливаем потребителя на 120 мс (медленнее производителя, чтобы проверить заполнение)
                        Thread.sleep(120);
                        //Перехватываем возможное прерывание
                    } catch (InterruptedException e) {
                        //Восстанавливаем статус прерывания
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
                //Сообщаем о завершении работы конкретного потребителя
                System.out.println("=== " + Thread.currentThread().getName() + " обработал 5 заказов и завершил работу ===");
            }, "Consumer-" + c); //Присваиваем уникальное имя потоку потребителя
            //Добавляем созданный поток в список потребителей
            consumerThreads.add(consumerThread);
        }

        //Запускаем поток производителя через метод start()
        producerThread.start();
        //Проходим по списку всех потоков-потребителей
        for (Thread consumer : consumerThreads) {
            //Запускаем каждый поток-потребитель через метод start()
            consumer.start();
        }

        //Открываем блок try для ожидания завершения всех потоков в main
        try {
            //Ждём завершения потока производителя
            producerThread.join();
            //Проходим по всем потокам-потребителям
            for (Thread consumer : consumerThreads) {
                //Ждём завершения каждого потока-потребителя
                consumer.join();
            }
            //Обрабатываем возможное прерывание главного потока
        } catch (InterruptedException e) {
            //Восстанавливаем флаг прерывания главного потока
            Thread.currentThread().interrupt();
        }

        //Выводим финальное сообщение об успешной обработке всех заказов
        System.out.println("Работа склада (Задание № 2) успешно завершена. Все " + totalOrders + " заказов обработаны.");
    }
}