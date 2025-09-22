package com.singleton;

public class SingletonModel {
    private SingletonModel instace = null;

    public SingletonModel getInstace() {
        if (instace == null) {
            instace = new SingletonModel();
        } return instace;
    }
}
