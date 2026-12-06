# 410. Split Array Largest Sum

### 1. Progressive Evolution of Approaches
- **Core Problem**: Given an integer array `nums` ($0 \le \text{nums}[i] \le 10^6$) and an integer `k` ($1 \le k \le \min(50, N)$), split `nums` into **`k` non-empty contiguous subarrays** such that the **largest sum among those subarrays is minimized**.
- **Key Insight (Two Complementary Paradigms)**:
  1. **Binary Search on Answer (When `nums[i] >= 0`)**:
     - Instead of enumerating $\binom{N-1}{k-1}$ ways to place cuts, flip the question: *"Given a maximum allowed subarray sum `limit`, can we greedily split `nums` into `<= k` parts?"*
     - Because all elements are non-negative, feasibility is **monotonic** (`F F ... F | T T ... T`): if `limit` works, any larger cap also works. Binary search finds the leftmost `True`, and the tight upper bound `leastAverage + maxValue - 1` shrinks the search range from `total` down to `< maxValue`.
  2. **Partition Dynamic Programming (General Paradigm)**:
     - Peel off the **last subarray** `nums[p..i-1]` and reuse the precomputed best answer for splitting the front `p` elements into `j - 1` parts (`dp[j-1][p]`).
     - Slower than Binary Search on LC 410, **but still works when Binary Search breaks** (e.g., negative numbers destroy monotonicity, or non-additive per-subarray costs).
- **Comparison of the Implementations**:

| Implementation | Mechanism / Data Structure | Space / Overhead | Time Complexity | Key Limitation / Advantage |
| :--- | :--- | :---: | :--- | :--- |
| **`splitArray`** | Binary Search (`[L, L+M-1]`) + **Prefix Sum Binary Search Jump** (`averageCanHandlePrefix`) | $O(N)$ | $O(N + k \log N \log M)$ | Asymptotically fastest when $k \ll N / \log N$ (huge $N$, tiny $k$); allocates `int[N+1]` and has random-access jumps. |
| **`splitArray2`** | Binary Search (`[L, L+M-1]`) + **Linear Greedy Scan** (`averageCanHandle`) | **$O(1)$** | $O(N \log M)$ | **Best Practical / Interview Choice**: Zero heap allocation, sequential L1-cache scan, ~15 lines of clean greedy logic. |
| **`splitArray3`** | **2D Partition DP** (`int[k+1][n+1]` + `prefixSums`) | $O(k \cdot N)$ | $O(k \cdot N^2)$ | **General-purpose**: Does not require monotonicity; works even with negative elements (if non-negative prunes are removed). |
| *Bonus: 1D Rolling DP* | **1D Rolling Array DP** (`int[n+1]`, right-to-left `i` loop) | $O(N)$ | $O(k \cdot N^2)$ | Drops DP table memory from $O(k \cdot N)$ to $O(N)$ by overwriting row `j - 1` in reverse order. |

*(Here $N = \text{nums.length}$, $M = \max(\text{nums})$, and $S = \sum \text{nums}$.)*

---

### 2. Deep Dive into Each Approach

#### A. `splitArray`: Binary Search on Answer + Prefix Sum Jump
- **Tight Bounds Proof (`[leastAverage, min(total, leastAverage + maxValue - 1)]`)**:
  - Lower bound $L = \max\bigl(M,\ \lceil S / k \rceil\bigr)$: every split must hold at least the single largest element $M$ and at least the ceiling average $\lceil S / k \rceil$.
  - Upper bound $U = \min(S,\ L + M - 1)$: if capacity $X = L + M - 1$ ever required $\ge k + 1$ subarrays, every one of the first $k$ subarrays ended because the next element ($\le M$) overflowed it, meaning each of the first $k$ subarrays holds $\ge (X + 1) - M = L$. Together with the overflowing positive element ($\ge 1$) starting subarray $k + 1$, the total sum would be $\ge kL + 1 \ge S + 1$ — **contradiction**.
  - Thus $U$ is always feasible, shrinking the outer binary search from $O(\log S)$ down to **$O(\log M)$**.
- **Critical Zero-Value Trap (`0 <= nums[i]`)**:
  - Unlike LC 1011 (`weights[i] >= 1`), LC 410 allows **`0`**.
  - The ceiling shortcut `(total - 1) / k + 1` **breaks when `total == 0`**: Java integer division truncates toward zero, so `(-1) / 2 + 1 = 0 + 1 = 1`, giving `l = 1 > r = 0` and returning `1` instead of `0` on `[0, 0, 0], k = 2`!
  - Therefore, `if (total == 0) return 0;` is **required** (not an optional prune) whenever `(total - 1) / k + 1` is used. Alternatively, `(total + k - 1) / k` or `Math.ceilDiv(total, k)` (Java 18+) handles `total == 0` naturally.
- **Boundary Shortcut (`if (k == nums.length) return maxValue;`)**:
  - For `k == 1`, `leastAverage == upperLimit == total`, so `while (l < r)` already executes `0` times.
  - For `k == nums.length`, every element must be its own subarray, so the answer is immediately `maxValue` — skipping `O(log M)` unnecessary binary search probes over `[maxValue, 2 * maxValue - 1]`.
- **Inner Binary Search Refinements (`averageCanHandlePrefix`)**:
  1. **Early exits** before each inner search using `remaining = prefixSums[n] - prefixSums[cur]`:
     - `if (remaining <= averageValue) return true;` — remaining suffix fits in the current part; skips the last binary search completely.
     - `if (remaining > (long) (k - p) * averageValue) return false;` — impossible to fit the remainder into the remaining `k - p` parts.
  2. **Safe `l = cur + 1` starting bound**: Because `averageValue >= maxValue`, at least one element always fits; combined with `remaining <= averageValue` above (which returns `true` whenever `cur >= n - 1`), `cur + 1 < n` is guaranteed safe from out-of-bounds.
  3. **Overflow awareness**: `int target = prefixSums[cur] + averageValue` fits under LC 410's constraints ($\le 2 \times 10^9 < 2^{31}-1$), but comparing via subtraction (`prefixSums[mid] - prefixSums[cur] <= averageValue`) is completely overflow-proof for arbitrary `int` totals.
  4. **Lower Mid vs. Upper Mid Rule**:
     - Outer search sets `r = mid` / `l = mid + 1` $\rightarrow$ **lower mid**: `l + (r - l) / 2`.
     - Inner search sets `l = mid` / `r = mid - 1` $\rightarrow$ **upper mid**: `l + (r - l + 1) / 2` (prevents infinite loop when `r == l + 1`).

---

#### B. `splitArray2`: Binary Search + `O(n)` Linear Greedy Scan
- **Core Idea**: Keep the exact `[leastAverage, upperLimit]` bounds, and replace `prefixSums` + nested binary search with a single sequential pass (`averageCanHandle`).
- **Two Clean Details**:
  1. **Branch placement**: Check `if (turns > k) return false;` *inside* `if (cur > averageValue)` — `turns` only increments when starting a new part, so checking it on every element wastes branches.
  2. **Why `l` is guaranteed to be an actual subarray sum**:
     - Feasibility across `[L, U]` is monotonic (`F ... F | T ... T`), so the binary search lands on the smallest feasible cap `X`.
     - If no subarray in an optimal split summed to *exactly* `X`, every subarray would have sum `<= X - 1`, making `X - 1` feasible — contradicting minimality of `X`.
- **Approach 1 vs. Approach 2 Trade-Off**:
  - **Approach 1 (`O(k log n)` per check)** wins when $N$ is huge and $k$ is tiny (e.g., $N = 10^6, k = 5$: ~100 jumps vs. $10^6$ additions).
  - **Approach 2 (`O(n)` per check)** wins on general inputs and LC 410 ($N \le 1000, k \le 50$): `O(1)` space, zero allocation, sequential L1-cache scan.
  - **Interview strategy**: Write Approach 2 first for simplicity and `O(1)` space, then mention Approach 1 + tight upper bound `L + M - 1` as follow-up optimizations.

---

#### C. `splitArray3`: 2D Partition Dynamic Programming (First-Principles DP Guide)
- **Why Learn DP Here?**: Binary search on the answer relies on monotonicity (`nums[i] >= 0`). If negative numbers are allowed, adding elements can *decrease* a subarray sum, breaking greedy feasibility completely — **Partition DP still solves it**.
- **DP Vocabulary Cheat Sheet (`Map<State, Answer>` Mental Model)**:
  Think of `dp[j][i] = 18` like a lookup table `Map<State, Answer>`:

| DP Term | Plain-English Meaning | In LC 410 |
| :--- | :--- | :--- |
| **State** | Your current *position/status* — the **key** of the table. | `(j, i)` = "`j` parts covering the first `i` elements (`nums[0..i-1]`)". |
| **DP Value** | The **best answer** stored *for* that state. | Smallest possible largest subarray sum at `(j, i)`. |
| **Base Case** | Starting cells known immediately without looking up other cells. | Row 1: `dp[1][i] = prefixSums[i]` (1 part = whole prefix). |
| **Transition** | The rule/formula stepping from smaller states to the current state. | `dp[j][i] = min over p of max(dp[j-1][p], prefixSums[i] - prefixSums[p])` |
| **Tabulation** | Bottom-up loops filling the table from row `1` to row `k`. | `splitArray3` (`for j`, `for i`, `for p`). |
| **Memoization** | Top-down recursion from `(k, n)` caching results in `memo[j][i]`. | Equivalent recurrence solved recursively. |

- **The 3-Question DP Design Habit (Reusable on Any DP Problem)**:
  1. **State axes**: *"If I solved this recursively, what parameters change?"* $\rightarrow$ elements covered (`i`) and parts used (`j`) $\rightarrow$ `dp[j][i]`.
  2. **Transition (avoid missing implicit choices)**: *"What is the VERY LAST decision, and what are ALL legal options for it?"* $\rightarrow$ *"Where does the last subarray start?"* $\rightarrow$ every `p` in `[j - 1, i - 1]`.
  3. **Sanity-check on paper**: Hand-trace a 4–5 element table to catch missing cut options before coding.

- **The "Implicit Multi-Element Last Part" Pitfall (Hand-Trace on `[7, 2, 5, 10, 8]`)**:
  ```text
  nums = [7, 2, 5, 10, 8],  prefixSums = [0, 7, 9, 14, 24, 32]

              i=1    i=2     i=3      i=4        i=5
              [7]   [7,2]  [7,2,5] [7,2,5,10] [7,2,5,10,8]
  part 1:      7      9      14       24         32     <- base case (prefixSums)
  part 2:      x      7       7*      14         18*    <- uses row 1
  part 3:      x      x       7       10         14     <- uses row 2
  part 4:      x      x       x       10         10     <- uses row 3
  part 5:      x      x       x        x         10     <- uses row 4
  ```
  - Why `dp[2][3] = 7` and `dp[2][5] = 18` are the key teaching cells (`*`):
    - If you only peel off a **length-1** last part (`p = i - 1`), you get `[7,2]|[5] -> 9` for `dp[2][3]` and `[7,2,5,10]|[8] -> 24` for `dp[2][5]`.
    - Trying **all** valid `p` discovers `[7]|[2,5] -> max(7, 7) = 7` and `[7,2,5]|[10,8] -> max(14, 18) = 18`.
  - Because `i` starts at `j` and `p` starts at `j - 1`, `dp[j - 1][p]` never touches an impossible `x` cell — using a local `int best = Integer.MAX_VALUE;` inside the `i` loop avoids pre-filling the 2D table with `Arrays.fill`.

- **Negative-Number Caveat on Prunes**:
  - The DP recurrence itself works on negative arrays, **but** the two early prunes assume `nums[i] >= 0`:
    - `if (total == 0) return 0;` fails on `[-5, 5], k = 2` (total is `0`, true answer is `5`).
    - `int maxValue = 0;` fails on `[-5, -2], k = 2` (`maxValue` should start at `Integer.MIN_VALUE`).
  - Under LC 410 (`nums[i] >= 0`), both prunes are safe; to support negatives, simply remove `total == 0` and initialize `maxValue = Integer.MIN_VALUE`.

---

#### D. Bonus Optimizations: 1D Rolling Array DP & Early-Break Pruning
1. **1D Rolling Array (`O(n)` Space instead of `O(k * n)`)**:
   - Notice row `j` **only reads row `j - 1` at indices `p < i`**.
   - If we store only one `int[] dp = new int[n + 1]` (initialized to row 1: `dp[i] = prefixSums[i]`) and loop `i` **backwards from `n` down to `j`**, every `dp[p]` (`p < i`) has **not been overwritten yet** and still holds row `j - 1`'s value (the exact same right-to-left trick as 0/1 Knapsack!):
   ```java
   int[] dp = Arrays.copyOf(prefixSums, n + 1); // row 1 base case
   for (int j = 2; j <= k; j++) {
       for (int i = n; i >= j; i--) {           // reverse order preserves dp[p] (p < i) from row j - 1!
           int best = Integer.MAX_VALUE;
           for (int p = i - 1; p >= j - 1; p--) {
               int lastPart = prefixSums[i] - prefixSums[p];
               if (lastPart >= best) break;     // optional prune (only when nums[i] >= 0)
               best = Math.min(best, Math.max(dp[p], lastPart));
           }
           dp[i] = best;
       }
   }
   return dp[n];
   ```
2. **V-Shaped Monotonicity (`O(k * n)` DP conceptually)**:
   - When `nums[i] >= 0`, as `p` decreases from `i - 1` down to `j - 1`, `lastPart` only grows — once `lastPart >= best`, no smaller `p` can improve `best`, so `break` exits the inner loop early.
   - More generally, as `p` increases, `dp[j-1][p]` is non-decreasing while `prefix[i] - prefix[p]` is non-increasing — their `max` forms a V-shape whose optimal split index `p*(i)` moves monotonically right as `i` grows, enabling `O(k * n)` DP via a moving pointer (or `O(k * n log n)` via Divide & Conquer DP).

---

### 3. Java vs. C# Mapping

| Concept | Java | C# (.NET) | Notes |
| :--- | :--- | :--- | :--- |
| **2D DP Table** | `int[][] dp = new int[k + 1][n + 1];` | `int[,] dp = new int[k + 1, n + 1];` or `int[][]` | Java's `int[][]` is always a jagged array (array of row arrays); C# `int[,]` is a single contiguous rectangular block (better cache locality, slightly slower bounds check on older JITs). |
| **Ceiling Division (Non-Negative Safe)** | `Math.ceilDiv(total, k)` *(Java 18+)* or `(total + k - 1) / k` | `(total + k - 1) / k` | Avoid `(total - 1) / k + 1` when `total` can be `0`: **both** Java and C# truncate `-1 / 2` toward zero (`0`), not `-1`! |
| **Sentinel Infinity** | `Integer.MAX_VALUE` / `Integer.MIN_VALUE` | `int.MaxValue` / `int.MinValue` | Safe inside `Math.min` / `Math.max`; never add to `MAX_VALUE` directly or it wraps negative. |
| **Copy / Fill Array** | `Arrays.copyOf(prefix, n + 1)` / `Arrays.fill(arr, val)` | `prefix.ToArray()` / `Array.Fill(arr, val)` | Used for 1D rolling array base-case initialization and stress-test setup. |
| **Shared Test Delegate** | `@FunctionalInterface interface SplitArraySolver { int splitArray(int[] nums, int k); }` | `Func<int[], int, int>` | C# has built-in generic `Func<...>` delegates without needing a named interface. |

---

### 4. Real-World Implementation & Use Cases
- **How Production Code Uses the Output**:
  1. Call `limit = splitArray2(chunkWeights, workers)` to find the minimum bottleneck cap (e.g., `18s` for video chunks `[7s, 2s, 5s, 10s, 8s]` across `2` workers).
  2. Run **one final greedy pass** with `limit` to emit the actual partition cut indices (`Worker 1: [7, 2, 5] = 14s`, `Worker 2: [10, 8] = 18s`) so the job finishes in `18s` instead of `24s`.

1. **Parallel Video Transcoding / Painter's Partition**:
   - Assigning sequential video GOP (Group of Pictures) segments, contiguous book chapters, or ordered log files across `k` parallel workers. Because all workers run simultaneously, total wall-clock latency (makespan) equals the **slowest worker** (largest sum), and contiguity keeps output segments in order for clean reassembly.
2. **Database Range-Partition / Shard Rebalancing**:
   - Splitting an ordered table of contiguous primary-key ranges (`nums[i]` = disk GB or QPS of key-range `i`) across `k` database shards. Contiguity preserves fast `WHERE id BETWEEN a AND b` range scans on a single shard, while minimizing the maximum shard sum prevents hot-shard bottlenecks.
3. **CI Test-Suite Sharding & Non-Linear Cost Partitioning**:
   - Splitting ordered integration test suites or ML pipeline stages across `k` runners. Binary Search on Answer handles additive durations in microseconds; when switching/setup costs or negative offsets make costs non-monotonic, **Partition DP (`splitArray3`)** is the production fallback.

---

### 5. Complexity
Let $N = \text{nums.length}$, $k = \text{parts}$, $M = \max(\text{nums})$, and $S = \sum \text{nums}$.

- **Time Complexity**:
  - **`splitArray` (Approach 1 — Prefix Sum + Binary Search Jump)**: **$O(N + k \log N \log M)$** — $O(N)$ once to build `prefixSums`, followed by at most $\lceil \log_2 M \rceil$ outer binary search steps (since `r - l < M`), each running at most $k$ inner binary searches of $O(\log N)$.
  - **`splitArray2` (Approach 2 — Linear Greedy Scan)**: **$O(N \log M)$** — $O(N)$ to find `total` and `maxValue`, followed by at most $\lceil \log_2 M \rceil$ probes ($\le 20$ for $M \le 10^6$), each scanning at most $N$ elements with early exit.
  - **`splitArray3` (Approach 3 — 2D Partition DP)** & **1D Rolling DP**: **$O(k \cdot N^2)$** — easily remembered via the **universal DP complexity formula**:
    $$\text{DP Time} = (\text{number of states}) \times (\text{work per state}) = (k \cdot N) \times O(N) = O(k \cdot N^2)$$
    More precisely, each fixed row `j` runs $1 + 2 + \dots + N \approx \frac{1}{2} N^2$ inner `p` iterations across $k - 1$ rows ($\approx \frac{1}{2} k N^2 \le 2.5 \times 10^7$ ops for $N = 1000, k = 50$).
- **Space Complexity**:
  - **`splitArray`**: **$O(N)$** auxiliary space for `int[N + 1] prefixSums`.
  - **`splitArray2`**: **$O(1)$** auxiliary space — purely scalar primitives (`maxValue`, `total`, `l`, `r`, `turns`, `cur`).
  - **`splitArray3`**: **$O(k \cdot N)$** auxiliary space for `int[k + 1][N + 1] dp` plus $O(N)$ for `prefixSums`.
  - **1D Rolling DP (Bonus)**: **$O(N)$** auxiliary space (`int[N + 1] dp` + `int[N + 1] prefixSums`).
