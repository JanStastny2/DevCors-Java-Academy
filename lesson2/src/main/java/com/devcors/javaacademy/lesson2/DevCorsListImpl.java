package com.devcors.javaacademy.lesson2;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

public final class DevCorsListImpl<T> implements DevCorsList<T>, Iterable<T> {

    List<T> list = new ArrayList<>();

    public DevCorsListImpl() {
    }

    @Override
    public void add(T element) {
        list.add(element);
    }

    @Override
    public T get(int i) {
        if (i < 0) {
            throw new IllegalArgumentException("Index cannot be negative");
        }
        if (i >= list.size()) {
            throw new IndexOutOfBoundsException("Index out of bounds");
        }
        return list.get(i);
    }

    @Override
    public void remove(int i) {
        if (i < 0) {
            throw new IllegalArgumentException("Index cannot be negative");
        }
        if (i >= list.size()) {
            throw new IndexOutOfBoundsException("Index out of bounds");
        }
        list.remove(i);
    }

    @Override
    public int size() {
        return list.size();
    }


    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            int index = list.size() - 1;

            @Override
            public boolean hasNext() {
                return index >= 0;
            }

            @Override
            public T next() {
                if (hasNext())
                    return list.get(index--);
                throw new NoSuchElementException();
            }
        };
    }


}
