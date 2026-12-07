package ru.kemsu.lab9.task1;

//Объявляем класс задачи, реализующий функциональный интерфейс Runnable
public class OddRunnable implements Runnable {

    //Реализуем обязательный метод run(), который будет запущен внутри объекта Thread
    @Override
    public void run() {
        //Запускаем цикл на 5 итераций (индексы от 0 до 4)
        for (int i = 0; i < 5; i++) {
            //Вычисляем очередное нечётное число (1, 3, 5, 7, 9)
            int oddNumber = i * 2 + 1;
            //Выводим имя текущего потока и вычисленное нечётное число в консоль
            System.out.println(Thread.currentThread().getName() + " (Runnable): " + oddNumber);
            //Открываем блок try для обработки возможного прерывания паузы
            try {
                //Делаем небольшую паузу в 100 мс, чтобы потоки чередовались в выводе
                Thread.sleep(100);
                //Перехватываем исключение InterruptedException при прерывании потока
            } catch (InterruptedException e) {
                //Восстанавливаем статус прерывания у текущего потока
                Thread.currentThread().interrupt();

                break;
            }
        }
    }
}
