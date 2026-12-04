package semester1.practice14.homework;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

class LeaderboardRegistry {
    // HashMap: нік -> бали, пошук за O(1)
    private final Map<String, Integer> playerScores = new HashMap<>();
    // TreeMap зі зворотним порядком: бали -> нік, рейтинг за спаданням за O(log n)
    private final NavigableMap<Integer, String> rankedPlayers = new TreeMap<>(Collections.reverseOrder());

    public void registerOrUpdatePlayer(String nickname, int newScore) {
        if (nickname == null || nickname.trim().isEmpty()) {
            System.out.println("  ⚠️ Некоректний нікнейм — гравця не додано.");
            return;
        }
        if (playerScores.containsKey(nickname)) {
            int oldScore = playerScores.get(nickname);
            rankedPlayers.remove(oldScore); // прибираємо "привида" зі старим рейтингом
        }
        playerScores.put(nickname, newScore);
        rankedPlayers.put(newScore, nickname);
    }

    public int getScore(String nickname) {
        return playerScores.getOrDefault(nickname, -1);
    }

    public boolean hasScoreInRanking(int score) {
        return rankedPlayers.containsKey(score);
    }

    public int size() {
        return playerScores.size();
    }

    public void printTopPlayers(int limit) {
        int place = 1;
        for (Map.Entry<Integer, String> entry : rankedPlayers.entrySet()) {
            if (place > limit) {
                break;
            }
            System.out.printf("    #%d | %-10s — %d балів%n", place, entry.getValue(), entry.getKey());
            place++;
        }
    }

    public ArrayList<String> getTopList(int limit) {
        ArrayList<String> top = new ArrayList<>();
        for (Map.Entry<Integer, String> entry : rankedPlayers.entrySet()) {
            if (top.size() == limit) {
                break;
            }
            top.add(entry.getValue() + "=" + entry.getKey());
        }
        return top;
    }

    public Map.Entry<Integer, String> getLeader() {
        return rankedPlayers.firstEntry();
    }

    public Map.Entry<Integer, String> getLastPlace() {
        return rankedPlayers.lastEntry();
    }

    public Map<Integer, String> getPlayersInScoreRange(int maxScore, int minScore) {
        // через reverseOrder перший аргумент має бути більшим за другий
        return new TreeMap<>(rankedPlayers.subMap(maxScore, true, minScore, true));
    }

    public Map<String, Integer> getScoresSnapshot() {
        return new HashMap<>(playerScores);
    }
}

public class Task2LeaderboardSortedRegistry {
    public static void main(String[] args) {
        System.out.println("================ РЕЙТИНГОВА ТАБЛИЦЯ ГРАВЦІВ (HASHMAP + TREEMAP) ================");
        LeaderboardRegistry registry = new LeaderboardRegistry();

        System.out.println("[1. РЕЄСТРАЦІЯ 6 ГРАВЦІВ ТА ОНОВЛЕННЯ РАХУНКУ]:");
        registry.registerOrUpdatePlayer("CyberWolf", 1450);
        registry.registerOrUpdatePlayer("NovaStar", 2100);
        registry.registerOrUpdatePlayer("ByteNinja", 1820);
        registry.registerOrUpdatePlayer("PixelQueen", 2480);
        registry.registerOrUpdatePlayer("ShadowFox", 1290);
        registry.registerOrUpdatePlayer("IronByte", 1960);
        System.out.println("  Додано " + registry.size() + " гравців у HashMap (O(1)) та TreeMap з reverseOrder (O(log n)).");

        int oldScore = registry.getScore("ByteNinja");
        registry.registerOrUpdatePlayer("ByteNinja", oldScore + 400);
        String status = registry.hasScoreInRanking(oldScore) ? "залишився у TreeMap!" : "видалено з TreeMap";
        System.out.println("  ⬆️ Оновлено рахунок гравця 'ByteNinja': " + oldScore + " -> "
                + registry.getScore("ByteNinja") + " (старий ключ " + oldScore + " " + status + ")");

        System.out.println();
        System.out.println("[2. МИТТЄВИЙ ПОШУК БАЛІВ ЗА НІКНЕЙМОМ (HASHMAP, O(1))]:");
        System.out.println("  Бали гравця 'NovaStar':    " + registry.getScore("NovaStar"));
        System.out.println("  Бали гравця 'GhostPlayer': " + registry.getScore("GhostPlayer") + " (гравця не знайдено)");

        System.out.println();
        System.out.println("[3. ВІДСОРТОВАНИЙ РЕЙТИНГ ТА НАВІГАЦІЯ (TREEMAP, O(log n))]:");
        System.out.println("  Повний рейтинг за спаданням (" + registry.size() + " гравців):");
        registry.printTopPlayers(registry.size());
        Map.Entry<Integer, String> leader = registry.getLeader();
        Map.Entry<Integer, String> last = registry.getLastPlace();
        System.out.println("  🏆 Лідер турніру (firstEntry):    " + leader.getValue() + " (" + leader.getKey() + ")");
        System.out.println("  📉 Останнє місце (lastEntry):     " + last.getValue() + " (" + last.getKey() + ")");
        System.out.println("  🎯 ТОП-3 гравців:                 " + registry.getTopList(3));
        Map<Integer, String> range = registry.getPlayersInScoreRange(2300, 1800);
        System.out.println("  📊 Діапазон балів [2300 .. 1800] (subMap): " + range + " (" + range.size() + " гравці)");

        System.out.println();
        System.out.println("[4. ПЕРЕВІРКА NULL-КЛЮЧА В TREEMAP ТА ЗАХИСНОЇ КОПІЇ]:");
        NavigableMap<Integer, String> treeMap = new TreeMap<>(Collections.reverseOrder());
        treeMap.put(100, "Test");
        try {
            treeMap.put(null, "Test");
        } catch (NullPointerException e) {
            System.out.println("  ⚡ Спроба treeMap.put(null, \"Test\") перехоплена -> NullPointerException!");
        }

        System.out.println("  🛡️ Спроба злому через getScoresSnapshot().put(\"HACKER\", 99999)...");
        Map<String, Integer> snapshot = registry.getScoresSnapshot();
        snapshot.put("HACKER", 99999);
        System.out.println("  Чи з'явився 'HACKER' у реєстрі? getScore(\"HACKER\") = " + registry.getScore("HACKER")
                + " | Реальний розмір реєстру: " + registry.size() + " (Захисна копія працює!)");
        System.out.println("================================================================================");
    }
}
