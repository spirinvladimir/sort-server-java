# MergeSort Server

A minimal HTTP server (JDK only, no dependencies) that sorts a comma-separated list of integers.

**Live demo:** https://sort-server-java.onrender.com/mergesort?ints=3,1,2,6,8,4,7

## API

```
GET /mergesort?ints=3,1,2,4,5,1,6,8,9,0,7
-> 0,1,1,2,3,4,5,6,7,8,9
```

- One route: `/mergesort`, one parameter: `nums`.
- Each number is an optional `-` plus 1 to 9 digits, so it always fits in an `int`.
- The query is limited to 4,000 characters.
- Invalid input gets no HTTP response: the connection is simply closed.

## Build and run

```bash
javac MergeSort.java Server.java
java Server
```

The server binds to `127.0.0.1:8080`. For public access, put a reverse proxy (nginx or Caddy) in front of it.

```bash
curl "http://localhost:8080/mergesort?ints=3,1,2,4,5,1,6,8"
# 1,1,2,3,4,5,6,8
```

## How the sorting works

`MergeSort.sort(int[] a)` is a bottom-up, in-place merge sort that uses a single `int` as temporary storage:

1. Start with runs of width `w = 1`, then `2`, `4`, `8`, ...
2. For each pair of neighbouring runs, walk both. If the right element is smaller, save it in the temp variable, shift the rest of the left run one slot right, and drop the element into the gap.
3. Repeat until one run covers the whole array.

### Why the input is a power of 2

`MergeSort` is written for arrays whose length is a power of 2. Every run then has a full partner, so the loop needs no special handling for a shorter last block.

The server therefore splits each request:

```java
int p = Integer.highestOneBit(n);   // largest power of 2 <= n (11 -> 8)
```

- The first `p` numbers are copied into an array of length `p` and sorted with `MergeSort`.
- The remaining `n - p` numbers are inserted one by one into the sorted part.

Example with 11 numbers: the first 8 are merge sorted, then the last 3 are inserted individually.

### What the power of 2 does and does not buy

- It simplifies the algorithm: no partial blocks and no bounds clamping.
- It does **not** change the complexity. Merging in place by shifting costs up to O(n) per element, so the worst case is O(n²), like insertion sort. A merge sort that uses a second buffer array is O(n log n).
- The same applies to the leftover numbers: each insertion is O(n), and fewer than `p` numbers are left over.

The 4,000-character input cap keeps the worst case small enough to be harmless.

## CPU and threads

The handler is CPU-bound: it parses and sorts, with almost no blocking I/O.
Fixed pool, one thread per core. At most `cores` sorts run at once.

`Executors.newFixedThreadPool(n)` uses an unbounded queue, so under a flood requests pile up in memory. Use a bounded queue instead:

```java
int cores = Runtime.getRuntime().availableProcessors();
server.setExecutor(new ThreadPoolExecutor(
        cores, cores, 0L, TimeUnit.SECONDS,
        new ArrayBlockingQueue<>(100)));   // at most 100 waiting requests
```
