// CO5 – Advanced Sorting & Data Ranking
// ParkSmart – Transaction Records & Zone Ranking using Merge Sort, Quick Sort, Heap Sort & Radix Sort
// Student: J. ADVAITH | Roll: 2520030524 | Section: 3 | CSE

import java.util.Arrays;

public class CO5_ParkSmart_SortingAlgorithms {

    // ─────────────────────────────────────────
    // PART 1: Merge Sort – Sort Transactions by Fee
    // ─────────────────────────────────────────

    static void mergeSort(int[] arr, int l, int r) {
        if (l >= r) return;
        int mid = (l + r) / 2;
        mergeSort(arr, l, mid);
        mergeSort(arr, mid + 1, r);
        merge(arr, l, mid, r);
    }

    static void merge(int[] arr, int l, int mid, int r) {
        int n1 = mid - l + 1, n2 = r - mid;
        int[] left = Arrays.copyOfRange(arr, l, l + n1);
        int[] right = Arrays.copyOfRange(arr, mid + 1, mid + 1 + n2);
        int i = 0, j = 0, k = l;
        while (i < n1 && j < n2)
            arr[k++] = (left[i] <= right[j]) ? left[i++] : right[j++];
        while (i < n1) arr[k++] = left[i++];
        while (j < n2) arr[k++] = right[j++];
    }

    // ─────────────────────────────────────────
    // PART 2: Quick Sort – Rank Zones by Vehicle Count
    // ─────────────────────────────────────────

    static void quickSort(int[] arr, String[] labels, int low, int high) {
        if (low < high) {
            int pi = partition(arr, labels, low, high);
            quickSort(arr, labels, low, pi - 1);
            quickSort(arr, labels, pi + 1, high);
        }
    }

    static int partition(int[] arr, String[] labels, int low, int high) {
        int pivot = arr[high];
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (arr[j] <= pivot) {
                i++;
                int tmp = arr[i]; arr[i] = arr[j]; arr[j] = tmp;
                String t = labels[i]; labels[i] = labels[j]; labels[j] = t;
            }
        }
        i++;
        int tmp = arr[i]; arr[i] = arr[high]; arr[high] = tmp;
        String t = labels[i]; labels[i] = labels[high]; labels[high] = t;
        return i;
    }

    // ─────────────────────────────────────────
    // PART 3: Heap Sort – Top-3 Most Used Slots
    // ─────────────────────────────────────────

    static void heapSort(int[] arr, String[] labels) {
        int n = arr.length;
        // Build Max-Heap
        for (int i = n / 2 - 1; i >= 0; i--)
            heapify(arr, labels, n, i);
        // Extract elements
        for (int i = n - 1; i > 0; i--) {
            int tmp = arr[0]; arr[0] = arr[i]; arr[i] = tmp;
            String t = labels[0]; labels[0] = labels[i]; labels[i] = t;
            heapify(arr, labels, i, 0);
        }
    }

    static void heapify(int[] arr, String[] labels, int n, int i) {
        int largest = i, l = 2 * i + 1, r = 2 * i + 2;
        if (l < n && arr[l] > arr[largest]) largest = l;
        if (r < n && arr[r] > arr[largest]) largest = r;
        if (largest != i) {
            int tmp = arr[i]; arr[i] = arr[largest]; arr[largest] = tmp;
            String t = labels[i]; labels[i] = labels[largest]; labels[largest] = t;
            heapify(arr, labels, n, largest);
        }
    }

    // ─────────────────────────────────────────
    // PART 4: Radix Sort – Sort Vehicle Numbers (String)
    // ─────────────────────────────────────────

    static String[] radixSort(String[] arr) {
        // Sort strings lexicographically by padding to equal length then counting sort per position
        int maxLen = 0;
        for (String s : arr) maxLen = Math.max(maxLen, s.length());

        // Pad strings
        String[] padded = new String[arr.length];
        for (int i = 0; i < arr.length; i++)
            padded[i] = String.format("%-" + maxLen + "s", arr[i]).replace(' ', '0');

        // LSD Radix Sort (right to left)
        for (int pos = maxLen - 1; pos >= 0; pos--) {
            padded = countSortByChar(padded, pos);
        }
        return padded;
    }

    static String[] countSortByChar(String[] arr, int pos) {
        int n = arr.length;
        String[] output = new String[n];
        int[] count = new int[256];
        for (String s : arr) count[s.charAt(pos)]++;
        for (int i = 1; i < 256; i++) count[i] += count[i - 1];
        for (int i = n - 1; i >= 0; i--) {
            output[--count[arr[i].charAt(pos)]] = arr[i];
        }
        return output;
    }

    // ─────────────────────────────────────────
    // Utility
    // ─────────────────────────────────────────

    static void printArray(int[] arr) {
        System.out.print("[");
        for (int i = 0; i < arr.length; i++)
            System.out.print(arr[i] + (i < arr.length - 1 ? ", " : ""));
        System.out.println("]");
    }

    // ─────────────────────────────────────────
    // MAIN
    // ─────────────────────────────────────────

    public static void main(String[] args) {

        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║  ParkSmart – CO5: Sorting Algorithms         ║");
        System.out.println("╚══════════════════════════════════════════════╝\n");

        // ── Merge Sort ────────────────────────────────
        System.out.println("=== PART 1: Merge Sort – Transaction Fees ===");
        int[] fees = {430, 60, 780, 200, 90, 510, 350, 120};
        System.out.print("Original Fees: ");
        printArray(fees);
        mergeSort(fees, 0, fees.length - 1);
        System.out.print("Sorted Fees:   ");
        printArray(fees);

        // ── Quick Sort ────────────────────────────────
        System.out.println("\n=== PART 2: Quick Sort – Zone Ranking by Vehicle Count ===");
        int[] vehicleCount = {312, 275, 198, 410};
        String[] zoneLabels = {"Zone-A", "Zone-B", "Zone-C", "Zone-D"};
        System.out.println("Before Sort: Zone-A(312), Zone-B(275), Zone-C(198), Zone-D(410)");
        quickSort(vehicleCount, zoneLabels, 0, vehicleCount.length - 1);
        System.out.print("Sorted by Vehicle Count: ");
        for (int i = 0; i < zoneLabels.length; i++)
            System.out.print(zoneLabels[i] + "(" + vehicleCount[i] + ")" + (i < zoneLabels.length - 1 ? " < " : ""));
        System.out.println();
        System.out.println("Busiest Zone: " + zoneLabels[zoneLabels.length - 1]
                + " with " + vehicleCount[vehicleCount.length - 1] + " vehicles");

        // ── Heap Sort ─────────────────────────────────
        System.out.println("\n=== PART 3: Heap Sort – Top-3 Most Used Slots ===");
        int[] usage = {65, 76, 42, 89, 53, 30};
        String[] slotNames = {"Slot310", "Slot101", "Slot089", "Slot203", "Slot150", "Slot400"};
        System.out.println("Slot Usage Frequencies: Slot203(89), Slot101(76), Slot310(65)...");
        heapSort(usage, slotNames);
        System.out.println("Heap Sort – Slots sorted by usage (ascending):");
        for (int i = 0; i < usage.length; i++)
            System.out.println("  " + slotNames[i] + ": " + usage[i] + " uses");
        System.out.println("Top-3 Most Used: "
                + slotNames[usage.length - 1] + "(" + usage[usage.length - 1] + ") > "
                + slotNames[usage.length - 2] + "(" + usage[usage.length - 2] + ") > "
                + slotNames[usage.length - 3] + "(" + usage[usage.length - 3] + ")");

        // ── Radix Sort ────────────────────────────────
        System.out.println("\n=== PART 4: Radix Sort – Vehicle Numbers ===");
        String[] vehicles = {"TS07", "MH12", "AP09", "TS11", "AP05", "TS03"};
        System.out.print("Original:  ");
        System.out.println(Arrays.toString(vehicles));
        String[] sorted = radixSort(vehicles);
        // Trim padding back
        String[] trimmed = new String[sorted.length];
        for (int i = 0; i < sorted.length; i++) trimmed[i] = sorted[i].trim();
        System.out.print("Sorted:    ");
        System.out.println(Arrays.toString(trimmed));

        System.out.println("\n=== Time Complexity Summary ===");
        System.out.println("Merge Sort:  O(n log n) | Space: O(n)");
        System.out.println("Quick Sort:  O(n log n) avg, O(n^2) worst");
        System.out.println("Heap Sort:   O(n log n) | Space: O(1)");
        System.out.println("Radix Sort:  O(nk) where k = key length");
        System.out.println("\n[ParkSmart CO5 – Complete]");
    }
}
