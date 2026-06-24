package com.example.cloud.dms.fnData;

import java.io.IOException;
import java.util.ArrayList;

public class HeapOOM {
    public static void main(String[] args) throws InterruptedException, IOException {

        ArrayList<Object> objects = new ArrayList<>();
        while (true) {
            objects.add(new byte[1024 * 1024 * 1]);
        }
    }
}
