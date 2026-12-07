package ru.kemsu.lab9.task3;

import java.util.Random; //Импортируем Random для генерации тестовых заказов
import java.util.concurrent.ExecutorService; //Импортируем интерфейс ExecutorService
import java.util.concurrent.Executors; //Импортируем класс Executors для создания пула потоков
import java.util.concurrent.TimeUnit; //Импортируем TimeUnit для ожидания завершения пула

//Главный класс для демонстрации работы склада на базе ExecutorService (Задание № 3)
public class Task3Main {

    public static void main(String[] args) {
        //Задаём максимальную вместимость очереди на складе
        final int warehouseCapacity = 5;
        //Задаём размер пула потоков-обработчиков внутри склада
        final int fulfillmentPoolSize = 3;
        //Задаём общее количество заказов n, которое нужно создать и обработать
        final int totalOrders = 15;

        //Создаём экземпляр склада с внутренним пулом потоков обработки
        ShoeWarehouseExecutor warehouse = new ShoeWarehouseExecutor(warehouseCapacity, fulfillmentPoolSize);
        //Создаём отдельный фиксированный пул потоков в main для отправки заказов на склад
        ExecutorService producerExecutor = Executors.newFixedThreadPool(2);
        //Создаём генератор случайных чисел для формирования данных заказов
        Random random = new Random();

        //В цикле отправляем n задач на создание и передачу заказов в пул producerExecutor
        for (int i = 1; i <= totalOrders; i++) {
            //Фиксируем номер текущего заказа в effectively final переменной для лямбды
            final int orderId = i;
            //Отправляем задачу отправки заказа в пул потоков производителей
            producerExecutor.submit(() -> {
                //Выбираем случайный тип обуви из списка доступных на складе
                String shoeType = ShoeWarehouseExecutor.SHOE_TYPES.get(
                        random.nextInt(ShoeWarehouseExecutor.SHOE_TYPES.size())
                );
                //Генерируем случайное количество пар обуви (от 1 до 10)
                int quantity = random.nextInt(10) + 1;
                //Создаём объект заказа
                Order order = new Order(orderId, shoeType, quantity);
                //Передаём заказ на склад (внутри receiveOrder также ставится задача в пул склада)
                warehouse.receiveOrder(order);
            });
        }

        //Инициируем штатное завершение пула отправки заказов (новые задачи больше не принимаются)
        producerExecutor.shutdown();
        //Открываем блок try для ожидания отправки всех заказов на склад
        try {
            //Ожидаем, пока пул производителей полностью отправит все n заказов на склад
            if (!producerExecutor.awaitTermination(1, TimeUnit.MINUTES)) {
                //Если отправка не уложилась в таймаут, принудительно останавливаем пул
                producerExecutor.shutdownNow();
            }
            //Перехватываем прерывание главного потока во время ожидания
        } catch (InterruptedException e) {
            //Принудительно завершаем пул при прерывании
            producerExecutor.shutdownNow();
            //Восстанавливаем флаг прерывания главного потока
            Thread.currentThread().interrupt();
        }

        //Завершаем работу внутреннего пула обработки заказов склада и ждём выполнения всех задач
        warehouse.shutdown();

        //Выводим итоговое сообщение о том, что все пулы завершили работу, а заказы обработаны
        System.out.println("Работа склада (Задание № 3) завершена. Все " + totalOrders + " заказов обработаны, пулы остановлены.");
    }
}
