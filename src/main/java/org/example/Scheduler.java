package org.example;

import java.util.*;

public class Scheduler {
    static class Proc {
        String id;
        int burst, arrival;
        Proc(String id, int burst, int arrival) { this.id = id; this.burst = burst; this.arrival = arrival; }
    }
    static class Result {
        String id; int waiting; int tat;
        Result(String id, int waiting, int tat) { this.id = id; this.waiting = waiting; this.tat = tat; }
    }

    public static void main(String[] args) {
        List<Proc> procs = List.of(
                new Proc("P1", 2, 0),
                new Proc("P2", 1, 0),
                new Proc("P3", 8, 0),
                new Proc("P4", 4, 0),
                new Proc("P5", 5, 0)
        );

        System.out.println("----------------- FCFS -----------------");
        print(runFCFS(procs));

        System.out.println("\n----------------- SJF (non-preemptive) -----------------");
        print(runSJF(procs));
    }

    // FCFS: sort by arrival, then stable by input order
    static List<Result> runFCFS(List<Proc> in) {
        List<Proc> procs = new ArrayList<>(in);
        procs.sort(Comparator.comparingInt(p -> p.arrival));
        int time = 0;
        List<Result> out = new ArrayList<>();
        for (Proc p : procs) {
            if (time < p.arrival) time = p.arrival;
            int start = time;
            int finish = start + p.burst;
            int tat = finish - p.arrival;
            int wt  = tat - p.burst;
            out.add(new Result(p.id, wt, tat));
            time = finish;
        }
        out.sort(Comparator.comparing(r -> r.id)); // print by ID
        return out;
    }

    // SJF (non-preemptive): at each step pick available proc with smallest burst; tie-break by arrival then ID
    static List<Result> runSJF(List<Proc> in) {
        List<Proc> all = new ArrayList<>(in);
        all.sort(Comparator.comparingInt(p -> p.arrival)); // ensure deterministic
        int n = all.size(), done = 0, time = 0;
        boolean[] finished = new boolean[n];
        Map<String, Result> map = new HashMap<>();

        while (done < n) {
            // find available shortest job
            Proc best = null; int bestIdx = -1;
            for (int i = 0; i < n; i++) {
                Proc p = all.get(i);
                if (!finished[i] && p.arrival <= time) {
                    if (best == null || p.burst < best.burst
                            || (p.burst == best.burst && (p.arrival < best.arrival
                            || (p.arrival == best.arrival && p.id.compareTo(best.id) < 0)))) {
                        best = p; bestIdx = i;
                    }
                }
            }
            if (best == null) { // idle until next arrival
                int nextArrival = Integer.MAX_VALUE;
                for (int i = 0; i < n; i++) if (!finished[i]) nextArrival = Math.min(nextArrival, all.get(i).arrival);
                time = nextArrival;
                continue;
            }
            int start = time;
            int finish = start + best.burst;
            int tat = finish - best.arrival;
            int wt  = tat - best.burst;
            map.put(best.id, new Result(best.id, wt, tat));
            time = finish;
            finished[bestIdx] = true; done++;
        }
        List<Result> out = new ArrayList<>(map.values());
        out.sort(Comparator.comparing(r -> r.id)); // print by ID
        return out;
    }

    static void print(List<Result> results) {
        System.out.println("Process ID | Waiting Time | Turnaround Time");
        int totalW = 0, totalT = 0;
        for (Result r : results) {
            System.out.printf("   %-5s    |     %-10d|      %-12d%n", r.id, r.waiting, r.tat);
            totalW += r.waiting; totalT += r.tat;
        }
        System.out.printf("Average WT: %.2f%n", totalW / (double)results.size());
        System.out.printf("Average TAT: %.2f%n", totalT / (double)results.size());
    }
}
