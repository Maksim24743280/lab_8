package ru.kemsu.lab9.task1;

public class Task1Main {

    public static void main(String[] args) {
        //Создаём первый поток на основе нашего подкласса EvenThread
        Thread evenThread = new EvenThread();
        //Задаём понятное имя первому потоку для удобной отладки в консоли
        evenThread.setName("Even-Worker");

        //Создаём второй поток, передавая в конструктор Thread экземпляр OddRunnable
        Thread oddThread = new Thread(new OddRunnable());
        //Задаём понятное имя второму потоку
        oddThread.setName("Odd-Worker");

        //Запускаем первый поток асинхронно через метод start() (НЕ run())
        evenThread.start();
        //Запускаем второй поток асинхронно через метод start() сразу следом за первым
        oddThread.start();

        //Открываем блок try для ожидания завершения созданных потоков главным потоком
        try {
            //Ожидаем полного завершения работы потока чётных чисел
            evenThread.join();
            //Ожидаем полного завершения работы потока нечётных чисел
            oddThread.join();
            //Обрабатываем возможное прерывание главного потока во время ожидания
        } catch (InterruptedException e) {
            //Восстанавливаем флаг прерывания главного потока
            Thread.currentThread().interrupt();
        }


        System.out.println("Оба потока завершили вывод чисел.");
    }
}