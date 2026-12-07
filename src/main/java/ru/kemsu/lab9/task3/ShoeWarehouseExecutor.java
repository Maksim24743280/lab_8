package ru.kemsu.lab9.task3;

import java.util.LinkedList; //Импортируем LinkedList для FIFO-очереди
import java.util.List; //Импортируем интерфейс List
import java.util.Queue; //Импортируем интерфейс Queue
import java.util.concurrent.ExecutorService; //Импортируем интерфейс пула потоков ExecutorService
import java.util.concurrent.Executors; //Импортируем фабрику пулов потоков Executors
import java.util.concurrent.TimeUnit; //Импортируем единицы измерения времени для awaitTermination

//Объявляем класс склада обуви, управляющий собственным пулом потоков для обработки заказов
public class ShoeWarehouseExecutor {

    //Публичный статический список доступных типов обуви
    public static final List<String> SHOE_TYPES = List.of(
            "Nike Air Max",       //Первый тип обуви
            "Adidas Ultraboost",  //Второй тип обуви
            "New Balance 574",    //Третий тип обуви
            "Puma RS-X",          //Четвёртый тип обуви
            "Reebok Classic"      //Пятый тип обуви
    );

    //Приватная FIFO-очередь для хранения поступивших на склад заказов
    private final Queue<Order> orders = new LinkedList<>();
    //Максимальная вместимость очереди склада
    private final int capacity;
    //Пул потоков внутри класса склада для асинхронной обработки заказов (Consumers)
    private final ExecutorService fulfillmentExecutor;

    //Конструктор склада, принимающий вместимость очереди и размер пула обработчиков
    public ShoeWarehouseExecutor(int capacity, int fulfillmentPoolSize) {
        //Проверяем корректность заданной вместимости
        if (capacity <= 0) {
            //Выбрасываем исключение при некорректной вместимости
            throw new IllegalArgumentException("Вместимость склада должна быть больше 0");
        }
        //Проверяем корректность размера пула потоков
        if (fulfillmentPoolSize <= 0) {
            //Выбрасываем исключение при некорректном размере пула
            throw new IllegalArgumentException("Размер пула обработчиков должен быть больше 0");
        }
        //Инициализируем поле вместимости склада
        this.capacity = capacity;
        //Создаём фиксированный пул потоков внутри склада для обработки заказов
        this.fulfillmentExecutor = Executors.newFixedThreadPool(fulfillmentPoolSize);
    }

    //Синхронизированный метод приёма заказа на склад (вызывается из пула производителей)
    public synchronized void receiveOrder(Order order) {
        //В цикле while ожидаем освобождения места, если очередь заполнена до предела
        while (orders.size() >= capacity) {
            //Открываем блок try для вызова wait()
            try {
                //Выводим сообщение об ожидании свободного места на складе
                System.out.println("[Склад ПОЛОН] Поток " + Thread.currentThread().getName()
                        + " ждёт места для заказа #" + order.orderId());
                //Освобождаем монитор и переводим поток в режим ожидания
                wait();
                //Перехватываем прерывание потока
            } catch (InterruptedException e) {
                //Восстанавливаем флаг прерывания потока
                Thread.currentThread().interrupt();
                //Выходим из метода при прерывании
                return;
            }
        }

        //Добавляем заказ в хвост очереди FIFO
        orders.offer(order);
        //Выводим информацию о принятом заказе
        System.out.printf("[Принят (%s)] %s | Заказов на складе: %d/%d%n",
                Thread.currentThread().getName(), order, orders.size(), capacity);
        //Отправляем в пул обработчиков склада задачу на выполнение одного заказа
        fulfillmentExecutor.submit(this::fulfillOrder);
        //Уведомляем все ожидающие потоки об изменении состояния очереди
        notifyAll();
    }

    //Синхронизированный метод извлечения и обработки одного заказа из очереди
    public synchronized Order fulfillOrder() {
        //В цикле while проверяем наличие заказов в очереди
        while (orders.isEmpty()) {
            //Открываем блок try для ожидания появления заказа
            try {
                //Освобождаем монитор и ждём поступления заказа
                wait();
                //Перехватываем исключение прерывания
            } catch (InterruptedException e) {
                //Восстанавливаем флаг прерывания
                Thread.currentThread().interrupt();
                //Возвращаем null при прерывании
                return null;
            }
        }

        //Извлекаем самый ранний заказ из головы FIFO-очереди
        Order processedOrder = orders.poll();
        //Выводим лог об успешной обработке заказа рабочим потоком из пула склада
        System.out.printf("[Обработан (%s)] %s | Осталось на складе: %d/%d%n",
                Thread.currentThread().getName(), processedOrder, orders.size(), capacity);
        //Уведомляем ожидающие потоки-производители о том, что на складе освободилось место
        notifyAll();
        //Возвращаем обработанный заказ
        return processedOrder;
    }

    //Метод корректного завершения работы внутреннего пула обработчиков склада
    public void shutdown() {
        //Запрещаем приём новых задач в пул обработчиков, но даём завершиться текущим
        fulfillmentExecutor.shutdown();
        //Открываем блок try для ожидания полного завершения всех задач в пуле
        try {
            //Ожидаем до 1 минуты завершения всех отправленных задач обработки заказов
            if (!fulfillmentExecutor.awaitTermination(1, TimeUnit.MINUTES)) {
                //Принудительно останавливаем зависшие задачи при превышении таймаута
                fulfillmentExecutor.shutdownNow();
            }
            //Перехватываем прерывание во время ожидания завершения пула
        } catch (InterruptedException e) {
            //Принудительно останавливаем пул при прерывании
            fulfillmentExecutor.shutdownNow();
            //Восстанавливаем флаг прерывания текущего потока
            Thread.currentThread().interrupt();
        }
    }
}