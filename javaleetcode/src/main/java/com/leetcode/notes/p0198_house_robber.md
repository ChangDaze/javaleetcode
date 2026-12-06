# 198. House Robber

### 1. Progressive Evolution of Approaches
- **Core Problem**: Given `nums` ($1 \le N \le 100$, $0 \le \text{nums}[i] \le 400$) where `nums[i]` is the money in house `i`, return the **maximum sum you can take without robbing two adjacent houses**.
- **Key Insight**:
  - Brute force tries every non-adjacent subset — the count of such subsets grows like Fibonacci ($\approx 1.618^N$), so it is exponential.
  - Greedy "take every other house" (even indices vs. odd indices) is **wrong**: on `[2, 1, 1, 2]` the optimum (`2 + 2 = 4`) skips **two** houses in a row.
  - For house `i` there are only two choices, and each reuses an already-solved prefix:
    - **Skip house `i`** → best answer for houses `0..i-1`.
    - **Rob house `i`** → `nums[i]` + best answer for houses `0..i-2` (house `i-1` must be skipped).
  - Recurrence: $dp[i] = \max(dp[i-1],\ dp[i-2] + nums[i])$ — the same shape as Fibonacci, so only the last two values matter.
- **Comparison of the Implementations**:

| Implementation | Mechanism / Data Structure | Space / Overhead | Time Complexity | Key Limitation / Advantage |
| :--- | :--- | :---: | :--- | :--- |
| **`rob`** | `int[N]` DP, `dp[i]` = best for houses `0..i`; `i == 0` / `i == 1` special-cased **inside** the loop | $O(N)$ | $O(N)$ | Direct translation of the recurrence, but two base-case branches checked every iteration; crashes on empty input. |
| **`rob2`** | `int[N + 1]` DP with **dummy head**, `dp[i]` = best for the **first `i` houses** (`0..i-1`) | $O(N)$ | $O(N)$ | Offset indexing makes `dp[0] = 0` a natural "no houses" base case → only one seed (`dp[1] = nums[0]`), branch-free loop. |
| **`rob3`** | **Rolling variables** `prev2`, `prev1` (`dp[i-2]`, `dp[i-1]`) | **$O(1)$** | $O(N)$ | **Best interview / production choice**: zero allocation, no special cases, returns `0` on empty input. Loses the full DP table (cannot reconstruct *which* houses without extra state). |
| *Bonus: rob/skip states* | `rob = skip + x; skip = max(oldRob, skip)` | $O(1)$ | $O(N)$ | Same math as `rob3`, but states encode "did I rob the current house?" — the mental model that generalizes to House Robber III (LC 337, tree DP). |

*(Here $N = \text{nums.length}$.)*

---

### 2. Deep Dive into Each Approach

#### A. `rob`: Straightforward `dp[i]` over houses `0..i`
- **State definition matters — and the comment must match the code**:
  - The first draft commented `dp` as "best for houses `0 ~ i-1`", but the code seeds `dp[0] = nums[0]` and returns `dp[n - 1]` — that is "best for houses **`0 ~ i`**". An off-by-one in the *definition* is the root of most DP index bugs, so write the definition first and make every seed / transition / return follow it.
- **Base cases in the loop**:
  ```java
  if (i == 0) { dp[i] = nums[0]; continue; }
  else if (i == 1) { dp[i] = Math.max(nums[0], nums[1]); continue; }
  ```
  - Correct, but both checks run on all `N` iterations, and the `else` is redundant after `continue`.
  - Cleaner: seed `dp[0]` (and `dp[1]` if `n > 1`) **before** the loop and start at `i = 2`.
- **Empty input**: `dp[nums.length - 1]` → `dp[-1]` throws `ArrayIndexOutOfBoundsException`. LC guarantees `N >= 1`, so it's acceptable here but worth knowing.

#### B. `rob2`: Offset DP with a Dummy Head (`int[n + 1]`)
- **New definition**: `dp[i]` = best total from the **first `i` houses** (`nums[0..i-1]`).
  ```
  index :  dp[0]  dp[1]    dp[2]    ...  dp[n]
  means :  none   nums[0]  nums[0..1]    all houses   ← answer
  ```
- `dp[0] = 0` ("rob nothing from zero houses") is free from Java's zero-initialized arrays, so the old `i == 1` special case (`max(nums[0], nums[1])`) is just the general transition:
  $dp[2] = \max(dp[1],\ dp[0] + nums[1]) = \max(nums[0],\ nums[1])$.
- **Index shift to remember**: `dp[i]` pairs with `nums[i - 1]`:
  ```java
  dp[i] = Math.max(dp[i - 1], dp[i - 2] + nums[i - 1]);
  ```
- This **dummy-head / sentinel** trick is the DP analogue of a dummy node in linked lists — it appears everywhere (prefix sums `int[n+1]`, LCS / edit distance `dp[m+1][n+1]`, knapsack).
- **Comment gotcha**: the copied comment "`dp[nums.length - 1]` would throw on empty" no longer applies — `rob2` returns `dp[n]`; on empty input it actually fails earlier at `dp[1] = nums[0]`.

#### C. `rob3`: Rolling Two Variables (`O(1)` Space)
- The transition only reads `dp[i-1]` and `dp[i-2]`, so the array is unnecessary:
  ```java
  int prev2 = 0, prev1 = 0;          // dp[i-2], dp[i-1]
  for (int num : nums) {
      int cur = Math.max(prev1, prev2 + num);
      prev2 = prev1;                 // slide window forward
      prev1 = cur;
  }
  return prev1;
  ```
- Starting both at `0` mirrors `rob2`'s dummy head — no seeds, no branches, and an empty array returns `0` naturally.
- **Trace on `[2, 7, 9, 3, 1]`**:

  | num | prev2 (before) | prev1 (before) | cur = max(prev1, prev2 + num) |
  | :-: | :-: | :-: | :-: |
  | 2 | 0 | 0 | max(0, 2) = **2** |
  | 7 | 0 | 2 | max(2, 7) = **7** |
  | 9 | 2 | 7 | max(7, 11) = **11** |
  | 3 | 7 | 11 | max(11, 10) = **11** |
  | 1 | 11 | 11 | max(11, 12) = **12** ✅ |

- **Order of the rolling update matters**: `prev2 = prev1` must happen *before* `prev1 = cur`, otherwise the old `dp[i-1]` is lost.

#### D. Bonus: Explicit Rob / Skip States
```java
int robbed = 0, skipped = 0;       // best ending with house i robbed / not robbed
for (int x : nums) {
    int newRobbed = skipped + x;   // can only rob if previous was skipped
    skipped = Math.max(robbed, skipped);
    robbed = newRobbed;
}
return Math.max(robbed, skipped);
```
- Equivalent to `rob3` (`prev1 == max(robbed, skipped)`), but the "state machine" view scales:
  - **LC 213 House Robber II** (circular street): run linear robber twice on `nums[0..n-2]` and `nums[1..n-1]`.
  - **LC 337 House Robber III** (binary tree): each node returns `{robbed, skipped}` from post-order DFS.
  - **LC 740 Delete and Earn**: bucket values, then it *is* House Robber.
  - Stock problems with cooldown (LC 309) use the same "hold / not hold" state pattern.

#### E. Brute Force — Why It's *Not* the "Simple" Method Here
- **Surprise**: In many problems brute force is the easiest version (nested loops). Here it is the *hardest* to write, because "try every choice" means enumerating **subsets**, which needs bitmasks or recursion. The DP is actually shorter.
- **Bitmask oracle** (`p0198_house_robberTest#bruteForce`):
  1. **Encode a choice as an integer**: bit `i` of `mask` = 1 means "rob house `i`" (bit 0 = rightmost = house 0). `for (mask = 0; mask < (1 << n); mask++)` visits all $2^n$ choices.
  2. **Reject adjacent robberies** with one expression:
     ```java
     if ((mask & (mask >> 1)) != 0) continue;
     ```
     `mask >> 1` slides house `i+1`'s bit onto house `i`'s position; AND is non-zero exactly when some `i` and `i+1` are both 1.
     ```
     mask = 0b101 (houses 0,2)   mask = 0b110 (houses 1,2)
     >> 1 = 0b010                >> 1 = 0b011
     AND  = 0b000  → valid ✅     AND  = 0b010  → adjacent ❌
     ```
  3. **Sum the robbed houses**: `if ((mask & (1 << i)) != 0) sum += nums[i];` — `1 << i` has only bit `i` set, so AND tests "is house `i` in this choice?". `sum` resets to `0` for every mask; `best` keeps the max across masks.
  4. **Full trace on `nums = [2, 7, 9]`**:

     | mask | bits | houses | valid? | sum |
     | :-: | :-: | :-: | :-: | :-: |
     | 0 | 000 | none | ✅ | 0 |
     | 1 | 001 | {0} | ✅ | 2 |
     | 2 | 010 | {1} | ✅ | 7 |
     | 3 | 011 | {0,1} | ❌ | — |
     | 4 | 100 | {2} | ✅ | 9 |
     | 5 | 101 | {0,2} | ✅ | **11** ← answer |
     | 6 | 110 | {1,2} | ❌ | — |
     | 7 | 111 | {0,1,2} | ❌ | — |
- **Why only in tests**: $O(2^n \cdot n)$ — fine for `n <= 15` (~500K ops), impossible for `n = 100` ($2^{100}$). It's a slow-but-obviously-correct **oracle**: 500 seeded random arrays (25% zero-heavy) cross-check all three implementations against it.
- **Recursive brute force — the bridge to DP**:
  ```java
  int best(int[] nums, int i) {
      if (i >= nums.length) return 0;
      return Math.max(best(nums, i + 1),             // skip house i
                      nums[i] + best(nums, i + 2));  // rob house i → must skip i+1
  }
  ```
  Exponential because `best(i)` is recomputed many times → cache it (**memoization**, $O(N)$) → rewrite as a loop (**tabulation** = `rob2`) → keep only two values (**rolling** = `rob3`). This *brute force → memo → bottom-up → O(1)* pipeline is the standard way to derive most 1D DPs.
- Hand-picked tricky cases worth remembering: `[2,1,1,2] → 4`, `[1,100,1,1,100,1] → 200` (skip two in a row), `[2,3,2] → 4`, `[1,3,1] → 3`.

---

### 3. Java vs. C# Mapping

| Concept | Java | C# (.NET) |
| :--- | :--- | :--- |
| DP array allocation | `int[] dp = new int[n + 1];` (zero-initialized) | `int[] dp = new int[n + 1];` (zero-initialized) |
| Max of two | `Math.max(a, b)` | `Math.Max(a, b)` |
| Enhanced loop | `for (int num : nums)` | `foreach (int num in nums)` |
| Rolling update | `int cur = ...; prev2 = prev1; prev1 = cur;` | Tuple swap: `(prev2, prev1) = (prev1, Math.Max(prev1, prev2 + num));` |
| Out-of-bounds on empty input | `ArrayIndexOutOfBoundsException` | `IndexOutOfRangeException` |
| Functional interface for tests | `ToIntFunction<int[]>` + `solution::rob` | `Func<int[], int>` + `solution.Rob` |
| Stack-allocated small buffer | N/A (arrays always on heap; JIT escape analysis may scalar-replace) | `Span<int> dp = stackalloc int[n + 1];` |

---

### 4. Real-World Implementation & Use Cases
1. **Ad / Notification Scheduling with Cooldowns**: Choosing which time slots to show a high-value ad or push notification when consecutive slots are forbidden (user fatigue rules) — maximize total expected revenue subject to "no two adjacent slots".
2. **Maximum Weight Independent Set on a Path / Interval Scheduling**: Selecting non-conflicting jobs on a single machine timeline, or placing cell towers / sensors along a road where adjacent sites interfere — House Robber is exactly MWIS on a path graph, which is NP-hard on general graphs but linear on paths and trees (House Robber III).
3. **Signal Processing / Bioinformatics Peak Picking**: Selecting non-overlapping peaks (e.g., spectral peaks, gene features) with a minimum separation to maximize total score — the same two-choice DP with a larger gap (`dp[i - k]`).

---

### 5. Complexity
- **Time Complexity**: $O(N)$ for all three implementations — one pass, constant work per house. (Brute force is $O(2^N \cdot N)$ over masks, or $O(\varphi^N)$ over valid subsets.)
- **Space Complexity**:
  - `rob`: $O(N)$ — `int[N]`.
  - `rob2`: $O(N)$ — `int[N + 1]` (one extra slot for the dummy head).
  - `rob3`: **$O(1)$** — two `int` variables; the canonical optimization whenever a DP row depends only on a fixed number of previous states.
- **Overflow**: Max answer under constraints is $50 \times 400 = 20{,}000$, far below `Integer.MAX_VALUE`; even the $N = 100{,}000$ stress test ($20{,}000{,}000$) fits in `int`.
