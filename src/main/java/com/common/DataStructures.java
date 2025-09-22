package com.common;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;

public class DataStructures {
    Map<String, String> map = Collections.synchronizedMap(new HashMap<>());
    List<Integer> list = Collections.synchronizedList(new ArrayList<>());
}
