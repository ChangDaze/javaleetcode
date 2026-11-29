# 1011. Capacity To Ship Packages Within D Days

### 1. Progressive Evolution of Approaches
- **Core Problem**: Given an array `weights` of packages on a conveyor belt (which **must be shipped in order** and **cannot be split**) and an integer `days`, return the **minimum ship weight capacity** required to ship all packages within `days` days.
- **Key Insight (Binary Search on Answer — Monotonic Feasibility)**:
  - Trying every possible capacity linearly from $\max(\text{weights})$ to $\sum \text{weights}$ takes $O(N \cdot S)$ time (where $S = \sum \text{weights} \le 2.5 \times 10^7$), which times out.
  - Notice the **monotonicity** of the predicate `canShip(capacity)`:
    ```text
    capacity:  10  11  12  13  14 | 15  16  17  ...  55
    feasible:   F   F   F   F   F |  T   T   T  ...   T
                                    ^
                           minimum valid capacity (leftmost True)
    ```
  - If capacity $C$ can ship all packages within `days`, every capacity $C' > C$ can too. If $C$ fails, every $C' < C$ also fails. Therefore, we can **binary search the answer space** to find the leftmost feasible capacity!
  - *(Note: This problem is structurally identical to **LC 410. Split Array Largest Sum**. Dynamic Programming solves it in $O(N^2 \cdot D)$ naive or $O(N \cdot D)$ optimized, which is strictly slower than Binary Search on Answer here.)*
- **Comparison of the Implementations**:

| Implementation | Mechanism / Technique | Space / Overhead | Time Complexity | Key Limitation / Advantage |
| :--- | :--- | :---: | :--- | :--- |
| **`shipWithinDays`** | Binary Search on `[maxWeight, totalWeight]` + full-scan `getShipDays` | $O(1)$ | $O(N \log S)$ | Clean, bug-free baseline; scans the entire `weights` array even after `days` is already exceeded, and searches a wide range up to `totalWeight`. |
| **`shipWithinDays2`** | **Tighter Bounds** (`[max(maxW, ceilAvg), min(total, ceilAvg + maxW - 1)]`) + **Early-Exit `canShip`** | $O(1)$ | $O(N \log(\max W))$ | **Best Practical Choice**: Early-exits as soon as `useDays > days`, shrinks search width from $\le 2.5 \times 10^7$ ($\approx 25$ steps) to $< 500$ ($\le 9$ steps), and stays sequential & CPU-cache-friendly. |
| **`shipWithinDays3`** | **Prefix Sum + Binary Search Jump** (`canShipWithPrefix`) | $O(N)$ | $O(N + D \log N \log(\max W))$ | **Wins when $D \ll N$** (e.g., $N = 50{,}000, D = 5$: 80 steps vs. 50,000); **loses when $D \approx N$**, allocates `int[N + 1]`, and has worse cache locality. |

---

### 2. Deep Dive into Each Approach

#### A. `shipWithinDays`: Basic Binary Search on Answer (Clean Baseline)
- **Idea**:
  1. Compute the minimum possible capacity `smallest = max(weights)` (must fit the heaviest single package) and maximum possible capacity `highest = sum(weights)` (ship everything in 1 day).
  2. Binary search `[l, r]` using the closed-interval leftmost-`True` template:
     - `mid = l + (r - l) / 2` (floor / lower mid, safe from integer overflow)
     - If `getShipDays(weights, mid) <= days` $\rightarrow$ `mid` is feasible, try smaller: `r = mid`
     - Else $\rightarrow$ `mid` is too small, must increase: `l = mid + 1`
  3. Loop terminates when `l == r`, which is the exact minimum feasible capacity.
- **Clean Greedy Simulation (`getShipDays`)**:
  - Starting with `days = 1` and resetting `sum = weight` whenever `sum + weight > capacity` avoids messy post-loop remainder checks.
- **Two Small Inefficiencies**:
  1. `getShipDays` scans all $N$ packages even if `days` is exceeded on package #5.
  2. The search range `[maxWeight, totalWeight]` can be up to $25{,}000{,}000$ wide ($\approx 25$ probes).

---

#### B. `shipWithinDays2`: Tighter Mathematical Bounds + Early-Exit `canShip`
1. **Early-Exit Predicate (`canShip`)**:
   - We don't care whether an infeasible capacity needs `days + 1` days or `10,000` days — return `false` the instant `++useDays > days`.
2. **Trivial Boundary Shortcuts**:
   - `if (days >= weights.length) return maxWeight;` skips binary search immediately when 1 package fits per day.
   - `days == 1` needs no explicit shortcut because `leastAverage == totalWeight`, so `l == r == totalWeight` and the `while (l < r)` loop exits immediately.
3. **Why `Math.max(leastAverage, maxWeight)` Alone Is NOT the Answer**:
   - By the pigeonhole principle, at least one day must carry at least the ceiling average:
     $$\text{leastAverage} = \left\lceil \frac{\text{totalWeight}}{\text{days}} \right\rceil = \frac{\text{totalWeight} - 1}{\text{days}} + 1$$
   - However, because **packages cannot be split in half**, ships end up with **wasted empty space**:
     - Counterexample: `weights = [10, 10, 10]`, `days = 2` $\rightarrow$ `leastAverage = 15`, `maxWeight = 10`.
     - Capacity `15` loads `[10]` (5 wasted), `[10]` (5 wasted), `[10]` $\rightarrow$ **3 days (fails!)**. Real answer is **`20`** (`[10, 10]` and `[10]`).
4. **Visual Proof of the Tighter Upper Bound (`r = Math.min(totalWeight, leastAverage + maxWeight - 1)`)**:
   - Split a ship of capacity $C = \text{leastAverage} + (\text{maxWeight} - 1)$ into two zones:
     ```text
     |<------ leastAverage ------>|<--- maxWeight - 1 --->|
     |       MUST-FILL ZONE       |      BUFFER ZONE      |
     ```
   - Can a ship ever stop early **before** filling the `MUST-FILL ZONE` (`load < leastAverage`)?
     ```text
     If load < leastAverage:
     [########| >= 1 empty |      maxWeight - 1      ]
               <---- total empty >= maxWeight ------>
               Next package (<= maxWeight) MUST FIT! Cannot stop here!
     ```
   - Therefore, **every day that stops early** because the next package didn't fit must have already carried **at least `leastAverage`**:
     ```text
     When a day stops early:
     [########|############|###|  empty < maxWeight  ]
      <--- load >= leastAverage --->
     ```
   - If capacity $C$ somehow needed `days + 1` days, the first `days` days would already carry $\ge \text{days} \times \text{leastAverage} \ge \text{totalWeight}$, leaving at least 1 positive package on day `days + 1` — **contradiction**!
   - Thus $C$ is 100% guaranteed to finish within `days`, shrinking the search width `r - l` to strictly `< maxWeight` ($\le 500 \rightarrow$ at most $\lceil \log_2 500 \rceil = 9$ iterations!).
5. **Subtle Nuance on Optimal Day Count**:
   - The optimal capacity finds the minimum capacity with **`usedDays <= days`** — it does **not** always use *exactly* `days` days!
   - Example: `weights = [1, 1, 10]`, `days = 3` $\rightarrow$ minimum capacity is `10`, which ships `[1, 1]` on Day 1 and `[10]` on Day 2 (**only 2 days**).
6. **Practical Interview Takeaway**:
   - In a timed interview, **early-exit `canShip` + `[maxWeight, totalWeight]`** (or `l = Math.max(maxWeight, leastAverage)` with `r = totalWeight`) is already 100% optimal and bug-proof. Treat `r = leastAverage + maxWeight - 1` as a nice bonus optimization rather than something to risk an off-by-one bug over.

---

#### C. `shipWithinDays3`: Prefix Sum + Binary Search Jump (`canShipWithPrefix`)
- **Mental Model (Highway Mile Markers)**:
  - Because all `weights[i] >= 1`, the prefix sum array `prefix` (length $N + 1$, with `prefix[0] = 0`) is **strictly ascending** — like mile markers along a highway, where `capacity` is your car's daily gas range.
  - Starting at stop `cur` (mile `prefix[cur]`), the farthest mile reachable today is `target = prefix[cur] + capacity`.
  - Instead of stepping package-by-package, **binary search `prefix[cur..n]`** to jump straight to the rightmost stop with `prefix[idx] <= target`.
- **Step-by-Step Trace (`weights = [3, 2, 2, 4, 1, 4]`, `days = 3`, `capacity = 6`)**:
  ```text
  Stop:   0   1   2   3    4    5    6 (Finish)
  prefix:[0,  3,  5,  7,  11,  12,  16]
  ```
  - **Day 1** (`cur = 0`, mile `0`): `target = 0 + 6 = 6` $\rightarrow$ rightmost `<= 6` is `prefix[2] = 5` $\rightarrow$ jump `cur = 2` (`[3, 2]`).
  - **Day 2** (`cur = 2`, mile `5`): `target = 5 + 6 = 11` $\rightarrow$ rightmost `<= 11` is `prefix[4] = 11` $\rightarrow$ jump `cur = 4` (`[2, 4]`).
  - **Day 3** (`cur = 4`, mile `11`): `target = 11 + 6 = 17` $\rightarrow$ rightmost `<= 17` is `prefix[6] = 16` $\rightarrow$ jump `cur = 6 == n` $\rightarrow$ return `true`!
- **Lower Mid vs. Upper Mid — The 2-Line Binary Search Rule**:
  - When only 2 elements remain (e.g., `l = 4, r = 5`), integer division rounds down to `4` (picks `l`) unless we add `+ 1` to round up to `5` (picks `r`):
    - **Code has `r = mid` (and `l = mid + 1`)** $\rightarrow$ use **lower mid**: `l + (r - l) / 2` *(outer binary search: find leftmost feasible capacity)*.
    - **Code has `l = mid` (and `r = mid - 1`)** $\rightarrow$ use **upper mid**: `l + (r - l + 1) / 2` *(inner binary search: find rightmost reachable stop)*.
  - Without `+ 1` on `l = mid`, when `l = 4, r = 5` and `prefix[4] <= target`, `mid` is `4` and `l = mid` leaves `[4, 5]` unchanged $\rightarrow$ **infinite loop!**
- **Honest Trade-Off (`N = 50,000`, $\log_2 N \approx 16$)**:

| Scenario | Approach 2 (`canShip`: $\le N$) | Approach 3 (`canShipWithPrefix`: $\le D \log_2 N$) | Winner |
| :--- | :---: | :---: | :--- |
| **`days = 5`** ($D \ll N$) | `50,000` steps | `5 × 16 = 80` steps | **Approach 3** (~600× fewer steps) |
| **`days = 25,000`** ($D \approx N/2$) | `50,000` steps | `25,000 × 16 = 400,000` steps | **Approach 2** (~8× fewer steps + cache locality) |

- **Micro-Optimization Note**:
  - `(l + r) >>> 1` (unsigned right shift) is a single-instruction overflow-safe midpoint alternative to `l + (r - l) / 2`.
  - In production/competitive setups, an **adaptive hybrid** can check `if (days * 16 < n)` to pick `canShipWithPrefix` and fall back to linear `canShip` otherwise.

---

### 3. Java vs. C# Mapping

| Concept | Java | C# (.NET) | Notes |
| :--- | :--- | :--- | :--- |
| **Method Naming Convention** | `camelCase` (`getShipDays`, `canShip`) | `PascalCase` (`GetShipDays`, `CanShip`) | Easy habit to carry over when switching from C# to Java. |
| **Ceiling Integer Division** | `(totalWeight - 1) / days + 1` | `(totalWeight - 1) / days + 1` | Safe for all positive `totalWeight >= 1` without risking `(totalWeight + days - 1)` overflow. |
| **Overflow-Safe Midpoint** | `l + (r - l) / 2` or `(l + r) >>> 1` | `l + (r - l) / 2` or `(l + r) >>> 1` | Java always had `>>>`; C# added `>>>` in **C# 11 (.NET 7)**. |
| **Built-in Subrange Binary Search** | `Arrays.binarySearch(prefix, fromIdx, toIdx, target)` | `Array.BinarySearch(prefix, startIdx, length, target)` or `prefix.AsSpan(start, len).BinarySearch(target)` | **Gotcha**: Java's 3rd arg is an **exclusive end index**; C#'s 3rd arg is a **count (`length`)**. When not found, both return `~insertionPoint` (bitwise complement). |
| **Shared Multi-Method Test Delegate** | `@FunctionalInterface interface ShipCapacitySolver { int shipWithinDays(int[] weights, int days); }` | `Func<int[], int, int>` | C# provides built-in generic `Func<...>` delegates without declaring a custom interface. |

---

### 4. Real-World Implementation & Use Cases
1. **Distributed Batch / MapReduce & Spark Partition Balancing**:
   - Splitting an ordered sequence of data chunks or log files of varying byte sizes across $D$ workers while preserving contiguous key-range ordering. Minimizing the maximum load assigned to any worker directly minimizes tail latency (the "straggler" bottleneck) using this exact binary search on answer.
2. **Sequential Media / WAL Chunking & Upload Provisioning**:
   - Uploading ordered video segments, database Write-Ahead Log (WAL) entries, or IoT telemetry batches across $D$ fixed network windows where individual frames/records cannot be split across batches—determining the minimum per-window buffer/bandwidth capacity needed to meet an SLA.
3. **Logistics & Assembly-Line Workstation Balancing**:
   - Assigning ordered assembly tasks with varying durations across $D$ sequential workstations (or ordered freight pallets onto $D$ consecutive delivery trucks) to minimize the maximum cycle time (takt time) / required truck capacity.

---

### 5. Complexity
Let $N = \text{weights.length}$, $D = \text{days}$, $W_{\max} = \max(\text{weights})$, and $S = \sum \text{weights} - W_{\max}$.

- **Time Complexity**:
  - **`shipWithinDays` (Approach 1)**: **$O(N \log S)$** — outer binary search runs $\lceil \log_2(S + 1) \rceil$ iterations (up to $\approx 25$ under LeetCode constraints), and `getShipDays` scans all $N$ elements each time.
  - **`shipWithinDays2` (Approach 2)**: **$O(N \log W_{\max})$** — tighter upper bound `leastAverage + maxWeight - 1` guarantees `r - l < maxWeight`, cutting binary search to $\le \lceil \log_2 W_{\max} \rceil$ iterations ($\le 9$ steps for $W_{\max} \le 500$), plus early exit in `canShip`.
  - **`shipWithinDays3` (Approach 3)**: **$O(N + D \log N \log W_{\max})$** — $O(N)$ once to build `prefix`, followed by $\le \log_2 W_{\max}$ outer probes, each performing at most $D$ binary searches of cost $O(\log N)$. Faster than Approach 2 when $D \log N < N$, slower otherwise.
- **Space Complexity**:
  - **`shipWithinDays` & `shipWithinDays2`**: **$O(1)$** auxiliary space — purely primitive scalar variables (`l`, `r`, `mid`, `sum`, `useDays`).
  - **`shipWithinDays3`**: **$O(N)$** auxiliary space — allocates `int[] prefix = new int[n + 1]`.
