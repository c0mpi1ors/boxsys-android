package com.alibaba.boxsys2.engine;

import java.util.HashMap;
import java.util.Map;

/**
 * BoxCache
 * <p/>
 * Box缓存管理类
 * BoxCache是两层的，是这样的结构：
 * BoxCache->BoxCacheItem->String
 * <p/>
 * Created by chunyi.zhoucy on 14-4-25.
 */
class BoxCache {

    /**
     * Cache条目
     */
    private class BoxCacheItem {

        private Map<String, Box> boxNameCache = new HashMap<String, Box>();

        /**
         * 加入一条数据
         * @param boxName
         * @param boxObj
         */
        public void set(String boxName, Box boxObj) {
            boxNameCache.put(boxName, boxObj);
        }

        /**
         * 获得一条数据
         * @param boxName
         * @return
         */
        public Box get(String boxName) {
            return boxNameCache.get(boxName);
        }

        /**
         * 清除一条数据
         * @param boxName
         */
        public void clear(String boxName) {
            Box box = boxNameCache.get(boxName);
            if (box!=null) {
                box.onDestroy();
                boxNameCache.remove(boxName);
            }
        }

        /**
         * 清除所有数据
         */
        public void clearAll() {
            for (String boxName : boxNameCache.keySet()) {
                clear(boxName);
            }
        }
    }

    private Map<String, BoxCacheItem> handlerCache = new HashMap<String, BoxCacheItem>();

    /**
     * 存储一个Box
     * @param boxName
     * @param key
     * @param boxObj
     */
    public void set(String boxName, String key, Box boxObj) {

        BoxCacheItem item = handlerCache.get(key);
        if (item == null) {
            item = new BoxCacheItem();
            handlerCache.put(key, item);
        }
        item.set(boxName, boxObj);
    }

    /**
     * 根据key和box名，获得一个Box缓存数据
     * @param boxName
     * @param key
     * @return
     */
    public Box get(String boxName, String key) {
        BoxCacheItem item = handlerCache.get(key);
        if (item != null) {
            return item.get(boxName);
        }
        return null;
    }

    /**
     * 清除一个key对应下的某个Box缓存
     * @param boxName
     * @param key
     */
    public void clear(String boxName, String key) {
        BoxCacheItem item = handlerCache.get(key);
        if (item != null) {
            item.clear(boxName);
        }
    }

    /**
     * 清除一个key关联的所有缓存数据
     * @param key
     */
    public void clearHandler(String key) {
        BoxCacheItem item = handlerCache.get(key);
        if (item != null) {
            item.clearAll();
            handlerCache.remove(item);
        }
    }

    /**
     * 缓存所有缓存数据
     */
    public void clearAll() {
        for (String key : handlerCache.keySet()) {
            clearHandler(key);
        }
    }
}
