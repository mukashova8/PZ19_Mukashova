package com.example.mukashova19;

import java.util.ArrayList;
import java.util.List;

public class UserStaticInfo {
    public static List<User> users = new ArrayList<>();

    public UserStaticInfo() {
        if (users.size() == 0) {
            AddUsersInList();
        }
    }

    private void AddUsersInList() {
        users.add(new User("Иван", "Я усталь", 19, 0));
        users.add(new User("Петр", "Работаю", 25, 1));
        users.add(new User("Анна", "Сплю", 21, 2));
        users.add(new User("Мария", "Учись", 22, 1));
    }
}
