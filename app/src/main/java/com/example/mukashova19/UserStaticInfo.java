package com.example.mukashova19;

import java.util.ArrayList;
import java.util.List;

public class UserStaticInfo {
    /** Список пользователей для MainActivity */
    public static List<User> users = new ArrayList<>();

    /** Константы для Firebase */
    public final static String POSITION = "position";
    public final static String USERS_SIGN_IN_INFO = "UsersSignInInfo";
    public final static String USERS_PROFILE_INFO = "UsersProfileInfo";
    public final static String PASSWORD = "password";
    public final static String PROFILE_ID = "profileId";
    public final static String NAME = "name";
    public final static String AGE = "age";
    public final static String STATE = "state";

    /** ID пользователя, полученный после входа */
    public static String profileId;

    /** Конструктор, который наполняет список при первом запуске */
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