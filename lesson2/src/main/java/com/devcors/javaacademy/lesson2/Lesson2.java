package com.devcors.javaacademy.lesson2;

import java.util.ArrayList;

public class Lesson2 {

    /**
     * <strong>Homework 2</strong>
     * Try to finish implementation of {@link DevCorsListImpl}.
     * Use DevCorsListTest.java test to verify correctness of your implementation.
     * <strong>Bonus</strong> - try to extend {@link DevCorsList} with {@link Iterable} interface and implement custom iterator {@link Iterable#iterator} for our collection.
     * @param args
     */
    public static void main(String[] args) {
        DevCorsListImpl<String> devCorsList = new DevCorsListImpl<>();
        devCorsList.add("A");
        devCorsList.add("B");
        devCorsList.add("C");

        for (String element : devCorsList) {
            System.out.println(element);
        }
    }
}
