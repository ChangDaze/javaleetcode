package com.leetcode.problems;

public class p1011_capacity_to_ship_packages_within_d_days {
    public int shipWithinDays(int[] weights, int days) {
        // find total sum of packages and a least small capacity can ship
        int highest = 0;
        int smallest = 0;

        for(int weight : weights) {
            highest += weight;

            if(weight > smallest) {
                smallest = weight;
            }
        }

        // use the scope of capacity and binary search to quick find out fit days.
        int l = smallest;
        int r = highest;
        // this default smallest ~ highest include the answer capacity to fit days.

        while (l < r) { // stop at equal
            int mid = l + (r - l) / 2; // mid would be >= l, means there have chance mid == l.
            int needDays = getShipDays(weights, mid);

            if ( needDays <= days) { // even mid equal l, l can move or r can also move at any situation to avoid infinite loop.
                r = mid; // need more days also mean need less capacity = move to left part.
            }
            else { // need less days also mean need more capacity = move to right part.
                l = mid + 1;
            }
        }

        return l;
    }

    private int getShipDays(int[] weights, int capacity)
    {
        int days = 1; // base limit
        int sum = 0;
        for(int weight : weights) {
            sum += weight;
            if(sum > capacity) {
                sum = weight;
                days++; // add extra day
            }
        }

        return days;
    }

    public int shipWithinDays2(int[] weights, int days) {
        // find total sum of packages and a least small capacity can ship
        int totalWeight = 0;
        int maxWeight = 0;

        for(int weight : weights) {
            totalWeight += weight;

            if(weight > maxWeight) {
                maxWeight = weight;
            }
        }

        if (days >= weights.length) return maxWeight; // prune , this means the lowest requirement on capacity.
        // no need days == 1 prune, at that moment l == r, so it would directly return totalWeight.

        // use the scope of capacity and binary search to quick find out fit days.

        int leastAverage = (totalWeight - 1) / days + 1; // at least capacity to meet days requirement

        int l = Math.max(leastAverage, maxWeight);
        // leastAverage + maxWeight - 1 can assure "each turn can deliver at least leastAverage" even meet or stop by maxWeight, which can meet days requirement.
        // leastAverage = MUST-FILL ZONE ; maxWeight - 1 = BUFFER ZONE ; which means only stop when buffer zone not enough, if buffer zone whole empty only when leastAverage full or at least can pack one another package.
        int r = Math.min(totalWeight, leastAverage + maxWeight - 1);
        // this default smallest ~ highest include the answer capacity to fit days.

        // use leastAverage and leastAverage + maxWeight - 1 can prune the loop.
        while (l < r) { // stop at equal
            int mid = l + (r - l) / 2; // mid would be >= l, means there have chance mid == l.

            if ( canShip(weights, days, mid)) { // even mid equal l, l can move or r can also move at any situation to avoid infinite loop.
                r = mid; // need more days also mean need less capacity = move to left part.
            }
            else { // need less days also mean need more capacity = move to right part.
                l = mid + 1;
            }
        }

        // why I have leastAverage still need do binary search ? because leastAverage might have wasted empty space.
        // and why upper bound be leastAverage + maxWeight - 1 can work ? because it guarantees least required days.
        // but might use fewer days, the answer require the least weight capacity within days, which mean the most left side with days (<= days)

        return l;
    }

    private boolean canShip(int[] weights, int days, int capacity)
    {
        int useDays = 1; // base limit
        int sum = 0;
        for(int weight : weights) {
            sum += weight;
            if(sum > capacity) {
                if (++useDays > days) { // bigger than requirement can give up directly
                    return false;
                }
                sum = weight;
            }
        }

        // only return less or equal to days
        return true;
    }

    public int shipWithinDays3(int[] weights, int days) {
        // build prefix sum and maxWeight
        int n = weights.length;
        int[] prefix = new int[n+1]; // +1 for dummy head.
        int maxWeight = 0;

        for(int i = 0; i < n; i++){
            prefix[i+1] = prefix[i] + weights[i]; // to i + 1 need how much weight sum
            if (weights[i] > maxWeight) {
                maxWeight = weights[i];
            }
        }
        int totalWeight = prefix[n];

        if (days >= weights.length) return maxWeight; // prune , this means the lowest requirement on capacity.
        // no need days == 1 prune, at that moment l == r, so it would directly return totalWeight.

        // use the scope of capacity and binary search to quick find out fit days.

        int leastAverage = (totalWeight - 1) / days + 1; // at least capacity to meet days requirement

        int l = Math.max(leastAverage, maxWeight);
        // leastAverage + maxWeight - 1 can assure "each turn can deliver at least leastAverage" even meet or stop by maxWeight, which can meet days requirement.
        // leastAverage = MUST-FILL ZONE ; maxWeight - 1 = BUFFER ZONE ; which means only stop when buffer zone not enough, if buffer zone whole empty only when leastAverage full or at least can pack one another package.
        int r = Math.min(totalWeight, leastAverage + maxWeight - 1);
        // this default smallest ~ highest include the answer capacity to fit days.

        // use leastAverage and leastAverage + maxWeight - 1 can prune the loop.
        while (l < r) { // stop at equal
            int mid = l + (r - l) / 2; // mid would be >= l, means there have chance mid == l.

            if ( canShipWithPrefix(prefix, days, mid)) { // even mid equal l, l can move or r can also move at any situation to avoid infinite loop.
                r = mid; // need more days also mean need less capacity = move to left part.
            }
            else { // need less days also mean need more capacity = move to right part.
                l = mid + 1;
            }
        }

        // why I have leastAverage still need do binary search ? because leastAverage might have wasted empty space.
        // and why upper bound be leastAverage + maxWeight - 1 can work ? because it guarantees least required days.
        // but might use fewer days, the answer require the least weight capacity within days, which mean the most left side with days (<= days)

        return l;
    }

    private boolean canShipWithPrefix(int[] prefix, int days, int capacity) {
        int n = prefix.length - 1; // n for weights length
        int cur = 0; // current package index (weight exclude this index)

        for (int d = 0; d < days; d++) { // this method use jump to calculate within days or not, but this complexity structure would be (days * binary search) not simple (for loop weights n), two complexity have different advantage.
            int target = prefix[cur] + capacity; // next affordable weights in prefix sum.
            int l = cur;
            int r = n;

            // because prefix sum is ascending array, instead use for loop check one by one, can use binary search to speed up.
            while (l < r) {
                int mid = l + ( r - l + 1) / 2; // because l = mid, so we need + 1 to let mid close to right to avoid infinite not move.
                if (prefix[mid] <= target) {
                    l = mid;
                }else {
                    r = mid - 1;
                }
            }
            cur = l;
            if ( cur == n) { // finish ship. (within days)
                return true;
            }
        }

        return false; // need days over requirement.
    }
}
