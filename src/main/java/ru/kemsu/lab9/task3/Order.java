package ru.kemsu.lab9.task3;

//Используем record для описания структуры заказа в третьем задании
public record Order(
        int orderId,      //Идентификатор заказа
        String shoeType,  //Тип обуви
        int quantity      //Количество пар обуви
) {
    //Компактный конструктор для валидации количества товара
    public Order {
        //Проверяем, что количество пар обуви больше нуля
        if (quantity <= 0) {
            //Выбрасываем исключение при недопустимом значении
            throw new IllegalArgumentException("Количество товара должно быть больше нуля");
        }
    }
}