package com.maps.crud;

import java.util.Objects;
import java.util.Stack;

public class User {
    private String name;
    private Integer capacity;

    public User(String name, Integer capacity) {
        this.name = name;
        this.capacity = capacity;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;

        User user = (User) o;
        return name.equals(user.name);
    }

    @Override
    public int hashCode() {
        int result = Objects.hashCode(name);
        result = 31 * result + Objects.hashCode(capacity);
        return result;
    }
}
