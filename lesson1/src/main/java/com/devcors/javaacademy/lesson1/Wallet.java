package com.devcors.javaacademy.lesson1;

public class Wallet {
      int actualBalance;

    public Wallet() {}

    public Wallet(int actualBalance) {
        this.actualBalance = actualBalance;
    }

    public int actualBalance() {
        return actualBalance;
    }

    public void takeMoney(int amount) {
        actualBalance -= amount;
    }

    public void saveMoney(int amount) {
        actualBalance += amount;
    }

    @Override
    public String toString() {
        return "Actual balance is: " + actualBalance;
    }
}
