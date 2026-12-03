import java.util.*;

class Solution {
    public int[] sortItems(int n, int m, int[] group, List<List<Integer>> beforeItems) {
        // Give every ungrouped item its own unique group
        int groupCount = m;
        for (int i = 0; i < n; i++) {
            if (group[i] == -1) group[i] = groupCount++;
        }

        List<Integer>[] itemGraph = new ArrayList[n];
        List<Integer>[] groupGraph = new ArrayList[groupCount];
        for (int i = 0; i < n; i++) itemGraph[i] = new ArrayList<>();
        for (int i = 0; i < groupCount; i++) groupGraph[i] = new ArrayList<>();

        int[] itemIn = new int[n];
        int[] groupIn = new int[groupCount];

        // Build both graphs
        for (int i = 0; i < n; i++) {
            for (int b : beforeItems.get(i)) {
                itemGraph[b].add(i);
                itemIn[i]++;
                if (group[b] != group[i]) {
                    groupGraph[group[b]].add(group[i]);
                    groupIn[group[i]]++;
                }
            }
        }

        List<Integer> itemOrder = topoSort(itemGraph, itemIn, n);
        List<Integer> groupOrder = topoSort(groupGraph, groupIn, groupCount);

        // A cycle in either graph means no valid answer
        if (itemOrder.size() < n || groupOrder.size() < groupCount) {
            return new int[0];
        }

        // Bucket items by group, preserving item topological order
        List<Integer>[] groupItems = new ArrayList[groupCount];
        for (int i = 0; i < groupCount; i++) groupItems[i] = new ArrayList<>();
        for (int item : itemOrder) groupItems[group[item]].add(item);

        // Emit groups in group topological order
        int[] result = new int[n];
        int idx = 0;
        for (int g : groupOrder) {
            for (int item : groupItems[g]) result[idx++] = item;
        }
        return result;
    }

    private List<Integer> topoSort(List<Integer>[] graph, int[] indegree, int size) {
        Queue<Integer> queue = new ArrayDeque<>();
        for (int i = 0; i < size; i++) {
            if (indegree[i] == 0) queue.offer(i);
        }

        List<Integer> order = new ArrayList<>();
        while (!queue.isEmpty()) {
            int cur = queue.poll();
            order.add(cur);
            for (int next : graph[cur]) {
                if (--indegree[next] == 0) queue.offer(next);
            }
        }
        return order;
    }
}