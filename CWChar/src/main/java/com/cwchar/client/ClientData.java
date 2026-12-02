package com.cwchar.client;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import com.cwchar.CharacterData;

public class ClientData {
    private static final Map<UUID, CharacterData> MAP = new ConcurrentHashMap<>();
    public static CharacterData get(UUID id) { return MAP.get(id); }
    public static void put(UUID id, CharacterData d) { MAP.put(id, d); }
    public static void remove(UUID id) { MAP.remove(id); }
    public static void clear() { MAP.clear(); }
}
