package ru.kemsu.lab9.task2;

import java.util.LinkedList; //Импортируем LinkedList для реализации FIFO-очереди
import java.util.List; //Импортируем интерфейс List
import java.util.Queue; //Импортируем интерфейс Queue для работы по принципу FIFO

//Объявляем класс склада обуви, выступающий монитором синхронизации
public class ShoeWarehouse {

    //Публичный статический неизменяемый список доступных типов обуви на складе
    public static final List<String> SHOE_TYPES = List.of(
            "Nike Air Max",       //Первый доступный тип обуви
            "Adidas Ultraboost",  //Второй доступный тип обуви
            "New Balance 574",    //Третий доступный тип обуви
            "Puma RS-X",          //Четвёртый доступный тип обуви
            "Reebok Classic"      //Пятый доступный тип обуви
    );

    //Приватная очередь заказов, работающая по принципу FIFO (первым пришёл — первым ушёл)
    private final Queue<Order> orders = new LinkedList<>();
    //Приватное поле, хранящее максимальную вместимость склада (очереди)
    private final int capacity;

    //Конструктор склада, принимающий максимальную вместимость очереди заказов
    public ShoeWarehouse(int capacity) {
        //Проверяем, что вместимость склада является положительным числом
        if (capacity <= 0) {
            //Выбрасываем исключение при некорректной вместимости
            throw new IllegalArgumentException("Вместимость склада должна быть больше 0");
        }
        //Сохраняем переданную вместимость в поле объекта
        this.capacity = capacity;
    }

    //Синхронизированный метод приёма заказа от производителя (захватывает монитор this)
    public synchronized void receiveOrder(Order order) {
        //В цикле while проверяем, не заполнена ли очередь (защита от ложных пробуждений)
        while (orders.size() >= capacity) {
            //Открываем блок try для вызова блокирующего метода wait()
            try {
                //Выводим диагностическое сообщение о том, что склад полон и производитель ждёт
                System.out.println("[Склад ПОЛОН] Producer ждёт освобождения места для заказа #" + order.orderId());
                //Освобождаем монитор и переводим поток Producer в режим ожидания
                wait();
                //Перехватываем прерывание потока во время ожидания
            } catch (InterruptedException e) {
                //Восстанавливаем флаг прерывания потока
                Thread.currentThread().interrupt();
                //Выходим из метода при прерывании
                return;
            }
        }

        //Добавляем новый заказ в хвост FIFO-очереди
        orders.offer(order);
        //Выводим информацию о принятом заказе и текущей заполненности склада
        System.out.printf("[Принят] %s | Заказов на складе: %d/%d%n", order, orders.size(), capacity);
        //Будим все ожидающие потоки (Consumers), так как состояние очереди изменилось
        notifyAll();
    }

    //Синхронизированный метод обработки (выдачи) заказа потребителю (захватывает монитор this)
    public synchronized Order fulfillOrder() {
        //В цикле while проверяем, не пуста ли очередь заказов (защита от spurious wakeup)
        while (orders.isEmpty()) {
            //Открываем блок try для вызова wait()
            try {
                //Выводим сообщение о том, что склад пуст и потребитель ожидает заказы
                System.out.println("[Склад ПУСТ] " + Thread.currentThread().getName() + " ждёт новых заказов...");
                //Освобождаем монитор и переводим поток Consumer в состояние ожидания
                wait();
                //Перехватываем исключение прерывания
            } catch (InterruptedException e) {
                //Восстанавливаем флаг прерывания текущего потока
                Thread.currentThread().interrupt();
                //Возвращаем null при прерывании
                return null;
            }
        }

        //Извлекаем самый старый заказ из головы FIFO-очереди
        Order processedOrder = orders.poll();
        //Выводим информацию об обработанном заказе и остатке на складе
        System.out.printf("[Обработан (%s)] %s | Осталось на складе: %d/%d%n",
                Thread.currentThread().getName(), processedOrder, orders.size(), capacity);
        //Будим все ожидающие потоки (включая Producer), так как освободилось место
        notifyAll();
        //Возвращаем извлечённый заказ потребителю
        return processedOrder;
    }
}